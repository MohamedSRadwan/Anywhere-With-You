package com.sweetpotato.anywherewithyou.routing.graph;

import java.util.ArrayList;
import java.util.List;

import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

public final class QueryGraph {

    private final RoutingGraph base;
    private final int sourceId;
    private final int sinkId;
    private final GeoPoint origin;
    private final GeoPoint destination;

    private final List<Edge> sourceEdges;
    private final Edge[] walkToSink; // indexed by base node ID; null unless near destination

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
        List<Node.Street> startNodes = base.findStreetNodesWithin(origin, radiusMeters);
        this.sourceEdges = new ArrayList<>(startNodes.size() + 1);
        for (Node.Street sn : startNodes) {
            double walkMin = walkMinutes(origin, sn.point(), costProps);
            sourceEdges.add(new Edge.Walk(sn.id(), walkMin * walkPenaltyGamma, walkMin, List.of(origin, sn.point())));
        }

        // 2. Direct s -> t walk edge (in case walking the whole way is faster than riding)
        double directWalkMin = walkMinutes(origin, destination, costProps);
        sourceEdges.add(new Edge.Walk(sinkId, directWalkMin * walkPenaltyGamma, directWalkMin, List.of(origin, destination)));

        // 3. Connect nearby street nodes -> virtual sink t
        this.walkToSink = new Edge[base.nodeCount()];
        for (Node.Street sn : base.findStreetNodesWithin(destination, radiusMeters)) {
            double walkMin = walkMinutes(sn.point(), destination, costProps);
            walkToSink[sn.id()] = new Edge.Walk(sinkId, walkMin * walkPenaltyGamma, walkMin, List.of(sn.point(), destination));
        }
    }

    public int totalNodes() {
        return base.nodeCount() + 2;
    }

    public int sourceId() {
        return sourceId;
    }

    public int sinkId() {
        return sinkId;
    }

    public RouteMeta route(int routeIndex) {
        return base.route(routeIndex);
    }


    public GeoPoint pointOf(int nodeId) {
        if (nodeId == sourceId) return origin;
        if (nodeId == sinkId) return destination;
        return base.node(nodeId).point();
    }

    public List<Edge> edgesFrom(int nodeId) {
        if (nodeId == sourceId) return sourceEdges;
        if (nodeId == sinkId) return List.of();

        List<Edge> baseEdges = base.edgesFrom(nodeId);
        Edge sinkEdge = walkToSink[nodeId];
        if (sinkEdge == null) return baseEdges;

        // Only allocate a combined list for the few nodes within radius of destination
        List<Edge> combined = new ArrayList<>(baseEdges.size() + 1);
        combined.addAll(baseEdges);
        combined.add(sinkEdge);
        return combined;
    }

    private static double walkMinutes(GeoPoint a, GeoPoint b, CostProperties props) {
        double meters = GeoMath.haversineMeters(a, b);
        return meters * props.detourFactor() / props.walkMetersPerMinute();
    }
}