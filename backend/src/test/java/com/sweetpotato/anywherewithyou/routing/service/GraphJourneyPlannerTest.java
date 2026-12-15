package com.sweetpotato.anywherewithyou.routing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.graph.GraphProperties;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphBuilder;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphProvider;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;

class GraphJourneyPlannerTest {

    private static final CostProperties COST = new CostProperties(500, 5, 80, 1.3);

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
                COST,
                graphProps(1000.0, 30),
                directFallback);

        List<Journey> result = planner.plan(origin, dest);
        assertThat(result).isEqualTo(expected);
        verify(directFallback).plan(origin, dest);
    }

    /** The walk cap has to cover the walk to the edge of the larger search radius. */
    @Nested
    class WalkCapInvariant {

        @Test
        void acceptsTheDefaults() {
            // radius 500 m, fallback 1000 m, cap 20 min: the largest walk is 16.25 min
            assertThatCode(() -> plannerWith(COST, graphProps(1000.0, 20))).doesNotThrowAnyException();
        }

        @Test
        void acceptsACapExactlyAtTheFallbackRadiusWalkTime() {
            // 1000 m * 1.3 / 80 m/min = 16.25 min
            assertThatCode(() -> plannerWith(COST, graphProps(1000.0, 16.25))).doesNotThrowAnyException();
        }

        @Test
        void rejectsACapBelowTheFallbackRadiusWalkTime() {
            assertThatThrownBy(() -> plannerWith(COST, graphProps(1000.0, 16.0)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("max-walk-minutes is 16.00")
                    .hasMessageContaining("at least 16.25");
        }

        @Test
        void usesTheLargerOfTheNormalAndTheFallbackRadius() {
            // normal radius 2000 m is bigger than the 1000 m fallback: 2000 * 1.3 / 80 = 32.5 min
            CostProperties wideRadius = new CostProperties(2000, 5, 80, 1.3);

            assertThatThrownBy(() -> plannerWith(wideRadius, graphProps(1000.0, 20)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("at least 32.50");
            assertThatCode(() -> plannerWith(wideRadius, graphProps(1000.0, 32.5))).doesNotThrowAnyException();
        }

        @Test
        void takesTheDetourFactorAndWalkingSpeedIntoAccount() {
            // 1000 m * 1.5 / 50 m/min = 30 min
            CostProperties slowWalker = new CostProperties(500, 5, 50, 1.5);

            assertThatThrownBy(() -> plannerWith(slowWalker, graphProps(1000.0, 29.9)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("at least 30.00");
            assertThatCode(() -> plannerWith(slowWalker, graphProps(1000.0, 30))).doesNotThrowAnyException();
        }

        @Test
        void rejectsACapThatIsNotANumber() {
            assertThatThrownBy(() -> plannerWith(COST, graphProps(1000.0, Double.NaN)))
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    private static GraphProperties graphProps(double fallbackRadiusMeters, double maxWalkMinutes) {
        return new GraphProperties(0.5, 3.0, 1.5, fallbackRadiusMeters, 10, maxWalkMinutes, 10);
    }

    private static GraphJourneyPlanner plannerWith(CostProperties cost, GraphProperties graph) {
        return new GraphJourneyPlanner(
                mock(RoutingGraphProvider.class), cost, graph, mock(DirectJourneyPlanner.class));
    }
}