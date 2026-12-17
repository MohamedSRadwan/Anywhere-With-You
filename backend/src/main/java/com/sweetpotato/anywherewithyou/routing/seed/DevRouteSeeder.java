package com.sweetpotato.anywherewithyou.routing.seed;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import com.sweetpotato.anywherewithyou.route.dto.LatLngDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResult;
import com.sweetpotato.anywherewithyou.route.exception.RoadSnappingUnavailableException;
import com.sweetpotato.anywherewithyou.route.service.RoadSnappingService;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphProvider;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.Route;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import com.sweetpotato.anywherewithyou.routing.repository.VehicleTypeRepository;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.Network;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedNode;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedRoad;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedRoute;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedSegment;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SegmentUse;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.State;

/**
 * Fills the database with a small road network, real Alexandria lines running on it, and
 * synthetic test fixtures, so the graph search (v2) can be tried end to end, transfers included.
 * Runs only with the {@code dev} profile.
 *
 * <h2>What it writes</h2>
 * <ol>
 * <li>{@code road_nodes}, {@code roads}, {@code road_segments}: the network (see
 * {@link SeedRoutes}). Real segments are snapped to roads with OpenRouteService; if it is
 * unavailable they stay straight between the two places.</li>
 * <li>{@code routes} and {@code route_revisions}: each revision's {@code path} is its segments
 * joined end to end.</li>
 * <li>{@code route_revision_segments} and {@code segments_matched_at}: the part the graph reads.
 * Written in the same transaction as the revision, so a matched revision never lacks its
 * segments.</li>
 * </ol>
 * The v2 tables are written with SQL rather than entities: the seed needs {@code ON CONFLICT},
 * {@code RETURNING} and PostGIS constructors, and it keeps the seeder independent of how those
 * entities end up being mapped.
 *
 * <h2>Behavior</h2>
 * <ul>
 * <li>Safe to run on every start. Network rows are found by their synthetic ids (at least
 * {@value SeedRoutes#SEED_ID_BASE}); a route is skipped when a revision with the same English
 * title exists.</li>
 * <li>A database seeded by the v1 seeder (routes with no segments) is upgraded automatically: seed
 * routes that should be matched but are not are deleted and written again.</li>
 * <li>{@code waslny.seed.reset=true} removes every seed row (routes, then network) and seeds from
 * scratch. It fails, and rolls back, if a non-seed route uses a seed segment.</li>
 * <li>It needs a user to own the routes: {@code waslny.seed.author-id}, otherwise the first row of
 * {@code users}. With none, it logs a warning and seeds nothing.</li>
 * <li>After a commit that changed anything it calls {@link RoutingGraphProvider#reload()}, because
 * the graph is otherwise built once at startup, possibly before this runner. A failure is logged and
 * rolled back; it does not stop the app from starting.</li>
 * </ul>
 */
