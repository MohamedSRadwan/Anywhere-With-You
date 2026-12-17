package com.sweetpotato.anywherewithyou.routing.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.math.BigDecimal;
import java.util.List;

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
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;

class JourneyAssemblerTest {

    private static final CostProperties COST = new CostProperties(500, 5, 80, 1.3);

    // An L-shaped street: A to B runs east, B to C runs north.
    private static final GeoPoint A = new GeoPoint(31.2000, 29.9000);
    private static final GeoPoint B = new GeoPoint(31.2000, 29.9100);
    private static final GeoPoint C = new GeoPoint(31.2050, 29.9100);

    private final JourneyAssembler assembler = new JourneyAssembler();

    @Test
    void consecutiveWalkEdgesBecomeOneLegThatFollowsEveryBend() {
        GeoPoint origin = new GeoPoint(31.1995, 29.9000);      // about 55 m south of A
        GeoPoint destination = new GeoPoint(31.2055, 29.9100); // about 55 m north of C
        List<Node> nodes = List.of(
                new Node.Street(0, 1L, A),
                new Node.Street(1, 2L, B),
                new Node.Street(2, 3L, C));
        List<List<Edge>> adjacency = List.of(
                List.of(new Edge.Walk(1, 11.0, 7.0)),
                List.of(new Edge.Walk(2, 6.0, 4.0)),
                List.of());
        RoutingGraph base = new RoutingGraph(nodes, adjacency, List.of());
        QueryGraph graph = new QueryGraph(base, origin, destination, 500.0, 1.5, COST);

        Edge.Walk toA = walkTo(graph.edgesFrom(graph.sourceId()), 0);
        Edge.Walk fromC = walkTo(graph.edgesFrom(2), graph.sinkId());
        List<Edge> path = List.of(toA, base.edgesFrom(0).get(0), base.edgesFrom(1).get(0), fromC);

        Journey journey = assembler.assemble(graph, path);

        assertThat(journey.legs()).hasSize(1);
        Leg.Walk walk = (Leg.Walk) journey.legs().get(0);
        assertThat(walk.from()).isEqualTo(origin);
        assertThat(walk.to()).isEqualTo(destination);
        assertThat(walk.geometry()).containsExactly(origin, A, B, C, destination);

        double expectedMinutes = toA.actualMinutes() + 7.0 + 4.0 + fromC.actualMinutes();
        assertThat(walk.minutes()).isCloseTo(expectedMinutes, within(1e-9));
        assertThat(journey.totalMinutes()).isCloseTo(expectedMinutes, within(1e-9));
        assertThat(journey.totalFare()).isEqualByComparingTo("0");
    }

    @Test
    void walksAroundARideAreSeparateLegsWithTheirOwnGeometry() {
        GeoPoint stopA = new GeoPoint(31.2000, 29.9000);
        GeoPoint stopB = new GeoPoint(31.2100, 29.9000);
        GeoPoint origin = new GeoPoint(31.1995, 29.9000);      // about 55 m south of stopA
        GeoPoint destination = new GeoPoint(31.2105, 29.9000); // about 55 m north of stopB
        VehicleInfo bus = new VehicleInfo("BUS", "Bus", "أتوبيس", "#4285F4");
        List<Node> nodes = List.of(
                new Node.Street(0, 1L, stopA),
                new Node.Street(1, 2L, stopB),
                new Node.Ride(2, 0, 0, stopA),
                new Node.Ride(3, 0, 1, stopB));
        List<List<Edge>> adjacency = List.of(
                List.of(new Edge.Board(2, 0, 13.0, 5.0)),
                List.of(),
                List.of(new Edge.Alight(0), new Edge.Ride(3, 4.0, 4.0)),
                List.of(new Edge.Alight(1)));
        RoutingGraph base = new RoutingGraph(nodes, adjacency,
                List.of(new RouteMeta(10L, "Line", "خط", bus, new BigDecimal("5.00"), 5.0)));
        QueryGraph graph = new QueryGraph(base, origin, destination, 500.0, 1.5, COST);

        Edge.Walk toStopA = walkTo(graph.edgesFrom(graph.sourceId()), 0);
        Edge.Walk fromStopB = walkTo(graph.edgesFrom(1), graph.sinkId());
        List<Edge> path = List.of(
                toStopA,
                base.edgesFrom(0).get(0),   // board
                base.edgesFrom(2).get(1),   // ride
                base.edgesFrom(3).get(0),   // alight
                fromStopB);

        Journey journey = assembler.assemble(graph, path);

        assertThat(journey.legs()).hasSize(3);

        Leg.Walk before = (Leg.Walk) journey.legs().get(0);
        assertThat(before.geometry()).containsExactly(origin, stopA);

        Leg.Ride ride = (Leg.Ride) journey.legs().get(1);
        assertThat(ride.revisionId()).isEqualTo(10L);
        assertThat(ride.board()).isEqualTo(stopA);
        assertThat(ride.alight()).isEqualTo(stopB);
        assertThat(ride.geometry()).containsExactly(stopA, stopB);

        Leg.Walk after = (Leg.Walk) journey.legs().get(2);
        assertThat(after.geometry()).containsExactly(stopB, destination);

        double expectedMinutes = toStopA.actualMinutes() + 5.0 + 4.0 + fromStopB.actualMinutes();
        assertThat(journey.totalMinutes()).isCloseTo(expectedMinutes, within(1e-9));
        assertThat(journey.totalFare()).isEqualByComparingTo("5.00");
    }

    private static Edge.Walk walkTo(List<Edge> edges, int target) {
        return edges.stream()
                .filter(Edge.Walk.class::isInstance)
                .map(Edge.Walk.class::cast)
                .filter(edge -> edge.to() == target)
                .findFirst()
                .orElseThrow();
    }
}
