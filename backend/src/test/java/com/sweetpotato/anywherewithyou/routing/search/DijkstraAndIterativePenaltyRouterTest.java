package com.sweetpotato.anywherewithyou.routing.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.graph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.Node;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RouteMeta;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

class DijkstraAndIterativePenaltyRouterTest {
    private static final CostProperties COST = new CostProperties(500, 5, 80, 1.3);

    private static final GeoPoint RAML = new GeoPoint(31.2015, 29.9010);
    private static final GeoPoint VICTORIA = new GeoPoint(31.2486, 29.9697);
    private static final GeoPoint ABU_QIR = new GeoPoint(31.3167, 30.0667);

    private static final int MAX_WALKING_MIN = 20;

    /**
     * Builds a synthetic graph:
     * - StreetNodes: 0 (RAML), 1 (VICTORIA), 2 (ABU_QIR)
     * - Route 10 (revId=10): RAML -> VICTORIA (20 min, 10 EGP, MICROBUS)
     * - Route 11 (revId=11): RAML -> VICTORIA (24 min, 8 EGP, BUS)
     * - Route 20 (revId=20): VICTORIA -> ABU_QIR (25 min, 8.50 EGP, MICROBUS)
     */
    private RoutingGraph buildTransferGraph(BigDecimal route20Fare) {
        List<Node> nodes = new ArrayList<>();
        List<List<Edge>> adj = new ArrayList<>();
        List<RouteMeta> routes = new ArrayList<>();

        // Street nodes 0, 1, 2
        addStreet(nodes, adj, 100L, RAML);
        addStreet(nodes, adj, 101L, VICTORIA);
        addStreet(nodes, adj, 102L, ABU_QIR);

        // Route 0 (revId=10): RAML -> VICTORIA
        addLine(nodes, adj, routes, 10L, "Raml - Victoria Fast", VehicleType.MICROBUS,
                new BigDecimal("10.00"), 5.0, 0, 1, 20.0);

        // Route 1 (revId=11): RAML -> VICTORIA (alternative)
        addLine(nodes, adj, routes, 11L, "Raml - Victoria Bus", VehicleType.BUS,
                new BigDecimal("8.00"), 5.0, 0, 1, 24.0);

        // Route 2 (revId=20): VICTORIA -> ABU_QIR
        addLine(nodes, adj, routes, 20L, "Victoria - Abu Qir", VehicleType.MICROBUS,
                route20Fare, 5.0, 1, 2, 25.0);

        return new RoutingGraph(nodes, adj, routes);
    }

    private void addStreet(List<Node> nodes, List<List<Edge>> adj, long roadNodeId, GeoPoint pt) {
        nodes.add(new Node.Street(nodes.size(), roadNodeId, pt));
        adj.add(new ArrayList<>());
    }

    private void addLine(
            List<Node> nodes, List<List<Edge>> adj, List<RouteMeta> routes,
            long revId, String title, VehicleType vehicleType, BigDecimal fare,
            double waitMin, int fromStreet, int toStreet, double rideMin) {
        int routeIdx = routes.size();
        routes.add(new RouteMeta(revId, title, title, vehicleType, fare, waitMin));

        double fareVal = fare != null ? fare.doubleValue() : 0.0;
        double boardScore = waitMin + 0.5 * fareVal + 3.0;

        int rStart = nodes.size();
        nodes.add(new Node.Ride(rStart, routeIdx, fromStreet, nodes.get(fromStreet).point()));
        adj.add(new ArrayList<>());
        adj.get(fromStreet).add(new Edge.Board(rStart, routeIdx, boardScore, waitMin));
        adj.get(rStart).add(new Edge.Alight(fromStreet));

        int rEnd = nodes.size();
        nodes.add(new Node.Ride(rEnd, routeIdx, toStreet, nodes.get(toStreet).point()));
        adj.add(new ArrayList<>());
        adj.get(toStreet).add(new Edge.Board(rEnd, routeIdx, boardScore, waitMin));
        adj.get(rEnd).add(new Edge.Alight(toStreet));

        adj.get(rStart).add(new Edge.Ride(
                rEnd,
                rideMin,
                rideMin,
                List.of(nodes.get(fromStreet).point(), nodes.get(toStreet).point())));
    }

    @Test
    void dijkstra_findsTransferJourneyRamlToAbuQir() {
        RoutingGraph base = buildTransferGraph(new BigDecimal("8.50"));
        QueryGraph qg = new QueryGraph(base, RAML, ABU_QIR, 500.0, 1.5, COST);

        Optional<Journey> result = new DijkstraRouter().findTransit(qg);
        assertThat(result).isPresent();

        Journey journey = result.get();
        List<Leg.Ride> rides = journey.legs().stream()
                .filter(l -> l instanceof Leg.Ride)
                .map(l -> (Leg.Ride) l)
                .toList();

        assertThat(rides).hasSize(2);
        assertThat(rides).extracting(Leg.Ride::revisionId).containsExactly(10L, 20L);
        assertThat(journey.totalFare()).isEqualByComparingTo("18.50");
        // 5 wait + 20 ride + 5 wait + 25 ride = 55 min (0m walk at exact endpoints)
        assertThat(journey.totalMinutes()).isCloseTo(55.0, within(0.01));
    }