@Component
@Profile("dev")
public class DevRouteSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DevRouteSeeder.class);

	private static final GeometryFactory GEOMETRY = new GeometryFactory(new PrecisionModel(), 4326);

	private record VehicleDefaults(String code, String nameEn, String nameAr, String color) {
	}

	private static final List<VehicleDefaults> VEHICLE_DEFAULTS = List.of(
			new VehicleDefaults("MICROBUS", "Microbus", "مشروع", "#F4B400"),
			new VehicleDefaults("MINIVAN", "Minivan", "تونايه", "#0F9D58"),
			new VehicleDefaults("BUS", "Bus", "أتوبيس", "#4285F4"));

	/** A segment as stored: its database id and geometry as (lat, lon) points in road direction. */
	private record StoredSegment(long id, List<double[]> geometry) {
	}

	private record SegmentRow(long id, long roadOsmId, int seq, String wkt) {
	}

	private record IdRow(long id, long osmId) {
	}

	/** What one run did. {@code changed} decides whether the graph is reloaded. */
	private record Report(int routesCreated, int routesSkipped, int routesRemoved, int networkRowsCreated) {
		boolean changed() {
			return routesCreated > 0 || routesRemoved > 0 || networkRowsCreated > 0;
		}
	}

	private final RouteRepository routeRepository;
	private final RouteRevisionRepository revisionRepository;
	private final VehicleTypeRepository vehicleTypeRepository;
	private final JdbcTemplate jdbc;
	private final TransactionTemplate transaction;
	private final RoadSnappingService roadSnappingService;
	private final RoutingGraphProvider graphProvider;
	private final String configuredAuthorId;
	private final boolean reset;

	public DevRouteSeeder(RouteRepository routeRepository, RouteRevisionRepository revisionRepository,
	                      VehicleTypeRepository vehicleTypeRepository, JdbcTemplate jdbc, TransactionTemplate transaction,
	                      RoadSnappingService roadSnappingService, RoutingGraphProvider graphProvider,
	                      @Value("${waslny.seed.author-id:}") String configuredAuthorId,
	                      @Value("${waslny.seed.reset:false}") boolean reset) {
		this.routeRepository = routeRepository;
		this.revisionRepository = revisionRepository;
		this.vehicleTypeRepository = vehicleTypeRepository;
		this.jdbc = jdbc;
		this.transaction = transaction;
		this.roadSnappingService = roadSnappingService;
		this.graphProvider = graphProvider;
		this.configuredAuthorId = configuredAuthorId;
		this.reset = reset;
	}

	@Override
	public void run(ApplicationArguments args) {
		Report report;
		try {
			report = transaction.execute(status -> seed());
		} catch (RuntimeException e) {
			// A failed seed must not stop the app from starting in dev.
			log.error("Dev route seeding failed and was rolled back: {}", e.getMessage(), e);
			return;
		}

		if (report != null && report.changed()) {
			// After the commit: the reload reads the database in its own transaction.
			try {
				graphProvider.reload();
			} catch (RuntimeException e) {
				log.error("Dev routes were seeded, but reloading the routing graph failed: {}", e.getMessage(), e);
			}
		}
	}

	private Report seed() {
		UUID author = resolveAuthor();
		if (author == null) {
			log.warn("Dev route seeding skipped: there is no user to own the routes. "
					+ "Create a user, or set waslny.seed.author-id.");
			return new Report(0, 0, 0, 0);
		}

		Network network = SeedRoutes.network();
		List<SeedRoute> routes = SeedRoutes.all(); // validates the seed: continuity, ids, titles

		// Deletes go first and use SQL only, so nothing stale sits in the persistence context.
		int removed = reset ? removeAllSeedData(routes) : removeStaleV1Routes(routes);

		Map<String, VehicleType> vehicleTypes = ensureVehicleTypes();
		NetworkResult stored = ensureRoadNetwork(network);

		Set<String> existingTitles = new HashSet<>(
				jdbc.queryForList("SELECT title_en FROM route_revisions WHERE title_en IS NOT NULL", String.class));

		int created = 0;
		int skipped = 0;
		for (SeedRoute seed : routes) {
			if (existingTitles.contains(seed.titleEn())) {
				skipped++;
				continue;
			}

			VehicleType vehicleType = vehicleTypes.get(seed.vehicleCode());
			if (vehicleType == null) {
				throw new IllegalStateException("Unknown vehicle code in seed data: " + seed.vehicleCode());
			}

			insert(seed, author, vehicleType, stored.segments());
			created++;
		}

		log.info("Dev route seeding done: {} routes created, {} already there, {} removed; {} network rows created.",
				created, skipped, removed, stored.rowsCreated());
		logSampleQueries(network);
		return new Report(created, skipped, removed, stored.rowsCreated());
	}

	private UUID resolveAuthor() {
		if (configuredAuthorId != null && !configuredAuthorId.isBlank()) {
			return UUID.fromString(configuredAuthorId.trim());
		}

		List<UUID> ids = jdbc.queryForList("SELECT id FROM users LIMIT 1", UUID.class);
		return ids.isEmpty() ? null : ids.get(0);
	}

	private Map<String, VehicleType> ensureVehicleTypes() {
		Map<String, VehicleType> byCode = new HashMap<>();
		for (VehicleType type : vehicleTypeRepository.findAll()) {
			byCode.put(type.getCode(), type);
		}

		for (VehicleDefaults defaults : VEHICLE_DEFAULTS) {
			byCode.computeIfAbsent(defaults.code(),
					code -> vehicleTypeRepository.save(VehicleType.builder().code(code).nameEn(defaults.nameEn())
							.nameAr(defaults.nameAr()).color(defaults.color()).build()));
		}

		return byCode;
	}

	// ------------------------------------------------------------- road network

	private record NetworkResult(Map<String, StoredSegment> segments, int rowsCreated) {
	}

	/**
	 * Makes sure every seed junction, road and segment exists, and returns every segment by key.
	 * Rows already there are left alone (and OpenRouteService is not asked again for them).
	 */
	private NetworkResult ensureRoadNetwork(Network network) {
		int created = 0;

		// Junctions.
		for (SeedNode node : network.nodes()) {
			created += jdbc.update(
					"INSERT INTO road_nodes (osm_node_id, geom) VALUES (?, ST_SetSRID(ST_MakePoint(?, ?), 4326)) "
							+ "ON CONFLICT (osm_node_id) DO NOTHING",
					node.osmNodeId(), node.lon(), node.lat());
		}
		Map<Long, Long> nodeIdByOsm = new HashMap<>();
		for (IdRow row : jdbc.query("SELECT id, osm_node_id AS osm FROM road_nodes WHERE osm_node_id >= ?",
				(rs, i) -> new IdRow(rs.getLong("id"), rs.getLong("osm")), SeedRoutes.SEED_ID_BASE)) {
			nodeIdByOsm.put(row.osmId(), row.id());
		}

		// Segments and roads already in the database.
		Map<String, StoredSegment> storedByKey = new HashMap<>();
		Map<String, Map<Integer, StoredSegment>> storedByRoadSeq = new HashMap<>();
		Map<Long, SeedRoad> roadByOsm = new HashMap<>();
		for (SeedRoad road : network.roads()) {
			roadByOsm.put(road.osmId(), road);
		}
		for (SegmentRow row : jdbc.query("""
				SELECT s.id, r.osm_id AS road_osm, s.seq, ST_AsText(s.geom) AS wkt
				FROM road_segments s
				JOIN roads r ON r.id = s.road_id
				WHERE r.osm_id >= ?
				""", (rs, i) -> new SegmentRow(rs.getLong("id"), rs.getLong("road_osm"), rs.getInt("seq"),
				rs.getString("wkt")), SeedRoutes.SEED_ID_BASE)) {
			SeedRoad road = roadByOsm.get(row.roadOsmId());
			if (road != null) {
				storedByRoadSeq.computeIfAbsent(road.key(), k -> new HashMap<>())
						.put(row.seq(), new StoredSegment(row.id(), parseLatLon(row.wkt())));
			}
		}
		Map<Long, Long> roadIdByOsm = new HashMap<>();
		for (IdRow row : jdbc.query("SELECT id, osm_id AS osm FROM roads WHERE osm_id >= ?",
				(rs, i) -> new IdRow(rs.getLong("id"), rs.getLong("osm")), SeedRoutes.SEED_ID_BASE)) {
			roadIdByOsm.put(row.osmId(), row.id());
		}

		// Geometry of every segment: from the database where it exists, otherwise computed now.
		Map<String, List<double[]>> geometry = new HashMap<>();
		for (SeedSegment segment : network.segments()) {
			StoredSegment existing = storedByRoadSeq.getOrDefault(segment.roadKey(), Map.of()).get(segment.seq());
			geometry.put(segment.key(), existing != null ? existing.geometry() : computeGeometry(network, segment));
		}

		// Roads, then their segments.
		for (SeedRoad road : network.roads()) {
			Long roadId = roadIdByOsm.get(road.osmId());
			List<SeedSegment> ofRoad = network.segments().stream().filter(s -> s.roadKey().equals(road.key()))
					.sorted((a, b) -> Integer.compare(a.seq(), b.seq())).toList();

			if (roadId == null) {
				List<double[]> roadGeometry = joinPoints(ofRoad.stream().map(s -> geometry.get(s.key())).toList());
				roadId = jdbc.queryForObject(
						"INSERT INTO roads (osm_id, name_en, name_ar, type, geom) "
								+ "VALUES (?, ?, ?, ?, ST_GeomFromText(?, 4326)) RETURNING id",
						Long.class, road.osmId(), road.nameEn(), road.nameAr(), road.type(),
						toLineString(roadGeometry).toText());
				created++;
			}

			for (SeedSegment segment : ofRoad) {
				StoredSegment existing = storedByRoadSeq.getOrDefault(road.key(), Map.of()).get(segment.seq());
				if (existing != null) {
					storedByKey.put(segment.key(), existing);
					continue;
				}

				List<double[]> points = geometry.get(segment.key());
				Long fromId = nodeIdByOsm.get(network.node(segment.fromNode()).osmNodeId());
				Long toId = nodeIdByOsm.get(network.node(segment.toNode()).osmNodeId());
				Long segmentId = jdbc.queryForObject(
						"INSERT INTO road_segments (road_id, seq, from_node_id, to_node_id, geom) "
								+ "VALUES (?, ?, ?, ?, ST_GeomFromText(?, 4326)) RETURNING id",
						Long.class, roadId, segment.seq(), fromId, toId, toLineString(points).toText());
				storedByKey.put(segment.key(), new StoredSegment(segmentId, points));
				created++;
			}
		}

		return new NetworkResult(storedByKey, created);
	}

	/**
	 * Geometry for a new segment, (lat, lon) points from its from-junction to its to-junction. A
	 * snapped segment follows real roads, with both ends pinned to the junction coordinates so the
	 * segment, the junction and the routes joined to it all agree. Falls back to the straight
	 * version when snapping is off or fails.
	 */
	private List<double[]> computeGeometry(Network network, SeedSegment segment) {
		List<double[]> straight = network.straightGeometry(segment);
		if (!segment.snap()) {
			return straight;
		}

		try {
			SnapResult result = roadSnappingService
					.snapToRoads(straight.stream().map(p -> new LatLngDto(p[0], p[1])).toList());
			if (result.isFallback() || result.path() == null || result.path().getNumPoints() < 2) {
				log.warn("Segment '{}' stays straight: ORS road snapping returned a fallback", segment.key());
				return straight;
			}

			List<double[]> snapped = new ArrayList<>();
			for (Coordinate c : result.path().getCoordinates()) {
				snapped.add(new double[] {c.y, c.x});
			}
			snapped.set(0, straight.getFirst());
			snapped.set(snapped.size() - 1, straight.getLast());
			return snapped;
		} catch (RoadSnappingUnavailableException e) {
			log.warn("Segment '{}' stays straight: ORS road snapping unavailable ({})", segment.key(), e.getMessage());
			return straight;
		}
	}

	// ------------------------------------------------------------------- routes

	private void insert(SeedRoute seed, UUID author, VehicleType vehicleType, Map<String, StoredSegment> segments) {
		Instant now = Instant.now();
		boolean underReview = seed.state() == State.UNDER_REVIEW;
		LineString path = toLineString(SeedRoutes.routePath(seed, key -> segments.get(key).geometry()));

		// The route and its revision point at each other, so the route goes in first with no
		// current revision, and gets it afterwards.
		Route route = routeRepository.save(Route.builder().contributorId(author)
				.archivedAt(seed.state() == State.ARCHIVED ? now : null).build());

		RouteRevision revision = revisionRepository.save(RouteRevision.builder().route(route).revision(1)
				.authorId(author).titleEn(seed.titleEn()).titleAr(seed.titleAr()).descriptionEn(seed.descriptionEn())
				.descriptionAr(seed.descriptionAr()).vehicleType(vehicleType).fare(seed.fare())
				.durationMin(seed.durationMin()).path(path)
				.status(underReview ? RevisionStatus.UNDER_REVIEW : RevisionStatus.APPROVED).submittedAt(now)
				.reviewedAt(underReview ? null : now).reviewerId(underReview ? null : author)
				.segmentsMatchedAt(seed.matched() ? now : null).build());

		if (seed.matched()) {
			insertRevisionSegments(revision.getId(), seed.segments(), segments);
		}

		if (!underReview) {
			route.setCurrentRevision(revision);
			routeRepository.save(route);
		}
	}

	/** Whole segments only: fractions 0 to 1 in travel direction, the default. */
	private void insertRevisionSegments(Long revisionId, List<SegmentUse> uses, Map<String, StoredSegment> segments) {
		int seq = 1;
		for (SegmentUse use : uses) {
			jdbc.update("INSERT INTO route_revision_segments (revision_id, seq, segment_id, reversed, from_fraction, "
							+ "to_fraction) VALUES (?, ?, ?, ?, 0, 1)", revisionId, seq, segments.get(use.segmentKey()).id(),
					use.reversed());
			seq++;
		}
	}

	// ---------------------------------------------------------------- clean-up

	/**
	 * Routes the v1 seeder wrote: same title and seed marker, but they should be matched now and
	 * are not. Deleting them lets this run write them again with segments. Routes that are
	 * deliberately unmatched (T7, T12) are not touched.
	 */
	private int removeStaleV1Routes(List<SeedRoute> routes) {
		Set<Long> routeIds = new LinkedHashSet<>();
		for (SeedRoute seed : routes) {
			if (seed.matched()) {
				routeIds.addAll(jdbc.queryForList("""
						SELECT route_id FROM route_revisions
						WHERE title_en = ?
						  AND segments_matched_at IS NULL
						  AND (description_en LIKE ? OR description_en LIKE ?)
						""", Long.class, seed.titleEn(), "%" + SeedRoutes.SEED_MARKER + "%",
						"%" + SeedRoutes.LEGACY_STRAIGHT_PATH_MARKER + "%"));
			}
		}

		if (!routeIds.isEmpty()) {
			log.info("Upgrading {} routes from the v1 seed (no road segments): removing them to seed again.",
					routeIds.size());
		}
		deleteRoutes(routeIds);
		return routeIds.size();
	}

	/** Every seed route, then the seed network. */
	private int removeAllSeedData(List<SeedRoute> routes) {
		Set<Long> routeIds = new LinkedHashSet<>();
		for (SeedRoute seed : routes) {
			routeIds.addAll(jdbc.queryForList("""
					SELECT route_id FROM route_revisions
					WHERE title_en = ?
					  AND (description_en LIKE ? OR description_en LIKE ?)
					""", Long.class, seed.titleEn(), "%" + SeedRoutes.SEED_MARKER + "%",
					"%" + SeedRoutes.LEGACY_STRAIGHT_PATH_MARKER + "%"));
		}
		deleteRoutes(routeIds);

		jdbc.update("DELETE FROM road_segments WHERE road_id IN (SELECT id FROM roads WHERE osm_id >= ?)",
				SeedRoutes.SEED_ID_BASE);
		jdbc.update("DELETE FROM roads WHERE osm_id >= ?", SeedRoutes.SEED_ID_BASE);
		jdbc.update("DELETE FROM road_nodes WHERE osm_node_id >= ?", SeedRoutes.SEED_ID_BASE);
		log.info("Dev seed reset: removed {} routes and the seed road network.", routeIds.size());
		return routeIds.size();
	}

	/** Route and revision point at each other, so the pointer is cleared before the deletes. */
	private void deleteRoutes(Set<Long> routeIds) {
		for (Long routeId : routeIds) {
			jdbc.update("UPDATE routes SET current_revision_id = NULL WHERE id = ?", routeId);
			jdbc.update("DELETE FROM route_revision_segments WHERE revision_id IN "
					+ "(SELECT id FROM route_revisions WHERE route_id = ?)", routeId);
			jdbc.update("DELETE FROM route_revisions WHERE route_id = ?", routeId);
			jdbc.update("DELETE FROM routes WHERE id = ?", routeId);
		}
	}

	// ------------------------------------------------------------------ helpers

	private void logSampleQueries(Network network) {
		log.info("Try, direct:           {}", sampleUrl(network, "raml", "victoria"));
		log.info("Try, one transfer:     {}  (Raml to Abu Qir)", sampleUrl(network, "raml", "abu_qir"));
		log.info("Try, one transfer:     {}  (Sidi Bishr to Victoria, change at Bakos)", sampleUrl(network, "sidi_bishr", "victoria"));
		log.info("Try, two transfers:    {}  (test grid, A0 to SE)", sampleUrl(network, "t_a0", "t_se"));
		log.info("Try, no journey:       {}  (test grid, E to A0)", sampleUrl(network, "t_e", "t_a0"));
	}

	private static String sampleUrl(Network network, String fromKey, String toKey) {
		SeedNode from = network.node(fromKey);
		SeedNode to = network.node(toKey);
		return "GET /journeys?originLat=" + from.lat() + "&originLon=" + from.lon() + "&destLat=" + to.lat()
				+ "&destLon=" + to.lon();
	}

	/** Parts joined end to end; a point equal to the previous one is not repeated. */
	private static List<double[]> joinPoints(List<List<double[]>> parts) {
		List<double[]> joined = new ArrayList<>();
		for (List<double[]> part : parts) {
			for (double[] point : part) {
				if (!joined.isEmpty() && Math.abs(joined.getLast()[0] - point[0]) < 1e-9
						&& Math.abs(joined.getLast()[1] - point[1]) < 1e-9) {
					continue;
				}
				joined.add(point);
			}
		}
		return joined;
	}

	/** (lat, lon) points to a 4326 line (x is longitude). */
	private static LineString toLineString(List<double[]> latLonPoints) {
		Coordinate[] coordinates = new Coordinate[latLonPoints.size()];
		for (int i = 0; i < coordinates.length; i++) {
			coordinates[i] = new Coordinate(latLonPoints.get(i)[1], latLonPoints.get(i)[0]);
		}
		return GEOMETRY.createLineString(coordinates);
	}

	private static List<double[]> parseLatLon(String wkt) {
		try {
			LineString line = (LineString) new WKTReader(GEOMETRY).read(wkt);
			List<double[]> points = new ArrayList<>();
			for (Coordinate c : line.getCoordinates()) {
				points.add(new double[] {c.y, c.x});
			}
			return points;
		} catch (ParseException e) {
			throw new IllegalStateException("Cannot read stored segment geometry: " + wkt, e);
		}
	}
}