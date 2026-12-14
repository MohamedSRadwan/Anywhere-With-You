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
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.EdgeKind;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.Node;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.RideNode;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.RouteMeta;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.StreetNode;
import com.sweetpotato.anywherewithyou.routing.model.GeoJsonLineString;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;

@Component
public class RoutingGraphLoader {

    private static final double MAX_SEGMENT_STEP_METERS = 100.0;
    private static final long SYNTHETIC_ROAD_NODE_ID = -1L;

    private record SegmentRow(long id, long fromRoadNodeId, long toRoadNodeId, int lengthM) {}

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

    private final JdbcTemplate jdbc;
    private final CostProperties costProps;
    private final GraphProperties graphProps;

    public RoutingGraphLoader(
            JdbcTemplate jdbc, CostProperties costProps, GraphProperties graphProps) {
        this.jdbc = jdbc;
        this.costProps = costProps;
        this.graphProps = graphProps;
    }

    public RoutingGraph load() {
        List<Node> nodes = new ArrayList<>();
        List<List<Edge>> adjacency = new ArrayList<>();
        List<RouteMeta> routes = new ArrayList<>();

        // --- PASS 1: Street nodes, 100m dynamic subdivision, and bidirectional WALK edges ---
        Map<Long, Integer> roadNodeToGraphId = new HashMap<>();
        jdbc.query(
                "SELECT id, ST_Y(geom) AS lat, ST_X(geom) AS lon FROM road_nodes ORDER BY id",
                rs -> {
                    long roadNodeId = rs.getLong("id");
                    GeoPoint pt = new GeoPoint(rs.getDouble("lat"), rs.getDouble("lon"));
                    int graphId = nodes.size();
                    nodes.add(new StreetNode(graphId, roadNodeId, pt));
                    adjacency.add(new ArrayList<>());
                    roadNodeToGraphId.put(roadNodeId, graphId);
                });

        Map<Long, SegmentRow> segmentsById = new HashMap<>();
        Map<Long, List<Integer>> segmentChains = new HashMap<>();

        jdbc.query(
                """
                SELECT id, from_node_id, to_node_id, length_m,
                       ST_AsGeoJSON(geom, 6) AS geom_json
                FROM road_segments
                """,
                rs -> {
                    long segId = rs.getLong("id");
                    long fromRoadNodeId = rs.getLong("from_node_id");
                    long toRoadNodeId = rs.getLong("to_node_id");
                    int lengthM = rs.getInt("length_m");
                    List<GeoPoint> polyline = GeoJsonLineString.parse(rs.getString("geom_json"));

                    SegmentRow seg = new SegmentRow(segId, fromRoadNodeId, toRoadNodeId, lengthM);
                    segmentsById.put(segId, seg);

                    Integer startStreetId = roadNodeToGraphId.get(fromRoadNodeId);
                    Integer endStreetId = roadNodeToGraphId.get(toRoadNodeId);
                    if (startStreetId == null || endStreetId == null || lengthM <= 0) {
                        return;
                    }

                    // Fallback to straight endpoints if geometry is missing/degenerate
                    if (polyline.size() < 2) {
                        polyline = List.of(
                                nodes.get(startStreetId).point(),
                                nodes.get(endStreetId).point());
                    }

                    int pieces = Math.max(1, (int) Math.ceil(lengthM / MAX_SEGMENT_STEP_METERS));
                    double pieceMeters = (double) lengthM / pieces;
                    double walkMin = pieceMeters / costProps.walkMetersPerMinute();
                    double walkScore = walkMin * graphProps.walkPenaltyGamma();

                    List<Integer> chain = new ArrayList<>(pieces + 1);
                    chain.add(startStreetId);

                    for (int k = 1; k < pieces; k++) {
                        double fraction = (double) k / pieces;
                        GeoPoint midPoint = GeoMath.interpolateAlongPolyline(polyline, fraction);
                        int midStreetId = nodes.size();
                        nodes.add(new StreetNode(midStreetId, SYNTHETIC_ROAD_NODE_ID, midPoint));
                        adjacency.add(new ArrayList<>());
                        chain.add(midStreetId);
                    }
                    chain.add(endStreetId);

                    for (int i = 0; i < chain.size() - 1; i++) {
                        int u = chain.get(i);
                        int v = chain.get(i + 1);
                        adjacency.get(u).add(new Edge(v, EdgeKind.WALK, walkScore, walkMin));
                        adjacency.get(v).add(new Edge(u, EdgeKind.WALK, walkScore, walkMin));
                    }

                    segmentChains.put(segId, List.copyOf(chain));
                });

        // --- PASS 2: Active matched route revisions & RideNode chains ---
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

        for (RevisionRow rev : revisions.values()) {
            List<RouteSegRow> revSegs = segmentsByRevision.get(rev.id());
            if (revSegs == null || revSegs.isEmpty()) {
                continue;
            }

            int routeIndex = routes.size();
            double waitMin = costProps.waitMinutes();
            double fareVal = rev.fare() != null ? rev.fare().doubleValue() : 0.0;
            double boardScore = waitMin
                    + graphProps.fareToMinutesAlpha() * fareVal
                    + graphProps.boardingPenaltyBeta();

            double metersPerMin = (double) rev.lengthM() / rev.durationMin();

            routes.add(new RouteMeta(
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

            for (RouteSegRow rs : revSegs) {
                SegmentRow seg = segmentsById.get(rs.segmentId());
                List<Integer> rawChain = segmentChains.get(rs.segmentId());
                if (seg == null || rawChain == null || rawChain.size() < 2) {
                    continue;
                }

                List<Integer> oriented = rs.reversed() ? rawChain.reversed() : rawChain;

                int lastIdx = oriented.size() - 1;
                int startIdx = Math.min((int) Math.round(rs.fromFraction() * lastIdx), lastIdx - 1);
                int endIdx = Math.max(startIdx + 1, Math.min(lastIdx, (int) Math.round(rs.toFraction() * lastIdx)));

                int steps = endIdx - startIdx;
                double stepMeters = (seg.lengthM() * (rs.toFraction() - rs.fromFraction())) / steps;
                double stepRideMin = stepMeters / metersPerMin;

                for (int i = startIdx; i < endIdx; i++) {
                    int uStreet = oriented.get(i);
                    int vStreet = oriented.get(i + 1);

                    int fromRideId;
                    if (prevRideNodeId != null && prevStreetNodeId == uStreet) {
                        fromRideId = prevRideNodeId;
                    } else {
                        fromRideId = addRideNode(
                                nodes, adjacency, routeIndex, uStreet, boardScore, waitMin);
                    }

                    int toRideId = addRideNode(
                            nodes, adjacency, routeIndex, vStreet, boardScore, waitMin);
                    adjacency.get(fromRideId).add(
                            new Edge(toRideId, EdgeKind.RIDE, stepRideMin, stepRideMin));

                    prevRideNodeId = toRideId;
                    prevStreetNodeId = vStreet;
                }
            }
        }

        return new RoutingGraph(nodes, adjacency, routes);
    }

    private int addRideNode(
            List<Node> nodes,
            List<List<Edge>> adjacency,
            int routeIndex,
            int streetNodeId,
            double boardScore,
            double waitMin) {
        int rideId = nodes.size();
        GeoPoint pt = nodes.get(streetNodeId).point();
        nodes.add(new RideNode(rideId, routeIndex, streetNodeId, pt));
        adjacency.add(new ArrayList<>());

        adjacency.get(streetNodeId).add(new Edge(rideId, EdgeKind.BOARD, boardScore, waitMin));
        adjacency.get(rideId).add(new Edge(streetNodeId, EdgeKind.ALIGHT, 0.0, 0.0));
        return rideId;
    }
}