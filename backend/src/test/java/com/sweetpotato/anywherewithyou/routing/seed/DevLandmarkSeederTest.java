package com.sweetpotato.anywherewithyou.routing.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class DevLandmarkSeederTest {

    @Container
    static final PostgreSQLContainer<?> DB = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    private static JdbcTemplate jdbc;
    private static DevLandmarkSeeder seeder;

    @BeforeAll
    static void migrate() {
        DataSource dataSource = new DriverManagerDataSource(DB.getJdbcUrl(), DB.getUsername(), DB.getPassword());
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration").load().migrate();
        jdbc = new JdbcTemplate(dataSource);
        seeder = new DevLandmarkSeeder(jdbc, new TransactionTemplate(new DataSourceTransactionManager(dataSource)));
    }

    private static int count(String where) {
        return jdbc.queryForObject("SELECT count(*) FROM landmarks WHERE " + where, Integer.class);
    }

    @Test
    void seedsTheLandmarksAndIsRepeatable() {
        jdbc.update("INSERT INTO landmarks (osm_id, name_en, category, location) "
                + "VALUES (42, 'Real Mosque', 'MOSQUE', ST_SetSRID(ST_MakePoint(29.9, 31.2), 4326))");
        jdbc.update("INSERT INTO landmarks (osm_id, name_en, category, location) VALUES (?, 'Stale Seed', 'SHOP', "
                + "ST_SetSRID(ST_MakePoint(29.9, 31.2), 4326))", SeedRoutes.SEED_ID_BASE + 999);

        seeder.run(null);
        seeder.run(null);

        assertEquals(2, count("osm_id >= " + SeedRoutes.SEED_ID_BASE));
        assertEquals(0, count("name_en = 'Stale Seed'"));
        assertEquals(1, count("name_en = 'Real Mosque'"));
        assertEquals(1, count("name_en = 'Raml Station' AND category = 'STATION'"));
    }
}
