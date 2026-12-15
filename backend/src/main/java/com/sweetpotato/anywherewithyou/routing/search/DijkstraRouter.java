package com.sweetpotato.anywherewithyou.routing.search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;

import com.sweetpotato.anywherewithyou.routing.graph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.model.Journey;

/**
 * Dijkstra over states (v, b), where v is a graph node and b records whether a ride edge
 * has been used. A walking journey ends at (t, 0) with boarding disabled; a transit
 * journey must end at (t, 1), so walking can never stand in for it.
 */
public final class DijkstraRouter {

    private static final double FLAT_PENALTY_MINUTES = 10.0;

    private final JourneyAssembler assembler = new JourneyAssembler();

    private record State(int id, double score) implements Comparable<State> {
        @Override
        public int compareTo(State other) {
            return Double.compare(this.score, other.score);
        }
    }

    /**
     * The best journey that uses no route at all.
     */
    public Optional<Journey> findWalk(QueryGraph graph) {
        return search(graph, Map.of(), false);
    }

    /**
     * The best journey that rides at least one route.
     */
    public Optional<Journey> findTransit(QueryGraph graph) {
        return findTransit(graph, Map.of());
    }

    Optional<Journey> findTransit(QueryGraph graph, Map<Long, Double> routeBoardMultipliers) {
        return search(graph, routeBoardMultipliers, true);
    }

    private Optional<Journey> search(QueryGraph graph, Map<Long, Double> routeBoardMultipliers, boolean transit) {
        Objects.requireNonNull(graph, "graph must not be null");
        Objects.requireNonNull(routeBoardMultipliers, "routeBoardMultipliers must not be null");

        // state id = 2 * node + ridden
        int states = 2 * graph.totalNodes();
        double[] dist = new double[states];
        int[] parent = new int[states];
        Edge[] parentEdge = new Edge[states];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);

        int start = 2 * graph.sourceId();
        int goal = 2 * graph.sinkId() + (transit ? 1 : 0);
        dist[start] = 0.0;

        PriorityQueue<State> queue = new PriorityQueue<>();
        queue.add(new State(start, 0.0));

        while (!queue.isEmpty()) {
            State current = queue.poll();
            if (current.score() > dist[current.id()]) continue; // stale heap entry
            if (current.id() == goal) break;

            int node = current.id() / 2;
            int ridden = current.id() % 2;

            for (Edge edge : graph.edgesFrom(node)) {
                if (!transit && edge instanceof Edge.Board) continue;

                double score = edge.scoreMinutes();
                if (edge instanceof Edge.Board board) {
                    score = penalized(graph, board, routeBoardMultipliers);
                }

                int next = 2 * edge.to() + (edge instanceof Edge.Ride ? 1 : ridden);
                double nextScore = current.score() + score;
                if (nextScore < dist[next]) {
                    dist[next] = nextScore;
                    parent[next] = current.id();
                    parentEdge[next] = edge;
                    queue.add(new State(next, nextScore));
                }
            }
        }

        if (dist[goal] == Double.POSITIVE_INFINITY) {
            return Optional.empty();
        }

        List<Edge> path = new ArrayList<>();
        for (int state = goal; state != start; state = parent[state]) {
            path.add(parentEdge[state]);
        }
        Collections.reverse(path);
        return Optional.of(assembler.assemble(graph, path));
    }

    private static double penalized(QueryGraph graph, Edge.Board board, Map<Long, Double> routeBoardMultipliers) {
        long revisionId = graph.route(board.routeIndex()).revisionId();
        double multiplier = routeBoardMultipliers.getOrDefault(revisionId, 1.0);
        if (multiplier <= 1.0) {
            return board.scoreMinutes();
        }
        return board.scoreMinutes() * multiplier + FLAT_PENALTY_MINUTES * (multiplier - 1.0);
    }
}
