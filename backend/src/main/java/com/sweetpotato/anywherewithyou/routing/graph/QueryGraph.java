package com.sweetpotato.anywherewithyou.routing.graph;

import java.util.ArrayList;
import java.util.List;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.EdgeKind;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.StreetNode;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

public final class QueryGraph {

    private final RoutingGraph base;
    private final int sourceId;
    private final int sinkId;
    private final GeoPoint origin;
    private final GeoPoint destination;

    private final List<Edge> sourceEdges;
    private final List<Edge>[] extraToSink; // indexed by base node ID; null unless near destination

    @SuppressWarnings("unchecked")
    public QueryGraph(
            RoutingGraph base,
            GeoPoint origin,
            GeoPoint destination,
            double radiusMeters,
            double walkPenaltyGamma,
            CostProperties costProps) {
        this.base = base;
        this.sourceId = base.nodeCount();
        this.sinkId = base.nodeCount() + 1;
        this.origin = origin;
        this.destination = destination;

        // 1. Connect virtual source s -> nearby street nodes
        List<StreetNode> startNodes = base.findStreetNodesWithin(origin, radiusMeters);
        this.sourceEdges = new ArrayList<>(startNodes.size() + 1);
        for (StreetNode sn : startNodes) {
            double walkMin = walkMinutes(origin, sn.point(), costProps);
            sourceEdges.add(new Edge(sn.id(), EdgeKind.WALK, walkMin * walkPenaltyGamma, walkMin));
        }

        // 2. Direct s -> t walk edge (in case walking the whole way is faster than riding)
        double directWalkMin = walkMinutes(origin, destination, costProps);
        sourceEdges.add(new Edge(sinkId, EdgeKind.WALK, directWalkMin * walkPenaltyGamma, directWalkMin));

        // 3. Connect nearby street nodes -> virtual sink t
        this.extraToSink = new List[base.nodeCount()];
        for (StreetNode sn : base.findStreetNodesWithin(destination, radiusMeters)) {
            double walkMin = walkMinutes(sn.point(), destination, costProps);
            extraToSink[sn.id()] = List.of(
                    new Edge(sinkId, EdgeKind.WALK, walkMin * walkPenaltyGamma, walkMin));
        }
    }

    public int totalNodes() { return base.nodeCount() + 2; }
    public int sourceId() { return sourceId; }
    public int sinkId() { return sinkId; }
    public RoutingGraph base() { return base; }

    public GeoPoint pointOf(int nodeId) {
        if (nodeId == sourceId) return origin;
        if (nodeId == sinkId) return destination;
        return base.node(nodeId).point();
    }

    public List<Edge> edgesFrom(int nodeId) {
        if (nodeId == sourceId) return sourceEdges;
        if (nodeId == sinkId) return List.of();

        List<Edge> baseEdges = base.edgesFrom(nodeId);
        List<Edge> sinkEdges = extraToSink[nodeId];
        if (sinkEdges == null) return baseEdges;

        // Only allocate a combined list for the few nodes within radius of destination
        List<Edge> combined = new ArrayList<>(baseEdges.size() + 1);
        combined.addAll(baseEdges);
        combined.addAll(sinkEdges);
        return combined;
    }

    private static double walkMinutes(GeoPoint a, GeoPoint b, CostProperties props) {
        double meters = GeoMath.haversineMeters(a, b);
        return meters * props.detourFactor() / props.walkMetersPerMinute();
    }
}