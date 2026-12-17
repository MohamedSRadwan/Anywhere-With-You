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

    /**
     * Up to {@code maxResults} journeys, fastest first: distinct transit options that beat
     * walking and satisfy {@code maxWalkMinutes} per walk leg, plus the walk itself if acceptable
     * and room remains.
     */
    public List<Journey> findJourneys(QueryGraph graph, int maxResults, double maxWalkMinutes) {
        Objects.requireNonNull(graph, "graph must not be null");
        if (Double.isNaN(maxWalkMinutes) || maxWalkMinutes < 0.0) {
            throw new IllegalArgumentException("maxWalkMinutes must be non-negative");
        }
        if (maxResults <= 0) {
            return List.of();
        }

        Optional<Journey> walk = dijkstraRouter.findWalk(graph)
                .filter(w -> isAcceptable(w, maxWalkMinutes));
        double walkMinutes = walk.map(Journey::totalMinutes).orElse(Double.POSITIVE_INFINITY);

        Map<Long, Double> routeMultipliers = new HashMap<>();
        Set<List<Long>> seenSignatures = new HashSet<>();
        List<Journey> results = new ArrayList<>();

        int maxAttempts = maxResults * 2;
        for (int attempt = 0; attempt < maxAttempts && results.size() < maxResults; attempt++) {
            Optional<Journey> candidate = dijkstraRouter.findTransit(graph, routeMultipliers);
            if (candidate.isEmpty()) {
                break; // no transit journey at all
            }

            Journey journey = candidate.get();
            List<Long> signature = extractSignature(journey);

            // Check acceptability BEFORE seenSignatures.add so a rejected candidate
            // does not poison its route signature for later iterations.
            if (journey.totalMinutes() < walkMinutes &&
                    isAcceptable(journey, maxWalkMinutes)
                    && seenSignatures.add(signature)) {
                results.add(journey);
            }

            // Penalize each distinct route used even if rejected so the loop moves on
            for (Long revisionId : Set.copyOf(signature)) {
                routeMultipliers.merge(revisionId, PENALTY_MULTIPLIER, (old, factor) -> old * factor);
            }
        }

        walk.ifPresent(results::add);

        // Sort by actual travel time, breaking ties by fare
        results.sort(Comparator.comparingDouble(Journey::totalMinutes)
                .thenComparing(j -> j.totalFare() != null ? j.totalFare() : UNKNOWN_FARE_SORT_KEY));
        return List.copyOf(results.subList(0, Math.min(maxResults, results.size())));
    }

    private static boolean isAcceptable(Journey journey, double maxWalkMinutes) {
        for (Leg leg : journey.legs()) {
            if (leg instanceof Leg.Walk walk && walk.minutes() > maxWalkMinutes) {
                return false;
            }
        }
        return true;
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