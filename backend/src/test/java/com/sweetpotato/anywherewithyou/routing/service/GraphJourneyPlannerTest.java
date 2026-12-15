package com.sweetpotato.anywherewithyou.routing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.graph.GraphProperties;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphBuilder;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphProvider;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;

class GraphJourneyPlannerTest {

    @Test
    void plan_fallsBackToDirectPlannerWhenGraphIsEmpty() {
        RoutingGraphBuilder builder = mock(RoutingGraphBuilder.class);
        when(builder.build()).thenReturn(new RoutingGraph(List.of(), List.of(), List.of()));

        RoutingGraphProvider provider = new RoutingGraphProvider(builder);
        provider.reload();

        DirectJourneyPlanner directFallback = mock(DirectJourneyPlanner.class);
        GeoPoint origin = new GeoPoint(31.20, 29.90);
        GeoPoint dest = new GeoPoint(31.25, 29.97);
        List<Journey> expected = List.of(new Journey(List.of(), 25.0, null));
        when(directFallback.plan(origin, dest)).thenReturn(expected);

        GraphJourneyPlanner planner = new GraphJourneyPlanner(
                provider,
                new CostProperties(500, 5, 80, 1.3),
                new GraphProperties(0.5, 3.0, 1.5, 1000.0, 10, 30, 10),
                directFallback);

        List<Journey> result = planner.plan(origin, dest);
        assertThat(result).isEqualTo(expected);
        verify(directFallback).plan(origin, dest);
    }
}