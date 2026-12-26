package com.sweetpotato.anywherewithyou.routing.graph;

import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

import java.util.List;

/** A directed edge of the routing graph. */
public sealed interface Edge {

    /** Head node id. */
    int to();

    /** The weight Dijkstra minimizes (may include fare and penalties). */
    double score();

    /** The time shown to the rider. */
    double actualMinutes();


    /** Street to street, or between the virtual source/sink and the network.
     * {@code geometry} runs from tail to head, both included, and must not be modified.
     */
    record Walk(int to, double score, double actualMinutes, List<GeoPoint> geometry) implements Edge {}

    /** Street node to ride node: waiting for and paying for a route. */
    record Board(int to, int routeIndex, double score, double actualMinutes) implements Edge {}

    /** Ride node to the next ride node of the same route.
     * {@code geometry} runs from tail to head, both included, and must not be modified.
     */
    record Ride(int to, double score, double actualMinutes,List<GeoPoint> geometry) implements Edge {}

    /** Ride node back to its street node. Free. */
    record Alight(int to) implements Edge {
        @Override
        public double score() {
            return 0.0;
        }

        @Override
        public double actualMinutes() {
            return 0.0;
        }
    }
}
