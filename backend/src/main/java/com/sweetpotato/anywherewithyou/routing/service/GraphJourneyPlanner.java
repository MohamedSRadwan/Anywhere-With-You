package com.sweetpotato.anywherewithyou.routing.service;

import java.util.List;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.graph.GraphProperties;
import com.sweetpotato.anywherewithyou.routing.graph.IterativePenaltyRouter;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphHolder;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;

@Component
@Primary
public class GraphJourneyPlanner implements JourneyPlanner {

    private final RoutingGraphHolder graphHolder;
    private final IterativePenaltyRouter router;
    private final CostProperties costProps;
    private final GraphProperties graphProps;
    private final DirectJourneyPlanner fallbackDirectPlanner;

    public GraphJourneyPlanner(
            RoutingGraphHolder graphHolder,
            CostProperties costProps,
            GraphProperties graphProps,
            DirectJourneyPlanner fallbackDirectPlanner) {
        this.graphHolder = graphHolder;
        this.router = new IterativePenaltyRouter();
        this.costProps = costProps;
        this.graphProps = graphProps;
        this.fallbackDirectPlanner = fallbackDirectPlanner;
    }

    @Override
    public List<Journey> plan(GeoPoint origin, GeoPoint destination) {
        RoutingGraph base = graphHolder.get();
        if (base.nodeCount() == 0) {
            return fallbackDirectPlanner.plan(origin, destination);
        }

        // Try 500m radius first, then 1km fallback if nothing is found
        List<Journey> results = searchWithRadius(base, origin, destination, costProps.radiusMeters());
        if (results.isEmpty() && graphProps.fallbackRadiusMeters() > costProps.radiusMeters()) {
            results = searchWithRadius(base, origin, destination, graphProps.fallbackRadiusMeters());
        }
        return results;
    }

    private List<Journey> searchWithRadius(
            RoutingGraph base, GeoPoint origin, GeoPoint destination, double radius) {
        QueryGraph queryGraph = new QueryGraph(
                base, origin, destination, radius, graphProps.walkPenaltyGamma(), costProps);
        return router.findJourneys(queryGraph, graphProps.maxResults());
    }
}