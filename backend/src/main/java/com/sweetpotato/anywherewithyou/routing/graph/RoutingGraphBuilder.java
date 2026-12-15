package com.sweetpotato.anywherewithyou.routing.graph;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.model.GeoJsonLineString;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;

@Component
public class RoutingGraphBuilder {

    private static final double MAX_SEGMENT_STEP_METERS = 100.0;
    private static final long SYNTHETIC_ROAD_NODE_ID = -1L;

    private record RevisionRow(
            long id,
            String titleEn,
            String titleAr,
            String vehicleCode,
            String vehicleNameEn,
            String vehicleNameAr,
            String vehicleColor,
            BigDecimal fare,
            int durationMin,
            int lengthM) {}

    private record RouteSegRow(
            long revisionId,
            long segmentId,
            boolean reversed,
            double fromFraction,
            double toFraction) {}

    /** A street segment after subdivision: its length and its street node ids, in road direction. */
    private record StreetChain(int lengthM, List<Integer> nodeIds) {}

    /** Mutable state of one build. Keeps nodes and adjacency the same size. */
    private static final class Draft {
        final List<Node> nodes = new ArrayList<>();
        final List<List<Edge>> adjacency = new ArrayList<>();
        final List<RouteMeta> routes = new ArrayList<>();

        int addStreetNode(long roadNodeId, GeoPoint point) {
            int id = nodes.size();
            nodes.add(new Node.Street(id, roadNodeId, point));
            adjacency.add(new ArrayList<>());
            return id;
        }

        int addRideNode(int routeIndex, int streetNodeId) {
            int id = nodes.size();
            nodes.add(new Node.Ride(id, routeIndex, streetNodeId, nodes.get(streetNodeId).point()));
            adjacency.add(new ArrayList<>());
            return id;
        }

        void addEdge(int from, Edge edge) {
            adjacency.get(from).add(edge);
        }
    }

    private final JdbcTemplate jdbc;
    private final CostProperties costProps;
    private final GraphProperties graphProps;

    public RoutingGraphBuilder(
            JdbcTemplate jdbc, CostProperties costProps, GraphProperties graphProps) {
        this.jdbc = jdbc;
        this.costProps = costProps;
        this.graphProps = graphProps;
    }

    public RoutingGraph build() {
        Draft draft = new Draft();
        Map<Long, StreetChain> chains = addStreets(draft);
        addRoutes(draft, chains);
        return new RoutingGraph(draft.nodes, draft.adjacency, draft.routes);
    }

    /** Street nodes (segments cut into pieces of at most 100 m) and two-way walk edges. */
    private Map<Long, StreetChain> addStreets(Draft draft) {
        Map<Long, Integer> roadNodeToGraphId = loadJunctions(draft);
        Map<Long, StreetChain> chains = new HashMap<>();

        jdbc.query(
                """
                SELECT id, from_node_id, to_node_id, length_m,
                       ST_AsGeoJSON(geom, 6) AS geom_json
                FROM road_segments
                """,
                rs -> {
                    long segId = rs.getLong("id");
                    Integer startStreetId = roadNodeToGraphId.get(rs.getLong("from_node_id"));
                    Integer endStreetId = roadNodeToGraphId.get(rs.getLong("to_node_id"));
                    int lengthM = rs.getInt("length_m");
                    List<GeoPoint> polyline = GeoJsonLineString.parse(rs.getString("geom_json"));

                    if (startStreetId == null || endStreetId == null || lengthM <= 0) {
                        return;
                    }

                    // Fallback to straight endpoints if geometry is missing/degenerate
                    if (polyline.size() < 2) {
                        polyline = List.of(
                                draft.nodes.get(startStreetId).point(),
                                draft.nodes.get(endStreetId).point());
                    }

                    List<Integer> nodeIds =
                            addSegment(draft, startStreetId, endStreetId, lengthM, polyline);
                    chains.put(segId, new StreetChain(lengthM, nodeIds));
                });

        return chains;
    }

    private Map<Long, Integer> loadJunctions(Draft draft) {
        Map<Long, Integer> roadNodeToGraphId = new HashMap<>();
        jdbc.query(
                "SELECT id, ST_Y(geom) AS lat, ST_X(geom) AS lon FROM road_nodes ORDER BY id",
                rs -> {
                    long roadNodeId = rs.getLong("id");
                    GeoPoint point = new GeoPoint(rs.getDouble("lat"), rs.getDouble("lon"));
                    roadNodeToGraphId.put(roadNodeId, draft.addStreetNode(roadNodeId, point));
                });
        return roadNodeToGraphId;
    }

    private List<Integer> addSegment(
            Draft draft, int startId, int endId, int lengthM, List<GeoPoint> polyline) {
        int pieces = Math.max(1, (int) Math.ceil(lengthM / MAX_SEGMENT_STEP_METERS));
        double walkMin = (double) lengthM / pieces / costProps.walkMetersPerMinute();
        double walkScore = walkMin * graphProps.walkPenaltyGamma();

        List<Integer> chain = new ArrayList<>(pieces + 1);
        chain.add(startId);
        for (int k = 1; k < pieces; k++) {
            GeoPoint point = GeoMath.interpolateAlongPolyline(polyline, (double) k / pieces);
            chain.add(draft.addStreetNode(SYNTHETIC_ROAD_NODE_ID, point));
        }
        chain.add(endId);

        for (int i = 0; i < chain.size() - 1; i++) {
            int u = chain.get(i);
            int v = chain.get(i + 1);
            draft.addEdge(u, new Edge.Walk(v, walkScore, walkMin));
            draft.addEdge(v, new Edge.Walk(u, walkScore, walkMin));
        }
        return List.copyOf(chain);
    }

