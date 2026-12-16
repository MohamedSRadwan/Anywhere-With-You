package com.sweetpotato.anywherewithyou.routing.graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Component;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.JunctionRow;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.RevisionRow;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.RevisionSegmentRow;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.RideData;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.RoadData;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.SegmentRow;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;

/**
 * Builds the two-layer routing graph (street layer plus one ride layer per route)
 * from already-loaded data. It does no database access; see {@link RoutingGraphRepository}.
 */
@Component
public class RoutingGraphBuilder {

    private static final double MAX_STEP_METERS = 100.0;
    private static final long CUT_POINT_DB_ID = -1L;
    private static final Logger logger = LoggerFactory.getLogger(RoutingGraphBuilder.class);

    /**
     * A road segment after subdivision: its length and its street node ids, in road direction.
     */
    private record SegmentChain(int lengthM, List<Integer> nodeIds) {
    }

    /**
     * Mutable state of one build. Keeps nodes and adjacency the same size.
     */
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

    private final RoutingGraphRepository repository;
    private final CostProperties costProps;
    private final GraphProperties graphProps;

    public RoutingGraphBuilder(
            RoutingGraphRepository repository,
            CostProperties costProps,
            GraphProperties graphProps) {
        this.repository = repository;
        this.costProps = costProps;
        this.graphProps = graphProps;
    }

    /**
     * Loads the data from the database and builds the graph.
     */
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public RoutingGraph build() {
        return build(repository.loadRoads(), repository.loadRides());
    }

    /**
     * Builds the graph from data already in memory. Needs no database.
     */
    public RoutingGraph build(RoadData roads, RideData rides) {
        Draft draft = new Draft();
        Map<Long, SegmentChain> chains = addStreetLayer(draft, roads);
        addRideLayer(draft, rides, chains);
        return new RoutingGraph(draft.nodes, draft.adjacency, draft.routes);
    }

    /**
     * Street nodes (segments cut into steps of at most 100 m) and two-way walk edges.
     */
    private Map<Long, SegmentChain> addStreetLayer(Draft draft, RoadData roads) {
        Map<Long, Integer> graphIdByDbId = addJunctionNodes(draft, roads.junctions());
        Map<Long, SegmentChain> chains = new HashMap<>();

        for (SegmentRow segment : roads.segments()) {
            Integer fromNodeId = graphIdByDbId.get(segment.fromNodeDbId());
            Integer toNodeId = graphIdByDbId.get(segment.toNodeDbId());
            int lengthM = segment.lengthM();
            List<GeoPoint> polyline = segment.polyline();

            if (fromNodeId == null || toNodeId == null || lengthM <= 0) {
                continue;
            }

            // Fallback to straight endpoints if geometry is missing/degenerate
            if (polyline.size() < 2) {
                polyline = List.of(
                        draft.nodes.get(fromNodeId).point(),
                        draft.nodes.get(toNodeId).point());
            }

            List<Integer> nodeIds =
                    subdivideSegment(draft, fromNodeId, toNodeId, lengthM, polyline);
            chains.put(segment.id(), new SegmentChain(lengthM, nodeIds));
        }

        return chains;
    }

    /**
     * One street node per junction. Returns the map from database id to graph id.
     */
    private Map<Long, Integer> addJunctionNodes(Draft draft, List<JunctionRow> junctions) {
        Map<Long, Integer> graphIdByDbId = new HashMap<>();
        for (JunctionRow junction : junctions) {
            graphIdByDbId.put(
                    junction.dbId(), draft.addStreetNode(junction.dbId(), junction.point()));
        }
        return graphIdByDbId;
    }

