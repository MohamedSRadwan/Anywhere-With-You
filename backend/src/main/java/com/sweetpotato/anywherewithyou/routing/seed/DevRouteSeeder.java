package com.sweetpotato.anywherewithyou.routing.seed;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.Route;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import com.sweetpotato.anywherewithyou.routing.repository.VehicleTypeRepository;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedRoute;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.State;

/**
 * Fills the database with real Alexandria lines and a few synthetic test fixtures, so the journey
 * endpoint can be tried end to end. Runs only with the {@code dev} profile.
 *
 * <p>
 * Safe to run on every start: a route is skipped when a revision with the same English title
 * already exists. To reseed a route, delete it (and its revision) first.
 *
 * <p>
 * It needs an existing user to own the routes (the contributor and the author). Set
 * {@code waslny.seed.author-id} to a user's id. Without it, the first row of {@code users} is used.
 * With no user at all, nothing is seeded and a warning is logged.
 *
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

	private final RouteRepository routeRepository;
	private final RouteRevisionRepository revisionRepository;
	private final VehicleTypeRepository vehicleTypeRepository;
	private final JdbcTemplate jdbc;
	private final TransactionTemplate transaction;
	private final String configuredAuthorId;

	public DevRouteSeeder(RouteRepository routeRepository, RouteRevisionRepository revisionRepository,
			VehicleTypeRepository vehicleTypeRepository, JdbcTemplate jdbc, TransactionTemplate transaction,
			@Value("${waslny.seed.author-id:}") String configuredAuthorId) {
		this.routeRepository = routeRepository;
		this.revisionRepository = revisionRepository;
		this.vehicleTypeRepository = vehicleTypeRepository;
		this.jdbc = jdbc;
		this.transaction = transaction;
		this.configuredAuthorId = configuredAuthorId;
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			transaction.executeWithoutResult(status -> seed());
		} catch (RuntimeException e) {
			// A failed seed must not stop the app from starting in dev.
			log.error("Dev route seeding failed and was rolled back: {}", e.getMessage(), e);
		}
	}

	private void seed() {
		UUID author = resolveAuthor();
		if (author == null) {
			log.warn("Dev route seeding skipped: there is no user to own the routes. "
					+ "Create a user, or set waslny.seed.author-id.");
			return;
		}

		Map<String, VehicleType> vehicleTypes = ensureVehicleTypes();
		Set<String> existingTitles = new HashSet<>(
				jdbc.queryForList("SELECT title_en FROM route_revisions WHERE title_en IS NOT NULL", String.class));

		int created = 0;
		int skipped = 0;

		for (SeedRoute seed : SeedRoutes.all()) {
			if (existingTitles.contains(seed.titleEn())) {
				skipped++;
				continue;
			}

			VehicleType vehicleType = vehicleTypes.get(seed.vehicleCode());
			if (vehicleType == null) {
				throw new IllegalStateException("Unknown vehicle code in seed data: " + seed.vehicleCode());
			}

			insert(seed, author, vehicleType);
			created++;
		}

		log.info("Dev route seeding done: {} created, {} already there.", created, skipped);
		log.info("Try: GET /journeys?originLat=31.201459&originLon=29.901005&destLat=31.248617&destLon=29.969745"
				+ "  (Raml Station to Victoria)");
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

	private void insert(SeedRoute seed, UUID author, VehicleType vehicleType) {
		Instant now = Instant.now();
		boolean underReview = seed.state() == State.UNDER_REVIEW;

		// The route and its revision point at each other, so the route goes in first with no
		// current revision, and gets it afterwards.
		Route route = routeRepository.save(Route.builder().contributorId(author)
				.archivedAt(seed.state() == State.ARCHIVED ? now : null).build());

		RouteRevision revision = revisionRepository.save(RouteRevision.builder().route(route).revision(1)
				.authorId(author).titleEn(seed.titleEn()).titleAr(seed.titleAr()).descriptionEn(seed.descriptionEn())
				.descriptionAr(seed.descriptionAr()).vehicleType(vehicleType).fare(seed.fare())
				.durationMin(seed.durationMin()).path(toLineString(seed.waypoints()))
				.status(underReview ? RevisionStatus.UNDER_REVIEW : RevisionStatus.APPROVED).submittedAt(now)
				.reviewedAt(underReview ? null : now).reviewerId(underReview ? null : author).build());

		if (!underReview) {
			route.setCurrentRevision(revision);
			routeRepository.save(route);
		}
	}

	private static LineString toLineString(double[][] waypoints) {
		Coordinate[] coordinates = new Coordinate[waypoints.length];
		for (int i = 0; i < waypoints.length; i++) {
			coordinates[i] = new Coordinate(waypoints[i][1], waypoints[i][0]);
		}
		return GEOMETRY.createLineString(coordinates);
	}
}
