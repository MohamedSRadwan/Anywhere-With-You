package com.sweetpotato.anywherewithyou.routing.osm;

import com.sweetpotato.anywherewithyou.routing.osm.RealLines.Line;
import com.sweetpotato.anywherewithyou.routing.osm.WaypointRouter.Match;
import java.nio.file.Path;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Dev-only. Enable with {@code osm.import.enabled=true}. Steps: (1) import the road network if the
 * database has none (or {@code osm.import.force=true}), (2) match each real line, in both
 * directions, to that network and store it as an approved route.
 *
 * <p>Needs an existing user ({@code osm.import.contributor-email}) and the vehicle types.
 * The synthetic {@code [TEST]} grid is untouched: the router ignores everything at or above
 * {@code SeedRoutes.SEED_ID_BASE}.
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "osm.import.enabled", havingValue = "true")
public class OsmImportRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(OsmImportRunner.class);

	private final OverpassClient overpass;
	private final OsmNetworkImporter importer;
	private final RealRouteWriter writer;
	private final JdbcTemplate jdbc;
	private final String bbox;
	private final Path cache;
	private final boolean force;
	private final String contributorEmail;

	public OsmImportRunner(OverpassClient overpass, OsmNetworkImporter importer, RealRouteWriter writer,
	                       JdbcTemplate jdbc,
	                       @Value("${osm.import.bbox:31.10,29.80,31.35,30.10}") String bbox,
	                       @Value("${osm.import.cache-file:build/osm/alexandria-roads.json}") String cache,
	                       @Value("${osm.import.force:false}") boolean force,
	                       @Value("${osm.import.contributor-email}") String contributorEmail) {
		this.overpass = overpass;
		this.importer = importer;
		this.writer = writer;
		this.jdbc = jdbc;
		this.bbox = bbox;
		this.cache = Path.of(cache);
		this.force = force;
		this.contributorEmail = contributorEmail;
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		if (force || !importer.hasRealNetwork()) {
			importer.importNetwork(overpass.fetch(bbox, cache));
		} else {
			log.info("Real road network already present, skipping the import");
		}

		WaypointRouter router = WaypointRouter.load(jdbc);
		UUID contributor = writer.contributorId(contributorEmail);
		int written = 0;
		int failed = 0;
		for (Line oneWay : RealLines.oneWay()) {
			for (Line line : new Line[] {oneWay, oneWay.reversed()}) {
				if (writer.exists(line.titleEn())) {
					continue;
				}
				try {
					Match match = router.route(line.waypoints());
					writer.write(contributor, line, match);
					written++;
					log.info("{}: {} segments, {} m", line.titleEn(), match.segments().size(),
							Math.round(match.lengthM()));
				} catch (RuntimeException e) {
					failed++;
					log.warn("Skipped {}: {}", line.titleEn(), e.getMessage());
				}
			}
		}
		log.info("OSM import done: {} routes written, {} skipped with errors", written, failed);
	}
}
