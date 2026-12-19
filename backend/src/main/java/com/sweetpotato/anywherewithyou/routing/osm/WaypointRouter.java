package com.sweetpotato.anywherewithyou.routing.osm;

import static com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SEED_ID_BASE;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Matches a line, given as ordered waypoints, to the real road network: each waypoint snaps to the
 * nearest junction, and consecutive junctions are joined by the cheapest path over
 * {@code road_segments}. Build one per run with {@link #load}; it holds the graph in memory.
 *
 * <p>Cost is length times a road-class factor, so a microbus prefers main roads over side streets.
 * One-way roads can only be driven in their stored direction. A line is a fixed list of
 * waypoints, so to force a corridor (Corniche vs Abu Qir Road) add via waypoints on it.
 */
public final class WaypointRouter {

	public record Waypoint(String label, double lat, double lon) {
	}

	/** One segment driven by a route; {@code reversed} when against the stored direction. */
	public record MatchedSegment(long segmentId, boolean reversed) {
	}

	public record Match(List<MatchedSegment> segments, double lengthM) {
	}

	private record Edge(long segmentId, long from, long to, boolean reversed, double cost, double lengthM) {
	}

	private record Item(long node, double dist) {
	}

	private final JdbcTemplate jdbc;
	private final Map<Long, List<Edge>> out = new HashMap<>();

	private WaypointRouter(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public static WaypointRouter load(JdbcTemplate jdbc) {
		WaypointRouter router = new WaypointRouter(jdbc);
		jdbc.query("""
				SELECT s.id, s.from_node_id, s.to_node_id, s.length_m, r.type, r.oneway
				FROM road_segments s JOIN roads r ON r.id = s.road_id
				WHERE r.osm_id < ?
				""", rs -> {
			long id = rs.getLong(1);
			long from = rs.getLong(2);
			long to = rs.getLong(3);
			double length = Math.max(rs.getDouble(4), 1);
			double cost = length * factor(rs.getString(5));
			boolean oneway = rs.getBoolean(6);
			router.add(new Edge(id, from, to, false, cost, length));
			if (!oneway) {
				router.add(new Edge(id, to, from, true, cost, length));
			}
		}, SEED_ID_BASE);
		return router;
	}

	private void add(Edge e) {
		out.computeIfAbsent(e.from(), k -> new ArrayList<>()).add(e);
	}

	private static double factor(String type) {
		return switch (type) {
			case "MOTORWAY", "TRUNK", "PRIMARY" -> 1.0;
			case "SECONDARY" -> 1.1;
			case "TERTIARY" -> 1.25;
			case "UNCLASSIFIED" -> 1.5;
			default -> 1.8; // RESIDENTIAL, SERVICE, OTHER
		};
	}

	public Match route(List<Waypoint> waypoints) {
		if (waypoints.size() < 2) {
			throw new IllegalArgumentException("A line needs at least two waypoints");
		}
		List<MatchedSegment> all = new ArrayList<>();
		double total = 0;
		long previous = snap(waypoints.getFirst());
		for (int i = 1; i < waypoints.size(); i++) {
			long next = snap(waypoints.get(i));
			List<Edge> leg = shortest(previous, next, waypoints.get(i - 1), waypoints.get(i));
			for (Edge e : leg) {
				all.add(new MatchedSegment(e.segmentId(), e.reversed()));
				total += e.lengthM();
			}
			previous = next;
		}
		if (all.isEmpty()) {
			throw new IllegalStateException("All waypoints snapped to the same junction");
		}
		return new Match(List.copyOf(all), total);
	}

	/** Nearest real junction. Uses the geography GIST index from V7. */
	private long snap(Waypoint w) {
		List<Long> ids = jdbc.queryForList("""
				SELECT id FROM road_nodes
				WHERE osm_node_id < ?
				ORDER BY geom::geography <-> ST_SetSRID(ST_MakePoint(?, ?), 4326)::geography
				LIMIT 1
				""", Long.class, SEED_ID_BASE, w.lon(), w.lat());
		if (ids.isEmpty()) {
			throw new IllegalStateException("No road junctions in the database; import the network first");
		}
		return ids.getFirst();
	}

	private List<Edge> shortest(long src, long dst, Waypoint a, Waypoint b) {
		if (src == dst) {
			return List.of();
		}
		Map<Long, Double> dist = new HashMap<>();
		Map<Long, Edge> via = new HashMap<>();
		PriorityQueue<Item> queue = new PriorityQueue<>((x, y) -> Double.compare(x.dist(), y.dist()));
		dist.put(src, 0.0);
		queue.add(new Item(src, 0.0));
		while (!queue.isEmpty()) {
			Item cur = queue.poll();
			if (cur.dist() > dist.getOrDefault(cur.node(), Double.MAX_VALUE)) {
				continue;
			}
			if (cur.node() == dst) {
				break;
			}
			for (Edge e : out.getOrDefault(cur.node(), List.of())) {
				double nd = cur.dist() + e.cost();
				if (nd < dist.getOrDefault(e.to(), Double.MAX_VALUE)) {
					dist.put(e.to(), nd);
					via.put(e.to(), e);
					queue.add(new Item(e.to(), nd));
				}
			}
		}
		if (!via.containsKey(dst)) {
			throw new IllegalStateException("No path from '" + a.label() + "' to '" + b.label()
					+ "'. The waypoint may have snapped to a disconnected piece of the network; move it onto a main road.");
		}
		List<Edge> path = new ArrayList<>();
		for (long n = dst; n != src; n = via.get(n).from()) {
			path.add(via.get(n));
		}
		Collections.reverse(path);
		return path;
	}
}