    private List<Integer> subdivideSegment(
            Draft draft, int startId, int endId, int lengthM, List<GeoPoint> polyline) {
        int stepCount = Math.max(1, (int) Math.ceil(lengthM / MAX_STEP_METERS));
        double walkMin = (double) lengthM / stepCount / costProps.walkMetersPerMinute();
        double walkScore = walkMin * graphProps.walkPenaltyGamma();

        List<Integer> nodeChain = new ArrayList<>(stepCount + 1);
        nodeChain.add(startId);
        for (int k = 1; k < stepCount; k++) {
            GeoPoint point = GeoMath.interpolateAlongPolyline(polyline, (double) k / stepCount);
            nodeChain.add(draft.addStreetNode(CUT_POINT_DB_ID, point));
        }
        nodeChain.add(endId);

        for (int i = 0; i < nodeChain.size() - 1; i++) {
            int u = nodeChain.get(i);
            int v = nodeChain.get(i + 1);
            draft.addEdge(u, new Edge.Walk(v, walkScore, walkMin));
            draft.addEdge(v, new Edge.Walk(u, walkScore, walkMin));
        }
        return List.copyOf(nodeChain);
    }

    /**
     * One ride chain per active, matched revision.
     */
    private void addRideLayer(Draft draft, RideData rides, Map<Long, SegmentChain> chains) {
        for (RevisionRow rev : rides.revisions()) {
            List<RevisionSegmentRow> segments = rides.segmentsByRevision().get(rev.id());
            if (segments != null && !segments.isEmpty()) {
                addRoute(draft, rev, segments, chains);
            }
        }
    }

    private void addRoute(
            Draft draft,
            RevisionRow rev,
            List<RevisionSegmentRow> segments,
            Map<Long, SegmentChain> chains) {
        int routeIndex = draft.routes.size();
        double waitMin = costProps.waitMinutes();
        double fareVal = rev.fare() != null ? rev.fare().doubleValue() : graphProps.defaultFare();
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

        for (RevisionSegmentRow segment : segments) {
            SegmentChain chain = chains.get(segment.segmentId());
            if (chain == null || chain.nodeIds().size() < 2) {
                logger.warn(
                        "Dropping route revision {} ({}): missing or invalid segment {}",
                        rev.id(),
                        rev.titleEn(),
                        segment.segmentId());
                draft.routes.removeLast() ;
                return;
            }

            List<Integer> chainInRouteDirection =
                    segment.reversed() ? chain.nodeIds().reversed() : chain.nodeIds();

            int lastIdx = chainInRouteDirection.size() - 1;
            int fromNodeIdx = Math.min((int) Math.round(segment.fromFraction() * lastIdx), lastIdx - 1);
            int toNodeIdx = Math.max(fromNodeIdx + 1, Math.min(lastIdx, (int) Math.round(segment.toFraction() * lastIdx)));

            double usedMeters = chain.lengthM() * (segment.toFraction() - segment.fromFraction());
            double stepRideMin = usedMeters / (toNodeIdx - fromNodeIdx) / metersPerMin;

            for (int i = fromNodeIdx; i < toNodeIdx; i++) {
                int fromStreetNodeId = chainInRouteDirection.get(i);
                int toStreetNodeId = chainInRouteDirection.get(i + 1);

                int fromRideNodeId = prevRideNodeId != null && prevStreetNodeId == fromStreetNodeId
                        ? prevRideNodeId
                        : addStop(draft, routeIndex, fromStreetNodeId, boardScore, waitMin);
                int toRideNodeId = addStop(draft, routeIndex, toStreetNodeId, boardScore, waitMin);
                draft.addEdge(fromRideNodeId, new Edge.Ride(toRideNodeId, stepRideMin, stepRideMin));

                prevRideNodeId = toRideNodeId;
                prevStreetNodeId = toStreetNodeId;
            }
        }
    }

    /**
     * A ride node together with its board and alight edges.
     */
    private int addStop(
            Draft draft, int routeIndex, int streetNodeId, double boardScore, double waitMin) {
        int rideId = draft.addRideNode(routeIndex, streetNodeId);
        draft.addEdge(streetNodeId, new Edge.Board(rideId, routeIndex, boardScore, waitMin));
        draft.addEdge(rideId, new Edge.Alight(streetNodeId));
        return rideId;
    }
}