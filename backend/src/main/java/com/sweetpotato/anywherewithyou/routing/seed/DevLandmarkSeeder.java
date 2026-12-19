package com.sweetpotato.anywherewithyou.routing.seed;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Seeds a few landmarks in dev, so journeys through the seeded network show "board near X".
 *
 * <p>
 * The places are real ones at the seeded junctions, with the same names and Wikipedia
 * coordinates as {@link SeedRoutes}. Every seeded row has an {@code osm_id} of at least
 * {@link SeedRoutes#SEED_ID_BASE}, so real landmarks are never touched. Each run replaces
 * the seeded rows, so the table always matches this list.
 */
@Component
@Profile("dev")
public class DevLandmarkSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevLandmarkSeeder.class);

    private record SeedLandmark(long osmId, String nameEn, String nameAr, String category, double lat, double lon) {
    }

    static final List<SeedLandmark> LANDMARKS = List.of(
            new SeedLandmark(SeedRoutes.SEED_ID_BASE + 301_001, "Raml Station", "محطة الرمل", "STATION",
                    31.201459, 29.901005),
            new SeedLandmark(SeedRoutes.SEED_ID_BASE + 301_002, "Bibliotheca Alexandrina", "مكتبة الإسكندرية",
                    "MONUMENT", 31.20889, 29.90917));

    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public DevLandmarkSeeder(JdbcTemplate jdbc, TransactionTemplate transaction) {
        this.jdbc = jdbc;
        this.transaction = transaction;
    }

    @Override
    public void run(ApplicationArguments args) {
        transaction.execute(status -> {
            jdbc.update("DELETE FROM landmarks WHERE osm_id >= ?", SeedRoutes.SEED_ID_BASE);
            for (SeedLandmark landmark : LANDMARKS) {
                jdbc.update("INSERT INTO landmarks (osm_id, name_en, name_ar, category, location) "
                        + "VALUES (?, ?, ?, ?, ST_SetSRID(ST_MakePoint(?, ?), 4326))",
                        landmark.osmId(), landmark.nameEn(), landmark.nameAr(), landmark.category(),
                        landmark.lon(), landmark.lat());
            }
            return null;
        });
        log.info("Seeded {} dev landmarks", LANDMARKS.size());
    }
}
