package com.sweetpotato.anywherewithyou.routing.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.EdgeKind;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.Node;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.StreetNode;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

class RoutingGraphAndQueryGraphTest {

    private static final CostProperties COST = new CostProperties(500, 5, 80, 1.3);

    @Test
    void findStreetNodesWithin_returnsOnlyNodesInsideRadius() {
        GeoPoint raml = new GeoPoint(31.201459, 29.901005);
        GeoPoint nearRaml = new GeoPoint(31.202000, 29.902000);  // ~112 m away
        GeoPoint victoria = new GeoPoint(31.248617, 29.969745);  // ~8.4 km away

        List<Node> nodes = List.of(
                new StreetNode(0, 100L, raml),
                new StreetNode(1, 101L, nearRaml),
                new StreetNode(2, 102L, victoria));
        RoutingGraph graph = new RoutingGraph(nodes, List.of(List.of(), List.of(), List.of()), List.of());

        List<StreetNode> found = graph.findStreetNodesWithin(raml, 500.0);
        assertThat(found).extracting(StreetNode::id).containsExactlyInAnyOrder(0, 1);
    }

    @Test
    void queryGraph_addsVirtualSourceSinkAndDirectWalkWithoutMutatingBase() {
        GeoPoint p0 = new GeoPoint(31.2000, 29.9000);
        GeoPoint p1 = new GeoPoint(31.2100, 29.9000);

        List<Node> nodes = List.of(
                new StreetNode(0, 1L, p0),
                new StreetNode(1, 2L, p1));
        RoutingGraph base = new RoutingGraph(nodes, List.of(List.of(), List.of()), List.of());

        QueryGraph qg = new QueryGraph(base, p0, p1, 500.0, 1.5, COST);

        assertThat(qg.totalNodes()).isEqualTo(4);
        assertThat(qg.sourceId()).isEqualTo(2);
        assertThat(qg.sinkId()).isEqualTo(3);

        // Source connects to node 0 + direct walk to sink (3)
        assertThat(qg.edgesFrom(qg.sourceId()))
                .extracting(Edge::to, Edge::kind)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(0, EdgeKind.WALK),
                        org.assertj.core.groups.Tuple.tuple(3, EdgeKind.WALK));

        // Node 1 gets an extra edge to sink, while base graph remains untouched
        assertThat(qg.edgesFrom(1)).hasSize(1);
        assertThat(qg.edgesFrom(1).get(0).to()).isEqualTo(qg.sinkId());
        assertThat(base.edgesFrom(1)).isEmpty();
        assertThat(qg.edgesFrom(qg.sinkId())).isEmpty();
    }
}