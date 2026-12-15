package com.sweetpotato.anywherewithyou.routing.search;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.sweetpotato.anywherewithyou.routing.graph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RouteMeta;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;

/** Turns a finished shortest-path tree into the legs of a journey. */
final class JourneyAssembler {

    Journey assemble(QueryGraph graph, int[] parent, Edge[] parentEdge) {
        List<Edge> path = backtrack(graph, parent, parentEdge);

        List<Leg> legs = new ArrayList<>();
        double totalMinutes = 0.0;
        BigDecimal totalFare = BigDecimal.ZERO;
        boolean hasUnknownFare = false;

        int tail = graph.sourceId(); // tail node of path.get(i)
        int i = 0;
        while (i < path.size()) {
            switch (path.get(i)) {
                case Edge.Walk first -> {
                    GeoPoint from = graph.pointOf(tail);
                    double minutes = 0.0;
                    while (i < path.size() && path.get(i) instanceof Edge.Walk walk) {
                        minutes += walk.actualMinutes();
                        tail = walk.to();
                        i++;
                    }
                    legs.add(new Leg.Walk(from, graph.pointOf(tail), minutes));
                    totalMinutes += minutes;
                }
                case Edge.Board board -> {
                    RouteMeta meta = graph.base().route(board.routeIndex());
                    List<GeoPoint> geometry = new ArrayList<>();
                    geometry.add(graph.pointOf(board.to()));
                    double rideMinutes = 0.0;
                    tail = board.to();
                    i++;

                    while (i < path.size() && path.get(i) instanceof Edge.Ride ride) {
                        rideMinutes += ride.actualMinutes();
                        geometry.add(graph.pointOf(ride.to()));
                        tail = ride.to();
                        i++;
                    }
                    if (geometry.size() < 2) {
                        throw new IllegalStateException(
                                "Ride leg on revision " + meta.revisionId()
                                        + " must traverse at least one RIDE edge");
                    }
                    if (i < path.size() && path.get(i) instanceof Edge.Alight alight) {
                        tail = alight.to();
                        i++;
                    }

                    legs.add(new Leg.Ride(
                            meta.revisionId(), meta.titleEn(), meta.titleAr(), meta.vehicle(),
                            geometry.getFirst(), geometry.getLast(),
                            meta.waitMinutes(), rideMinutes, meta.fare(),
                            List.copyOf(geometry)));

                    totalMinutes += meta.waitMinutes() + rideMinutes;
                    if (meta.fare() == null) {
                        hasUnknownFare = true;
                    } else {
                        totalFare = totalFare.add(meta.fare());
                    }
                }
                case Edge.Ride ride -> throw new IllegalStateException("Ride edge without boarding");
                case Edge.Alight alight -> throw new IllegalStateException("Alight edge without boarding");
            }
        }

        return new Journey(List.copyOf(legs), totalMinutes, hasUnknownFare ? null : totalFare);
    }

    /** The edges from source to sink, in travel order. */
    private static List<Edge> backtrack(QueryGraph graph, int[] parent, Edge[] parentEdge) {
        List<Edge> path = new ArrayList<>();
        for (int v = graph.sinkId(); v != graph.sourceId(); v = parent[v]) {
            path.add(parentEdge[v]);
        }
        Collections.reverse(path);
        return path;
    }
}
