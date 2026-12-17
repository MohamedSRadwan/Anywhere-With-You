package com.sweetpotato.anywherewithyou.routing.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/** Runs on the schema the migrations create, with real users, assets and revisions. */
@Testcontainers
class RouteGestureRepositoryTest {

    @Container
    static final PostgreSQLContainer<?> DB = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    private static RouteGestureRepository repository;
    private static long withGesture;
    private static long withoutGesture;
    private static long anotherWithGesture;
    private static long gestureAsset;
    private static long anotherGestureAsset;

    @BeforeAll
    static void migrateAndAddRevisions() {
        DataSource dataSource = new DriverManagerDataSource(DB.getJdbcUrl(), DB.getUsername(), DB.getPassword());
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration").load().migrate();
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);

        jdbc.update("INSERT INTO users (id, email, name, password_hash, status) "
                + "VALUES ('00000000-0000-0000-0000-000000000001', 'a@example.com', 'A', 'x', 'ACTIVATED')");
        gestureAsset = asset(jdbc, "gestures/one.png");
        anotherGestureAsset = asset(jdbc, "gestures/two.png");
        jdbc.update("INSERT INTO vehicle_types (code, name_en, name_ar) VALUES ('MICROBUS', 'Microbus', 'ميكروباص')");
        long routeId = jdbc.queryForObject("INSERT INTO routes (contributor_id) "
                + "VALUES ('00000000-0000-0000-0000-000000000001') RETURNING id", Long.class);

        withGesture = revision(jdbc, routeId, 1, gestureAsset);
        withoutGesture = revision(jdbc, routeId, 2, null);
        anotherWithGesture = revision(jdbc, routeId, 3, anotherGestureAsset);
        repository = new RouteGestureRepository(jdbc);
    }

    private static long asset(JdbcTemplate jdbc, String storageKey) {
        return jdbc.queryForObject("INSERT INTO assets (uploader_id, storage_key, content_type, size_bytes) "
                + "VALUES ('00000000-0000-0000-0000-000000000001', ?, 'image/png', 10) RETURNING id",
                Long.class, storageKey);
    }

    private static long revision(JdbcTemplate jdbc, long routeId, int number, Long gestureAssetId) {
        return jdbc.queryForObject("INSERT INTO route_revisions (route_id, revision, author_id, title_en, "
                + "vehicle_type_id, gesture_asset_id, fare, duration_min) VALUES (?, ?, "
                + "'00000000-0000-0000-0000-000000000001', 'Line', (SELECT id FROM vehicle_types LIMIT 1), "
                + "?, 5, 20) RETURNING id", Long.class, routeId, number, gestureAssetId);
    }

    @Test
    void returnsTheGestureOfEachRevisionThatHasOne() {
        assertEquals(Map.of(withGesture, gestureAsset, anotherWithGesture, anotherGestureAsset),
                repository.findGestureAssetIds(List.of(withGesture, withoutGesture, anotherWithGesture)));
    }

    @Test
    void leavesOutRevisionsWithoutAGestureAndUnknownRevisions() {
        assertTrue(repository.findGestureAssetIds(List.of(withoutGesture, 999_999L)).isEmpty());
    }

    @Test
    void worksWithASet() {
        assertEquals(Map.of(withGesture, gestureAsset), repository.findGestureAssetIds(Set.of(withGesture)));
    }

    @Test
    void noRevisionsMeansNoQuery() {
        assertTrue(repository.findGestureAssetIds(List.of()).isEmpty());
    }
}
