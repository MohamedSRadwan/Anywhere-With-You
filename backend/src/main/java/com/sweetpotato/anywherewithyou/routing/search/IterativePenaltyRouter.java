package com.sweetpotato.anywherewithyou.routing.search;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;

public final class IterativePenaltyRouter {

    private static final double PENALTY_MULTIPLIER = 1.8;
    private static final BigDecimal UNKNOWN_FARE_SORT_KEY = BigDecimal.valueOf(Double.MAX_VALUE);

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
            boolean allowDirectWalk = !seenSignatures.contains(List.of());
            Optional<Journey> candidate = dijkstraRouter.findShortest(
                    graph, routeMultipliers, allowDirectWalk);
            if (candidate.isEmpty()) {
                break; // destination unreachable
            }

            Journey journey = candidate.get();
            List<Long> signature = extractSignature(journey);

            if (seenSignatures.add(signature)) {
                results.add(journey);
            }

            if (signature.isEmpty()) {
                if (!allowDirectWalk) {
                    break; // multi-hop pure walk with no transit routes to penalize
                }
                continue; // direct walk captured; keep searching for transit alternatives
            }

            // Penalize each distinct route used in this journey so the next iteration explores alternatives
            for (Long revId : Set.copyOf(signature)) {
                routeMultipliers.merge(revId, PENALTY_MULTIPLIER, (oldVal, factor) -> oldVal * factor);
            }
        }

        // Re-sort by actual physical travel time, breaking ties deterministically by fare
        results.sort(Comparator.comparingDouble(Journey::totalMinutes)
                .thenComparing(j -> j.totalFare() != null ? j.totalFare() : UNKNOWN_FARE_SORT_KEY));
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