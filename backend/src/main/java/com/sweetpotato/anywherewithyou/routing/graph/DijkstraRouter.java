package com.sweetpotato.anywherewithyou.routing.graph;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.Edge;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.EdgeKind;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.RideNode;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph.RouteMeta;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;

public final class DijkstraRouter {

    private static final double FLAT_PENALTY_MINUTES = 10.0;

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
                        && edge.kind() == EdgeKind.WALK) {
                    continue;
                }

                double edgeScore = edge.scoreMinutes();

                if (!routeBoardMultipliers.isEmpty() && edge.kind() == EdgeKind.BOARD) {
                    RideNode rideNode = (RideNode) graph.base().node(edge.to());
                    long revId = graph.base().route(rideNode.routeIndex()).revisionId();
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

        return Optional.of(buildJourney(graph, parent, parentEdge));
    }

    private Journey buildJourney(QueryGraph graph, int[] parent, Edge[] parentEdge) {
        // 1. Backtrack from t to s
        List<Integer> pathNodes = new ArrayList<>();
        List<Edge> pathEdges = new ArrayList<>();
        for (int v = graph.sinkId(); v != graph.sourceId(); v = parent[v]) {
            pathNodes.add(v);
            pathEdges.add(parentEdge[v]);
        }
        pathNodes.add(graph.sourceId());
        Collections.reverse(pathNodes);
        Collections.reverse(pathEdges);

        // 2. Collapse consecutive edges into WalkLeg and RideLeg
        List<Leg> legs = new ArrayList<>();
        double totalMinutes = 0.0;
        BigDecimal totalFare = BigDecimal.ZERO;
        boolean hasUnknownFare = false;

        int i = 0;
        while (i < pathEdges.size()) {
            Edge e = pathEdges.get(i);

            if (e.kind() == EdgeKind.WALK) {
                GeoPoint from = graph.pointOf(pathNodes.get(i));
                double walkMin = 0.0;
                while (i < pathEdges.size() && pathEdges.get(i).kind() == EdgeKind.WALK) {
                    walkMin += pathEdges.get(i).actualMinutes();
                    i++;
                }
                GeoPoint to = graph.pointOf(pathNodes.get(i));
                legs.add(new Leg.Walk(from, to, walkMin));
                totalMinutes += walkMin;

            } else if (e.kind() == EdgeKind.BOARD) {
                RideNode firstRideNode = (RideNode) graph.base().node(e.to());
                RouteMeta meta = graph.base().route(firstRideNode.routeIndex());
                GeoPoint boardPoint = firstRideNode.point();

                List<GeoPoint> geometry = new ArrayList<>();
                geometry.add(boardPoint);
                double rideMin = 0.0;
                i++; // consume BOARD edge

                while (i < pathEdges.size() && pathEdges.get(i).kind() == EdgeKind.RIDE) {
                    Edge rideEdge = pathEdges.get(i);
                    rideMin += rideEdge.actualMinutes();
                    geometry.add(graph.pointOf(rideEdge.to()));
                    i++;
                }

                if (geometry.size() < 2) {
                    throw new IllegalStateException(
                            "Ride leg on revision " + meta.revisionId()
                                    + " must traverse at least one RIDE edge");
                }

                GeoPoint alightPoint = geometry.get(geometry.size() - 1);
                if (i < pathEdges.size() && pathEdges.get(i).kind() == EdgeKind.ALIGHT) {
                    i++; // consume zero-cost ALIGHT edge
                }

                legs.add(new Leg.Ride(
                        meta.revisionId(), meta.titleEn(), meta.titleAr(), meta.vehicle(),
                        boardPoint, alightPoint, meta.waitMinutes(), rideMin, meta.fare(),
                        List.copyOf(geometry)));

                totalMinutes += meta.waitMinutes() + rideMin;
                if (meta.fare() == null) {
                    hasUnknownFare = true;
                } else {
                    totalFare = totalFare.add(meta.fare());
                }
            } else {
                throw new IllegalStateException("Unexpected edge kind in path: " + e.kind());
            }
        }

        return new Journey(List.copyOf(legs), totalMinutes, hasUnknownFare ? null : totalFare);
    }
}