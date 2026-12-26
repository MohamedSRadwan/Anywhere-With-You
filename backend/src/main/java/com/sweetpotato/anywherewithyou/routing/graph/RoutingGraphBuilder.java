package com.sweetpotato.anywherewithyou.routing.graph;

import java.util.*;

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
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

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
     * {@code stepGeometries.get(i)} runs from node {@code i} to node {@code i + 1}.
     */
    private record SegmentChain(
            double lengthM,
            List<Integer> nodeIds,
            List<Double> fractions,
            List<List<GeoPoint>> stepGeometries) {
        int nearestIndex(double f) {   // nearest node
            int best = 0;
            for (int i = 1; i < fractions.size(); i++) {
                if (Math.abs(fractions.get(i) - f) < Math.abs(fractions.get(best) - f)) best = i;
            }
            return best;
        }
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
        var cuts = collectCuts(rides);
        Map<Long, SegmentChain> chains = addStreetLayer(draft, roads, cuts);
        addRideLayer(draft, rides, chains);
        return new RoutingGraph(draft.nodes, draft.adjacency, draft.routes);
    }

    /**
     * Street nodes (segments cut into steps of at most 100 m) and two-way walk edges.
     */
    private Map<Long, SegmentChain> addStreetLayer(Draft draft, RoadData roads, Map<Long, List<Double>> cuts) {
        Map<Long, Integer> graphIdByDbId = addJunctionNodes(draft, roads.junctions());
        Map<Long, SegmentChain> chains = new HashMap<>();

        for (SegmentRow segment : roads.segments()) {
            Integer fromNodeId = graphIdByDbId.get(segment.fromNodeDbId());
            Integer toNodeId = graphIdByDbId.get(segment.toNodeDbId());
            double lengthM = segment.lengthM();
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

            SegmentChain chain = subdivideSegment(draft, fromNodeId, toNodeId, lengthM, polyline, cuts.getOrDefault(segment.id(), List.of()));
            chains.put(segment.id(), chain);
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

    private SegmentChain subdivideSegment(Draft draft, int startId, int endId, double lengthM, List<GeoPoint> polyline, List<Double> cuts) {
        double tol = 1.0 / lengthM;
        int stepCount = Math.max(1, (int) Math.ceil(lengthM / MAX_STEP_METERS));

        List<Double> candidates = new ArrayList<>(cuts);
        for (int k = 1; k < stepCount; k++) candidates.add((double) k / stepCount);
        Collections.sort(candidates);

        List<Double> fractions = new ArrayList<>(List.of(0.0));
        List<Integer> nodeChain = new ArrayList<>();
        nodeChain.add(startId);
        for (double candidate : candidates) {
            if (candidate - fractions.getLast() > tol && 1 - candidate > tol) {
                fractions.add(candidate);
                nodeChain.add(draft.addStreetNode(CUT_POINT_DB_ID, GeoMath.interpolateAlongPolyline(polyline, candidate)));
            }
        }
        fractions.add(1.0);
        nodeChain.add(endId);

        List<List<GeoPoint>> stepGeometries = new ArrayList<>();
        for (int i = 0; i < nodeChain.size() - 1; i++) {
            int u = nodeChain.get(i);
            int v = nodeChain.get(i + 1);
            double meters = (fractions.get(i + 1) - fractions.get(i)) * lengthM;
            double walkMin = meters / costProps.walkMetersPerMinute();
            double walkScore = walkMin * graphProps.walkPenaltyGamma();
            List<GeoPoint> slice = withEnds(
                    GeoMath.slicePolyline(polyline, fractions.get(i), fractions.get(i + 1)),
                    draft.nodes.get(u).point(),
                    draft.nodes.get(v).point());
            stepGeometries.add(slice);
            draft.addEdge(u, new Edge.Walk(v, walkScore, walkMin, slice));
            draft.addEdge(v, new Edge.Walk(u, walkScore, walkMin, slice.reversed()));
        }

        return new SegmentChain(
                lengthM, List.copyOf(nodeChain), List.copyOf(fractions), List.copyOf(stepGeometries));
    }

    /**
     * The slice with its ends replaced by the node points. Stored segment geometry need not
     * end on exactly the same coordinates as its junction nodes, and legs require that it does.
     */
    private static List<GeoPoint> withEnds(List<GeoPoint> slice, GeoPoint from, GeoPoint to) {
        List<GeoPoint> result = new ArrayList<>(slice.size());
        result.add(from);
        if (slice.size() > 2) result.addAll(slice.subList(1, slice.size() - 1));
        result.add(to);
        return List.copyOf(result);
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

        double metersPerMin = rev.lengthM() / rev.durationMin();

        draft.routes.add(new RouteMeta(
                rev.id(),
                rev.titleEn(),
                rev.titleAr(),
                rev.vehicleType(),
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
                draft.routes.removeLast();
                return;
            }
        }
        for (RevisionSegmentRow segment : segments) {
            SegmentChain chain = chains.get(segment.segmentId());

            // positions in road order (a <= b)
            Interval interval = inRoadDirection(segment);
            int a = chain.nearestIndex(interval.from());
            int b = chain.nearestIndex(interval.to());

            // travel a -> b, or b -> a if the route runs against the road
            int start = segment.reversed() ? b : a;
            int end = segment.reversed() ? a : b;
            int step = segment.reversed() ? -1 : 1;

            for (int i = start; i != end; i += step) {
                int fromStreetNodeId = chain.nodeIds().get(i);
                int toStreetNodeId = chain.nodeIds().get(i + step);

                double meters = chain.lengthM()
                        * Math.abs(chain.fractions().get(i + step) - chain.fractions().get(i));
                double stepRideMin = meters / metersPerMin;

                int fromRideNodeId = prevRideNodeId != null && prevStreetNodeId == fromStreetNodeId
                        ? prevRideNodeId
                        : addStop(draft, routeIndex, fromStreetNodeId, boardScore, waitMin);
                int toRideNodeId = addStop(draft, routeIndex, toStreetNodeId, boardScore, waitMin);
                // step i -> i-1 traverses slice i-1 backwards
                List<GeoPoint> geometry = step == 1
                        ? chain.stepGeometries().get(i)
                        : chain.stepGeometries().get(i - 1).reversed();
                draft.addEdge(fromRideNodeId, new Edge.Ride(toRideNodeId, stepRideMin, stepRideMin, geometry));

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

    private record Interval(double from, double to) {
    }


    // Stored fractions are in route direction (from < to); cuts are in road direction.
    private static Interval inRoadDirection(RevisionSegmentRow s) {
        return s.reversed()
                ? new Interval(1 - s.toFraction(), 1 - s.fromFraction())
                : new Interval(s.fromFraction(), s.toFraction());
    }

    private static Map<Long, List<Double>> collectCuts(RideData rides) {
        Map<Long, List<Double>> cuts = new HashMap<>();
        for (var segments : rides.segmentsByRevision().values()) {
            for (var segment : segments) {
                Interval interval = inRoadDirection(segment);
                List<Double> list = cuts.computeIfAbsent(segment.segmentId(), _ -> new ArrayList<>());
                list.add(interval.from());
                list.add(interval.to());
            }
        }
        return cuts;
    }

}