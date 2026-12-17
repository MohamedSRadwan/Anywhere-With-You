package com.sweetpotato.anywherewithyou.routing.graph;

import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

/** A vertex of the routing graph. Its id is its index in the graph's node list. */
public sealed interface Node {

    int id();

    GeoPoint point();

    /** A junction, or a subdivision point along a road (roadNodeId = -1). */
    record Street(int id, long roadNodeId, GeoPoint point) implements Node {}

    /** Being on board route {@code routeIndex} while at street node {@code streetNodeId}. */
    record Ride(int id, int routeIndex, int streetNodeId, GeoPoint point) implements Node {}
}
