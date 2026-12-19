package com.sweetpotato.anywherewithyou.osmimport;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class ImportRepositoryTest {

    private static final long ROAD = 100L;

    @Container
    static final PostgreSQLContainer POSTGIS = new PostgreSQLContainer(
            DockerImageName.parse("postgis/postgis:18-3.7").asCompatibleSubstituteFor("postgres"));

    static JdbcTemplate jdbc;
    static ImportRepository repository;

    @BeforeAll
    static void migrate() {
        DriverManagerDataSource ds = new DriverManagerDataSource(
                POSTGIS.getJdbcUrl(), POSTGIS.getUsername(), POSTGIS.getPassword());
        Flyway.configure().dataSource(ds).load().migrate();
        jdbc = new JdbcTemplate(ds);
        repository = new ImportRepository(jdbc, new DataSourceTransactionManager(ds));
    }

    @BeforeEach
    void clean() {
        jdbc.execute("TRUNCATE road_segments, roads, road_nodes RESTART IDENTITY CASCADE");
    }

    @Test
    void reimportingSamePlanCreatesNoDuplicatesAndKeepsSegmentIds() {
        ImportPlan plan = chain(1, 2, 3);

        repository.persist(plan);
        List<Long> idsBefore = segmentIds();
        ImportRepository.PersistResult second = repository.persist(plan);

        assertThat(count("roads")).isEqualTo(1);
        assertThat(count("road_nodes")).isEqualTo(3);
        assertThat(count("road_segments")).isEqualTo(2);
        assertThat(segmentIds()).isEqualTo(idsBefore);
        assertThat(second.segmentsInserted()).isZero();
        assertThat(second.segmentsUpdated()).isEqualTo(2);
        assertThat(second.roadsUpdated()).isEqualTo(1);
        assertThat(second.staleSegments()).isEmpty();
    }

    @Test
    void removedSegmentIsReportedStaleAndNotDeleted() {
        repository.persist(chain(1, 2, 3));

        ImportRepository.PersistResult result = repository.persist(chain(1, 2));

        assertThat(count("road_segments")).isEqualTo(2);
        assertThat(result.staleSegments()).hasSize(1);
        ImportRepository.StaleSegment stale = result.staleSegments().getFirst();
        assertThat(stale.roadOsmId()).isEqualTo(ROAD);
        assertThat(stale.fromOsmNode()).isEqualTo(2L);
        assertThat(stale.toOsmNode()).isEqualTo(3L);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM road_segments WHERE id = ?", Long.class, stale.id()))
                .isEqualTo(1L);
    }

    @Test
    void newSegmentGetsSeqAboveExistingMaxEvenWithStaleSegments() {
        repository.persist(chain(1, 2, 3));

        ImportRepository.PersistResult result = repository.persist(chain(1, 2, 4));

        assertThat(result.segmentsInserted()).isEqualTo(1);
        assertThat(result.staleSegments()).hasSize(1);
        assertThat(count("road_segments")).isEqualTo(3);
        Integer seq = jdbc.queryForObject(
                "SELECT seq FROM road_segments WHERE from_osm_node = 2 AND to_osm_node = 4", Integer.class);
        assertThat(seq).isEqualTo(2);
    }

    private static ImportPlan chain(long... nodeIds) {
        List<ImportPlan.NodeRecord> nodes = new ArrayList<>();
        List<ImportPlan.SegmentRecord> segments = new ArrayList<>();
        for (int i = 0; i < nodeIds.length; i++) {
            nodes.add(new ImportPlan.NodeRecord(nodeIds[i], 31.2, lon(nodeIds[i])));
            if (i > 0) {
                segments.add(new ImportPlan.SegmentRecord(ROAD, nodeIds[i - 1], nodeIds[i], 0,
                        wkt(nodeIds[i - 1], nodeIds[i])));
            }
        }
        ImportPlan.RoadRecord road = new ImportPlan.RoadRecord(
                ROAD, RoadType.RESIDENTIAL, true, true, false, "Test", "Test", null, wkt(nodeIds));
        ImportStats stats = new ImportStats(1, 1, new HashMap<>(), new HashMap<>(), 0, 0, segments.size(), 0);
        return new ImportPlan(List.of(road), segments, nodes, stats);
    }

    private static double lon(long node) {
        return 29.9 + 0.001 * node;
    }

    private static String wkt(long... nodeIds) {
        return java.util.Arrays.stream(nodeIds)
                .mapToObj(n -> lon(n) + " 31.2")
                .collect(Collectors.joining(", ", "LINESTRING(", ")"));
    }

    private static long count(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + table, Long.class);
    }

    private static List<Long> segmentIds() {
        return jdbc.queryForList("SELECT id FROM road_segments ORDER BY id", Long.class);
    }
}