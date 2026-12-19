package com.sweetpotato.anywherewithyou.routing.service;

import java.util.List;
import java.util.Locale;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.graph.GraphProperties;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphProvider;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.search.IterativePenaltyRouter;

@Component
@Primary
public class GraphJourneyPlanner implements JourneyPlanner {

    private static final double EPSILON = 1e-9;

    private final RoutingGraphProvider graphProvider;
    private final IterativePenaltyRouter router;
    private final CostProperties costProps;
    private final GraphProperties graphProps;
    private final DirectJourneyPlanner fallbackDirectPlanner;

    public GraphJourneyPlanner(
            RoutingGraphProvider graphProvider,
            CostProperties costProps,
            GraphProperties graphProps,
            DirectJourneyPlanner fallbackDirectPlanner) {
        requireWalkCapCoversSearchRadius(costProps, graphProps);
        this.graphProvider = graphProvider;
        this.router = new IterativePenaltyRouter();
        this.costProps = costProps;
        this.graphProps = graphProps;
        this.fallbackDirectPlanner = fallbackDirectPlanner;
    }


    private static void requireWalkCapCoversSearchRadius(CostProperties costProps, GraphProperties graphProps) {
        double largestRadiusMeters = Math.max(costProps.radiusMeters(), graphProps.fallbackRadiusMeters());
        double requiredMinutes = largestRadiusMeters * costProps.detourFactor() / costProps.walkMetersPerMinute();

        if (!(graphProps.maxWalkMinutes() >= requiredMinutes - EPSILON)) {
            throw new IllegalStateException(String.format(Locale.ROOT,
                    "routing.graph.max-walk-minutes is %.2f but must be at least %.2f to cover the search radius",
                    graphProps.maxWalkMinutes(), requiredMinutes));
        }
    }

    @Override
    public List<Journey> plan(GeoPoint origin, GeoPoint destination) {
        RoutingGraph base = graphProvider.current();
        if (base.nodeCount() == 0) {
            return fallbackDirectPlanner.plan(origin, destination);
        }

        // Try the normal radius first, then the wider one if only walking was found
        List<Journey> results = searchWithRadius(base, origin, destination, costProps.radiusMeters());
        if (!hasRide(results) && graphProps.fallbackRadiusMeters() > costProps.radiusMeters()) {
            results = searchWithRadius(base, origin, destination, graphProps.fallbackRadiusMeters());
        }
        return results;
    }

    private static boolean hasRide(List<Journey> journeys) {
        return journeys.stream()
                .anyMatch(journey -> journey.legs().stream().anyMatch(Leg.Ride.class::isInstance));
    }

    private List<Journey> searchWithRadius(RoutingGraph base, GeoPoint origin, GeoPoint destination, double radius) {
        QueryGraph queryGraph = new QueryGraph(
                base, origin, destination, radius, graphProps.walkPenaltyGamma(), costProps);
        return router.findJourneys(queryGraph, graphProps.maxResults(), graphProps.maxWalkMinutes());
    }
}