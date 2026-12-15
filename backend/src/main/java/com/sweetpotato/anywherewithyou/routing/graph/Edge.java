package com.sweetpotato.anywherewithyou.routing.graph;

/** A directed edge of the routing graph. */
public sealed interface Edge {

    /** Head node id. */
    int to();

    /** The weight Dijkstra minimizes (may include fare and penalties). */
    double scoreMinutes();

    /** The time shown to the rider. */
    double actualMinutes();

    /** Street to street, or between the virtual source/sink and the network. */
    record Walk(int to, double scoreMinutes, double actualMinutes) implements Edge {}

    /** Street node to ride node: waiting for and paying for a route. */
    record Board(int to, int routeIndex, double scoreMinutes, double actualMinutes) implements Edge {}

    /** Ride node to the next ride node of the same route. */
    record Ride(int to, double scoreMinutes, double actualMinutes) implements Edge {}

    /** Ride node back to its street node. Free. */
    record Alight(int to) implements Edge {
        @Override
        public double scoreMinutes() {
            return 0.0;
        }

        @Override
        public double actualMinutes() {
            return 0.0;
        }
    }
}
