package com.sweetpotato.anywherewithyou.routing.graph;

import com.sweetpotato.anywherewithyou.routing.model.Journey;

import java.util.*;

public final class IterativePenaltyRouter {

    private static final double PENALTY_MULTIPLIER = 1.8;

    private record State(int nodeId, double score) implements Comparable<State> {
        @Override
        public int compareTo(State other) {
            return Double.compare(this.score, other.score);
        }
    }

    public List<Journey> findJourneys(QueryGraph graph, int maxResults) {
        Map<Long, Double> routeMultipliers = new HashMap<>();
        Set<List<Long>> seenSignatures = new HashSet<>();
        List<Journey> results = new ArrayList<>();

        int maxAttempts = maxResults * 2;
        for (int attempt = 0; attempt < maxAttempts && results.size() < maxResults; attempt++) {
            Optional<Journey> candidate = runSingleDijkstra(graph, routeMultipliers);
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

            // Penalize every route used in this journey so the next iteration avoids them
            for (Long revId : signature) {
                routeMultipliers.merge(revId, PENALTY_MULTIPLIER, (oldVal, factor) -> oldVal * factor);
            }
        }

        // Re-sort by actual travel time before returning
        results.sort(Comparator.comparingDouble(Journey::totalMinutes));
        return results;
    }

    private Optional<Journey> runSingleDijkstra(
            QueryGraph graph, Map<Long, Double> routeMultipliers) {
        int n = graph.totalNodes();
        double[] dist = new double[n];
        int[] parent = new int[n];
        Edge[] parentEdge = new Edge[n];

        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);

        int s = graph.sourceId();
        int t = graph.sinkId();
        dist[s] = 0.0;

        PriorityQueue<State> pq = new PriorityQueue<>();
        pq.add(new State(s, 0.0));

        while (!pq.isEmpty()) {
            State cur = pq.poll();
            if (cur.score() > dist[cur.nodeId()]) continue;
            if (cur.nodeId() == t) break;

            for (RoutingGraph.Edge edge : graph.edgesFrom(cur.nodeId())) {
                double edgeScore = edge.scoreMinutes();

                // Apply penalty only when boarding a previously used route
                if (edge.kind() == RoutingGraph.EdgeKind.BOARD) {
                    RoutingGraph.RideNode rideNode = (RoutingGraph.RideNode) graph.base().node(edge.to());
                    long revId = graph.base().route(rideNode.routeIndex()).revisionId();
                    edgeScore *= routeMultipliers.getOrDefault(revId, 1.0);
                }

                double nextScore = cur.score() + edgeScore;
                if (nextScore < dist[edge.to()]) {
                    dist[edge.to()] = nextScore;
                    parent[edge.to()] = cur.nodeId();
                    parentEdge[edge.to()] = edge;
                    pq.add(new State(edge.to(), nextScore));
                }
            }
        }

        return parent[t] == -1 ? Optional.empty() : Optional.of(buildJourney(graph, parent, parentEdge));
    }
}