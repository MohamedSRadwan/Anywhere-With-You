package com.sweetpotato.anywherewithyou.routing.search;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.sweetpotato.anywherewithyou.routing.graph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RouteMeta;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;

/** Turns a source-to-sink edge path into the legs of a journey. */
final class JourneyAssembler {

    Journey assemble(QueryGraph graph, List<Edge> path) {
        List<Leg> legs = new ArrayList<>();
        double totalMinutes = 0.0;
        BigDecimal totalFare = BigDecimal.ZERO;
        boolean hasUnknownFare = false;

        int tail = graph.sourceId(); // tail node of path.get(i)
        int i = 0;
        while (i < path.size()) {
            switch (path.get(i)) {
                case Edge.Walk _ -> {
                    GeoPoint from = graph.pointOf(tail);
                    List<GeoPoint> geometry = new ArrayList<>();
                    geometry.add(from);
                    double minutes = 0.0;
                    while (i < path.size() && path.get(i) instanceof Edge.Walk walk) {
                        minutes += walk.actualMinutes();
                        tail = walk.to();
                        append(geometry, walk.geometry());
                        i++;
                    }
                    // A zero-length walk still needs two points to be a valid line.
                    if (geometry.size() < 2) {
                        geometry.add(graph.pointOf(tail));
                    }
                    legs.add(new Leg.Walk(from, graph.pointOf(tail), minutes, List.copyOf(geometry)));
                    totalMinutes += minutes;
                }
                case Edge.Board board -> {
                    RouteMeta meta = graph.route(board.routeIndex());
                    // A zero-length ride still needs two points to be a valid line.
                    List<GeoPoint> geometry = new ArrayList<>();
                    geometry.add(graph.pointOf(board.to()));
                    double rideMinutes = 0.0;
                    int rideEdges = 0;
                    tail = board.to();
                    i++;

                    while (i < path.size() && path.get(i) instanceof Edge.Ride ride) {
                        rideMinutes += ride.actualMinutes();
                        append(geometry, ride.geometry());
                        tail = ride.to();
                        rideEdges++;
                        i++;
                    }
                    if (rideEdges == 0) {
                        throw new IllegalStateException(
                                "Ride leg on revision " + meta.revisionId()
                                        + " must traverse at least one RIDE edge");
                    }
                    if (i < path.size() && path.get(i) instanceof Edge.Alight alight) {
                        tail = alight.to();
                        i++;
                    }

                    legs.add(new Leg.Ride(
                            meta.revisionId(), meta.titleEn(), meta.titleAr(), meta.vehicleType(),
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
                case Edge.Ride _ -> throw new IllegalStateException("Ride edge without boarding");
                case Edge.Alight _ -> throw new IllegalStateException("Alight edge without boarding");
            }
        }

        return new Journey(List.copyOf(legs), totalMinutes, hasUnknownFare ? null : totalFare);
    }

    /** Appends an edge's points, skipping any that repeats the point before it. */
    private static void append(List<GeoPoint> geometry, List<GeoPoint> edgeGeometry) {
        for (GeoPoint point : edgeGeometry) {
            if (!point.equals(geometry.getLast())) {
                geometry.add(point);
            }
        }
    }
}