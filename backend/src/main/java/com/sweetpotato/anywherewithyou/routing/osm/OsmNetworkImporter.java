package com.sweetpotato.anywherewithyou.routing.osm;

import static com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SEED_ID_BASE;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Turns an Overpass response into rows of {@code roads}, {@code road_nodes} and
 * {@code road_segments}.
 *
 * <p>A junction is any node used by two or more ways, a node a way visits twice, or the first or
 * last node of a way. Each way is cut at its junctions; each piece is one segment, numbered from 0
 * along the way. Safe to run again: existing rows are left alone.
 */
@Component
public class OsmNetworkImporter {

	private static final Logger log = LoggerFactory.getLogger(OsmNetworkImporter.class);
	private static final Pattern ARABIC = Pattern.compile("\\p{InArabic}");
	private static final int BATCH = 2000;

	private final JdbcTemplate jdbc;

	public OsmNetworkImporter(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	record Way(long id, String nameEn, String nameAr, String type, boolean oneway, List<Long> nodes) {
	}

	record Seg(long wayId, int seq, long from, long to, List<Long> nodes) {
	}

	public boolean hasRealNetwork() {
		Integer n = jdbc.queryForObject("SELECT count(*) FROM roads WHERE osm_id < ?", Integer.class, SEED_ID_BASE);
		return n != null && n > 0;
	}

	@Transactional
	public void importNetwork(JsonNode root) {
		Map<Long, double[]> coords = new HashMap<>();
		List<Way> ways = new ArrayList<>();
		for (JsonNode e : root.path("elements")) {
			String kind = e.path("type").asText();
			if (kind.equals("node")) {
				coords.put(e.get("id").asLong(), new double[] {e.get("lon").asDouble(), e.get("lat").asDouble()});
			} else if (kind.equals("way")) {
				parseWay(e).ifPresent(ways::add);
			}
		}
		ways.removeIf(w -> !coords.keySet().containsAll(w.nodes()));
		log.info("Parsed {} ways and {} nodes", ways.size(), coords.size());

		Map<Long, Integer> uses = new HashMap<>();
		for (Way w : ways) {
			for (long n : w.nodes()) {
				uses.merge(n, 1, Integer::sum);
			}
		}

		List<Seg> segments = new ArrayList<>();
		Set<Long> junctions = new LinkedHashSet<>();
		for (Way w : ways) {
			List<Long> ns = w.nodes();
			int start = 0;
			int seq = 0;
			for (int i = 1; i < ns.size(); i++) {
				boolean cut = i == ns.size() - 1 || uses.get(ns.get(i)) > 1;
				if (cut) {
					List<Long> piece = ns.subList(start, i + 1);
					segments.add(new Seg(w.id(), seq++, piece.getFirst(), piece.getLast(), List.copyOf(piece)));
					junctions.add(piece.getFirst());
					junctions.add(piece.getLast());
					start = i;
				}
			}
		}

		insertRoads(ways, coords);
		insertNodes(junctions, coords);

		Map<Long, Long> roadIds = idMap("SELECT osm_id, id FROM roads WHERE osm_id < ?");
		Map<Long, Long> nodeIds = idMap("SELECT osm_node_id, id FROM road_nodes WHERE osm_node_id < ?");
		insertSegments(segments, roadIds, nodeIds, coords);
		log.info("Imported {} roads, {} junctions, {} segments", ways.size(), junctions.size(), segments.size());
	}

	private Optional<Way> parseWay(JsonNode e) {
		JsonNode tags = e.path("tags");
		String highway = tags.path("highway").asText("");
		if (highway.isEmpty()) {
			return Optional.empty();
		}
		List<Long> nodes = new ArrayList<>();
		e.path("nodes").forEach(n -> nodes.add(n.asLong()));
		if (nodes.size() < 2) {
			return Optional.empty();
		}
		String oneway = tags.path("oneway").asText("");
		boolean isOneway = List.of("yes", "true", "1", "-1").contains(oneway)
				|| tags.path("junction").asText("").equals("roundabout")
				|| (highway.startsWith("motorway") && !oneway.equals("no"));
		if (oneway.equals("-1")) {
			Collections.reverse(nodes); // store the allowed travel direction
		}
		String name = tags.path("name").asText(null);
		String nameAr = tags.path("name:ar").asText(null);
		String nameEn = tags.path("name:en").asText(null);
		if (name != null) {
			if (ARABIC.matcher(name).find()) {
				nameAr = nameAr != null ? nameAr : name;
			} else {
				nameEn = nameEn != null ? nameEn : name;
			}
		}
		return Optional.of(new Way(e.get("id").asLong(), cut(nameEn, 200), cut(nameAr, 200), roadType(highway),
				isOneway, nodes));
	}

	private static String cut(String s, int max) {
		return s == null || s.length() <= max ? s : s.substring(0, max);
	}

	static String roadType(String highway) {
		String base = highway.endsWith("_link") ? highway.substring(0, highway.length() - 5) : highway;
		return switch (base) {
			case "motorway", "trunk", "primary", "secondary", "tertiary", "unclassified", "residential" ->
					base.toUpperCase();
			default -> "OTHER";
		};
	}

	private void insertRoads(List<Way> ways, Map<Long, double[]> coords) {
		jdbc.batchUpdate("""
				INSERT INTO roads (osm_id, name_en, name_ar, type, oneway, geom)
				VALUES (?, ?, ?, ?, ?, ST_GeomFromText(?, 4326))
				ON CONFLICT (osm_id) DO NOTHING
				""", ways, BATCH, (ps, w) -> {
			ps.setLong(1, w.id());
			ps.setString(2, w.nameEn());
			ps.setString(3, w.nameAr());
			ps.setString(4, w.type());
			ps.setBoolean(5, w.oneway());
			ps.setString(6, wkt(w.nodes(), coords));
		});
	}

	private void insertNodes(Set<Long> junctions, Map<Long, double[]> coords) {
		jdbc.batchUpdate("""
				INSERT INTO road_nodes (osm_node_id, geom)
				VALUES (?, ST_SetSRID(ST_MakePoint(?, ?), 4326))
				ON CONFLICT (osm_node_id) DO NOTHING
				""", List.copyOf(junctions), BATCH, (ps, id) -> {
			double[] c = coords.get(id);
			ps.setLong(1, id);
			ps.setDouble(2, c[0]);
			ps.setDouble(3, c[1]);
		});
	}

	private void insertSegments(List<Seg> segments, Map<Long, Long> roadIds, Map<Long, Long> nodeIds,
	                            Map<Long, double[]> coords) {
		jdbc.batchUpdate("""
				INSERT INTO road_segments (road_id, seq, from_node_id, to_node_id, geom)
				VALUES (?, ?, ?, ?, ST_GeomFromText(?, 4326))
				ON CONFLICT (road_id, seq) DO NOTHING
				""", segments, BATCH, (ps, s) -> {
			ps.setLong(1, roadIds.get(s.wayId()));
			ps.setInt(2, s.seq());
			ps.setLong(3, nodeIds.get(s.from()));
			ps.setLong(4, nodeIds.get(s.to()));
			ps.setString(5, wkt(s.nodes(), coords));
		});
	}

	private Map<Long, Long> idMap(String sql) {
		Map<Long, Long> map = new HashMap<>();
		jdbc.query(sql, rs -> {
			map.put(rs.getLong(1), rs.getLong(2));
		}, SEED_ID_BASE);
		return map;
	}

	private static String wkt(List<Long> nodeIds, Map<Long, double[]> coords) {
		StringJoiner j = new StringJoiner(", ", "LINESTRING(", ")");
		for (long id : nodeIds) {
			double[] c = coords.get(id);
			j.add(c[0] + " " + c[1]);
		}
		return j.toString();
	}
}
