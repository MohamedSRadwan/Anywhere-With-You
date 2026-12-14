package com.sweetpotato.anywherewithyou.routing.graph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;

public final class IterativePenaltyRouter {

    private static final double PENALTY_MULTIPLIER = 1.8;

    private final DijkstraRouter dijkstraRouter;

    public IterativePenaltyRouter() {
        this(new DijkstraRouter());
    }

    public IterativePenaltyRouter(DijkstraRouter dijkstraRouter) {
        this.dijkstraRouter = Objects.requireNonNull(dijkstraRouter, "dijkstraRouter must not be null");
    }

    public List<Journey> findJourneys(QueryGraph graph, int maxResults) {
        Objects.requireNonNull(graph, "graph must not be null");
        if (maxResults <= 0) {
            return List.of();
        }

        Map<Long, Double> routeMultipliers = new HashMap<>();
        Set<List<Long>> seenSignatures = new HashSet<>();
        List<Journey> results = new ArrayList<>();

        int maxAttempts = maxResults * 2;
        for (int attempt = 0; attempt < maxAttempts && results.size() < maxResults; attempt++) {
            Optional<Journey> candidate = dijkstraRouter.findShortest(graph, routeMultipliers);
            if (candidate.isEmpty()) {
                break; // destination unreachable
            }

            Journey journey = candidate.get();
            List<Long> signature = extractSignature(journey);

            if (seenSignatures.add(signature)) {
                results.add(journey);
            }

            // If it's a pure walk (no rides to penalize), no further re-routing is possible
            if (signature.isEmpty()) {
                break;
            }

            // Penalize each distinct route used in this journey so the next iteration explores alternatives
            for (Long revId : Set.copyOf(signature)) {
                routeMultipliers.merge(revId, PENALTY_MULTIPLIER, (oldVal, factor) -> oldVal * factor);
            }
        }

        // Re-sort by actual physical travel time before returning
        results.sort(Comparator.comparingDouble(Journey::totalMinutes));
        return List.copyOf(results);
    }

    private static List<Long> extractSignature(Journey journey) {
        List<Long> revisionIds = new ArrayList<>();
        for (Leg leg : journey.legs()) {
            if (leg instanceof Leg.Ride ride) {
                revisionIds.add(ride.revisionId());
            }
        }
        return List.copyOf(revisionIds);
    }
}