    @Test
    void dijkstra_propagatesNullTotalFareWhenAnyLegFareIsUnknown() {
        RoutingGraph base = buildTransferGraph(null);
        QueryGraph qg = new QueryGraph(base, RAML, ABU_QIR, 500.0, 1.5, COST);

        Journey journey = new DijkstraRouter().findTransit(qg).orElseThrow();
        assertThat(journey.totalFare()).isNull();
    }

    @Test
    void iterativePenaltyRouter_returnsMultipleDistinctAlternativesSortedByTime() {
        RoutingGraph base = buildTransferGraph(new BigDecimal("8.50"));
        QueryGraph qg = new QueryGraph(base, RAML, ABU_QIR, 500.0, 1.5, COST);

        List<Journey> journeys = new IterativePenaltyRouter().findJourneys(qg, 5,MAX_WALKING_MIN);

        // Expect [10, 20] (55 min) and [11, 20] (59 min)
        List<List<Long>> signatures = journeys.stream()
                .map(j -> j.legs().stream()
                        .filter(l -> l instanceof Leg.Ride)
                        .map(l -> ((Leg.Ride) l).revisionId())
                        .toList())
                .toList();

        assertThat(signatures).containsSubsequence(List.of(10L, 20L), List.of(11L, 20L));
        assertThat(journeys.get(0).totalMinutes()).isLessThanOrEqualTo(journeys.get(1).totalMinutes());
    }

    @Test
    void iterativePenaltyRouter_returnsEmptyWhenMaxResultsIsNonPositive() {
        RoutingGraph base = buildTransferGraph(new BigDecimal("8.50"));
        QueryGraph qg = new QueryGraph(base, RAML, VICTORIA, 500.0, 1.5, COST);

        assertThat(new IterativePenaltyRouter().findJourneys(qg, 0,MAX_WALKING_MIN)).isEmpty();
    }

    /**
     * Two stops about 1.2 km apart, joined by a 1.4 km street and by one bus line.
     */
    private RoutingGraph buildWalkAndBusGraph(GeoPoint from, GeoPoint to, double rideMin, String fare) {
        List<Node> nodes = new ArrayList<>();
        List<List<Edge>> adj = new ArrayList<>();
        List<RouteMeta> routes = new ArrayList<>();
        addStreet(nodes, adj, 100L, from);
        addStreet(nodes, adj, 101L, to);
        double walkMin = 1400.0 / 80.0;
        adj.get(0).add(new Edge.Walk(1, walkMin * 1.5, walkMin, List.of(from, to)));
        addLine(nodes, adj, routes, 30L, "Bus", VehicleType.BUS, new BigDecimal(fare), 5.0, 0, 1, rideMin);
        return new RoutingGraph(nodes, adj, routes);
    }

    @Test
    void walkingDoesNotHideAFasterButPricierBus() {
        GeoPoint from = new GeoPoint(31.2000, 29.9000);
        GeoPoint to = new GeoPoint(31.2111, 29.9000);
        // walk: 17.5 min, score 26.25; bus: 13 min, score 36
        RoutingGraph base = buildWalkAndBusGraph(from, to, 8.0, "40.00");
        QueryGraph qg = new QueryGraph(base, from, to, 500.0, 1.5, COST);

        List<Journey> journeys = new IterativePenaltyRouter().findJourneys(qg, 5,MAX_WALKING_MIN);

        assertThat(journeys).hasSize(2);
        assertThat(journeys.get(0).totalMinutes()).isCloseTo(13.0, within(0.01));
        assertThat(journeys.get(1).totalMinutes()).isCloseTo(17.5, within(0.01));
    }

    @Test
    void busSlowerThanWalkingIsNotSuggested() {
        GeoPoint from = new GeoPoint(31.2000, 29.9000);
        GeoPoint to = new GeoPoint(31.2111, 29.9000);
        RoutingGraph base = buildWalkAndBusGraph(from, to, 20.0, "5.00");
        QueryGraph qg = new QueryGraph(base, from, to, 500.0, 1.5, COST);

        List<Journey> journeys = new IterativePenaltyRouter().findJourneys(qg, 5,MAX_WALKING_MIN);

        assertThat(journeys).hasSize(1);
        assertThat(journeys.get(0).totalMinutes()).isCloseTo(17.5, within(0.01));
    }
}
