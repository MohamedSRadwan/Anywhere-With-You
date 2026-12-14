package com.sweetpotato.anywherewithyou.routing.graph;

import java.math.BigDecimal;
import java.util.List;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.index.strtree.STRtree;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;

public final class RoutingGraph {

    public sealed interface Node {
        int id();
        GeoPoint point();
    }

    public record StreetNode(int id, long roadNodeId, GeoPoint point) implements Node {}

    public record RideNode(int id, int routeIndex, int streetNodeId, GeoPoint point) implements Node {}

    public enum EdgeKind { WALK, BOARD, RIDE, ALIGHT }

    /**
     * scoreMinutes: used by Dijkstra (includes fare, wait, and transfer penalties).
     * actualMinutes: pure travel/wait time shown to the user.
     */
    public record Edge(int to, EdgeKind kind, double scoreMinutes, double actualMinutes) {}

    public record RouteMeta(
            long revisionId,
            String titleEn,
            String titleAr,
            VehicleInfo vehicle,
            BigDecimal fare,
            double waitMinutes) {}

    private final List<Node> nodes;
    private final List<List<Edge>> adjacency;
    private final List<RouteMeta> routes;
    private final STRtree streetIndex;

    public RoutingGraph(List<Node> nodes, List<List<Edge>> adjacency, List<RouteMeta> routes) {
        this.nodes = List.copyOf(nodes);
        this.adjacency = adjacency.stream().map(List::copyOf).toList();
        this.routes = List.copyOf(routes);

        // Build spatial R-tree over StreetNodes only (s and t never connect directly to RideNodes)
        STRtree tree = new STRtree();
        for (Node node : this.nodes) {
            if (node instanceof StreetNode sn) {
                Envelope env = new Envelope(sn.point().lon(), sn.point().lon(),
                        sn.point().lat(), sn.point().lat());
                tree.insert(env, sn);
            }
        }
        tree.build();
        this.streetIndex = tree;
    }

    public int nodeCount() { return nodes.size(); }
    public Node node(int id) { return nodes.get(id); }
    public List<Edge> edgesFrom(int id) { return adjacency.get(id); }
    public RouteMeta route(int routeIndex) { return routes.get(routeIndex); }

    @SuppressWarnings("unchecked")
    public List<StreetNode> findStreetNodesWithin(GeoPoint center, double radiusMeters) {
        // Approximate degree bounding box around center for fast R-tree pre-filter
        double latDelta = radiusMeters / 111_320.0;
        double lonDelta = radiusMeters / (111_320.0 * Math.cos(Math.toRadians(center.lat())));

        Envelope searchBox = new Envelope(
                center.lon() - lonDelta, center.lon() + lonDelta,
                center.lat() - latDelta, center.lat() + latDelta);

        List<StreetNode> candidates = streetIndex.query(searchBox);
        return candidates.stream()
                .filter(sn -> GeoMath.haversineMeters(center, sn.point()) <= radiusMeters)
                .toList();
    }
}