    /** One ride chain per active, matched revision. */
    private void addRoutes(Draft draft, Map<Long, StreetChain> chains) {
        Map<Long, RevisionRow> revisions = loadRevisions();
        Map<Long, List<RouteSegRow>> segmentsByRevision = loadRouteSegments();

        for (RevisionRow rev : revisions.values()) {
            List<RouteSegRow> segments = segmentsByRevision.get(rev.id());
            if (segments != null && !segments.isEmpty()) {
                addRoute(draft, rev, segments, chains);
            }
        }
    }

    private Map<Long, RevisionRow> loadRevisions() {
        Map<Long, RevisionRow> revisions = new LinkedHashMap<>();
        jdbc.query(
                """
                SELECT rv.id, rv.title_en, rv.title_ar,
                       vt.code, vt.name_en, vt.name_ar, vt.color,
                       rv.fare, rv.duration_min, rv.length_m
                FROM routes r
                JOIN route_revisions rv ON rv.id = r.current_revision_id
                JOIN vehicle_types vt ON vt.id = rv.vehicle_type_id
                WHERE r.archived_at IS NULL
                  AND rv.status = 'APPROVED'
                  AND rv.segments_matched_at IS NOT NULL
                  AND rv.duration_min > 0
                  AND rv.length_m > 0
                """,
                rs -> {
                    RevisionRow rev = new RevisionRow(
                            rs.getLong("id"),
                            rs.getString("title_en"),
                            rs.getString("title_ar"),
                            rs.getString("code"),
                            rs.getString("name_en"),
                            rs.getString("name_ar"),
                            rs.getString("color"),
                            rs.getBigDecimal("fare"),
                            rs.getInt("duration_min"),
                            rs.getInt("length_m"));
                    revisions.put(rev.id(), rev);
                });
        return revisions;
    }

    private Map<Long, List<RouteSegRow>> loadRouteSegments() {
        Map<Long, List<RouteSegRow>> segmentsByRevision = new HashMap<>();
        jdbc.query(
                """
                SELECT rrs.revision_id, rrs.segment_id, rrs.reversed,
                       rrs.from_fraction, rrs.to_fraction
                FROM route_revision_segments rrs
                JOIN route_revisions rv ON rv.id = rrs.revision_id
                JOIN routes r ON r.current_revision_id = rv.id
                WHERE r.archived_at IS NULL
                  AND rv.status = 'APPROVED'
                  AND rv.segments_matched_at IS NOT NULL
                ORDER BY rrs.revision_id, rrs.seq
                """,
                rs -> {
                    long revId = rs.getLong("revision_id");
                    segmentsByRevision
                            .computeIfAbsent(revId, k -> new ArrayList<>())
                            .add(new RouteSegRow(
                                    revId,
                                    rs.getLong("segment_id"),
                                    rs.getBoolean("reversed"),
                                    rs.getDouble("from_fraction"),
                                    rs.getDouble("to_fraction")));
                });
        return segmentsByRevision;
    }

    private void addRoute(
            Draft draft,
            RevisionRow rev,
            List<RouteSegRow> segments,
            Map<Long, StreetChain> chains) {
        int routeIndex = draft.routes.size();
        double waitMin = costProps.waitMinutes();
        double fareVal = rev.fare() != null ? rev.fare().doubleValue() : 0.0;
        double boardScore = waitMin
                + graphProps.fareToMinutesAlpha() * fareVal
                + graphProps.boardingPenaltyBeta();

        double metersPerMin = (double) rev.lengthM() / rev.durationMin();

        draft.routes.add(new RouteMeta(
                rev.id(),
                rev.titleEn(),
                rev.titleAr(),
                new VehicleInfo(
                        rev.vehicleCode(),
                        rev.vehicleNameEn(),
                        rev.vehicleNameAr(),
                        rev.vehicleColor()),
                rev.fare(),
                waitMin));

        Integer prevRideNodeId = null;
        int prevStreetNodeId = -1;

        for (RouteSegRow segment : segments) {
            StreetChain chain = chains.get(segment.segmentId());
            if (chain == null || chain.nodeIds().size() < 2) {
                continue;
            }

            List<Integer> oriented =
                    segment.reversed() ? chain.nodeIds().reversed() : chain.nodeIds();

            int lastIdx = oriented.size() - 1;
            int startIdx = Math.min((int) Math.round(segment.fromFraction() * lastIdx), lastIdx - 1);
            int endIdx = Math.max(startIdx + 1,
                    Math.min(lastIdx, (int) Math.round(segment.toFraction() * lastIdx)));

            double usedMeters = chain.lengthM() * (segment.toFraction() - segment.fromFraction());
            double stepRideMin = usedMeters / (endIdx - startIdx) / metersPerMin;

            for (int i = startIdx; i < endIdx; i++) {
                int uStreet = oriented.get(i);
                int vStreet = oriented.get(i + 1);

                int fromRideId = prevRideNodeId != null && prevStreetNodeId == uStreet
                        ? prevRideNodeId
                        : addStop(draft, routeIndex, uStreet, boardScore, waitMin);
                int toRideId = addStop(draft, routeIndex, vStreet, boardScore, waitMin);
                draft.addEdge(fromRideId, new Edge.Ride(toRideId, stepRideMin, stepRideMin));

                prevRideNodeId = toRideId;
                prevStreetNodeId = vStreet;
            }
        }
    }

    /** A ride node together with its board and alight edges. */
    private int addStop(
            Draft draft, int routeIndex, int streetNodeId, double boardScore, double waitMin) {
        int rideId = draft.addRideNode(routeIndex, streetNodeId);
        draft.addEdge(streetNodeId, new Edge.Board(rideId, routeIndex, boardScore, waitMin));
        draft.addEdge(rideId, new Edge.Alight(streetNodeId));
        return rideId;
    }
}
