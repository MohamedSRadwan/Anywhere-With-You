package com.sweetpotato.anywherewithyou.routing.search;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import com.sweetpotato.anywherewithyou.routing.graph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.model.Journey;

public final class DijkstraRouter {

    private static final double FLAT_PENALTY_MINUTES = 10.0;

    private final JourneyAssembler assembler = new JourneyAssembler();

    private record State(int nodeId, double score) implements Comparable<State> {
        @Override
        public int compareTo(State other) {
            return Double.compare(this.score, other.score);
        }
    }

    public Optional<Journey> findShortest(QueryGraph graph) {
        return findShortest(graph, Map.of(), true);
    }

    Optional<Journey> findShortest(
            QueryGraph graph,
            Map<Long, Double> routeBoardMultipliers,
            boolean allowDirectWalk) {
        Objects.requireNonNull(graph, "graph must not be null");
        Objects.requireNonNull(routeBoardMultipliers, "routeBoardMultipliers must not be null");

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
            if (cur.score() > dist[cur.nodeId()]) continue; // stale heap entry
            if (cur.nodeId() == t) break;                   // sink settled -> optimal path found

            for (Edge edge : graph.edgesFrom(cur.nodeId())) {
                if (!allowDirectWalk
                        && cur.nodeId() == s
                        && edge.to() == t
                        && edge instanceof Edge.Walk) {
                    continue;
                }

                double edgeScore = edge.scoreMinutes();

                if (!routeBoardMultipliers.isEmpty() && edge instanceof Edge.Board board) {
                    long revId = graph.base().route(board.routeIndex()).revisionId();
                    double mult = routeBoardMultipliers.getOrDefault(revId, 1.0);
                    if (mult > 1.0) {
                        edgeScore = edgeScore * mult + FLAT_PENALTY_MINUTES * (mult - 1.0);
                    }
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

        if (parent[t] == -1) {
            return Optional.empty(); // destination unreachable
        }

        return Optional.of(assembler.assemble(graph, parent, parentEdge));
    }
}
