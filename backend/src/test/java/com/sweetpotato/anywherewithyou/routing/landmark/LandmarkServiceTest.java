package com.sweetpotato.anywherewithyou.routing.landmark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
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
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Landmark;

/**
 * Runs the real SQL on PostGIS, on the schema the migrations create.
 *
 * <p>
 * Landmarks (0.001 degree is about 111 m of latitude and 95 m of longitude here):
 * <ul>
 * <li>M, a mosque with both names, at 31.2000 / 29.9000;</li>
 * <li>S, a school with only an Arabic name, 111 m north of M;</li>
 * <li>K, a shop with only an English name, 143 m east of M;</li>
 * <li>H, a hospital 11 km north;</li>
 * <li>two landmarks at exactly the same place, far from the rest, to check ties.</li>
 * </ul>
 */
@Testcontainers
class LandmarkServiceTest {

    @Container
    static final PostgreSQLContainer<?> DB = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    private static final GeoPoint MOSQUE = new GeoPoint(31.2000, 29.9000);

    private static JdbcTemplate jdbc;
    private static LandmarkService service;

    @BeforeAll
    static void migrateAndAddLandmarks() {
        DataSource dataSource = new DriverManagerDataSource(DB.getJdbcUrl(), DB.getUsername(), DB.getPassword());
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration").load().migrate();
        jdbc = new JdbcTemplate(dataSource);

        landmark("Al-Mursi Mosque", "مسجد المرسي", "MOSQUE", 31.2000, 29.9000);
        landmark(null, "مدرسة الأمل", "SCHOOL", 31.2010, 29.9000);
        landmark("Corner Shop", null, "SHOP", 31.2000, 29.9015);
        landmark("General Hospital", "المستشفى العام", "HOSPITAL", 31.3000, 29.9000);
        landmark("First Tie", null, "BANK", 31.4000, 29.7000);
        landmark("Second Tie", null, "BANK", 31.4000, 29.7000);

        service = new LandmarkService(jdbc, 150);
    }

    private static void landmark(String nameEn, String nameAr, String category, double lat, double lon) {
        jdbc.update("INSERT INTO landmarks (name_en, name_ar, category, location) "
                + "VALUES (?, ?, ?, ST_SetSRID(ST_MakePoint(?, ?), 4326))", nameEn, nameAr, category, lon, lat);
    }

    @Test
    void namesThePlaceTheRiderIsStandingAt() {
        Landmark landmark = service.nearest(MOSQUE).orElseThrow();

        assertEquals("Al-Mursi Mosque", landmark.nameEn());
        assertEquals("مسجد المرسي", landmark.nameAr());
        assertEquals("MOSQUE", landmark.category());
        assertEquals(0.0, landmark.distanceMeters(), 0.5);
    }

    @Test
    void reportsTheDistanceToTheLandmark() {
        // 0.0003 degrees of longitude east of the mosque is about 29 m. The shop is
        // 114 m from this point, so the mosque is still the nearest.
        Landmark landmark = service.nearest(new GeoPoint(31.2000, 29.9003)).orElseThrow();

        assertEquals("Al-Mursi Mosque", landmark.nameEn());
        assertEquals(28.6, landmark.distanceMeters(), 1.0);
    }

    @Test
    void picksTheNearestOfSeveralLandmarksInRange() {
        // 33 m south of the school and 78 m north of the mosque: both inside the radius.
        Landmark landmark = service.nearest(new GeoPoint(31.2007, 29.9000)).orElseThrow();

        assertEquals("SCHOOL", landmark.category());
        assertEquals(33.4, landmark.distanceMeters(), 1.0);
    }

    @Test
    void aLandmarkNamedInOnlyOneLanguageIsFine() {
        Landmark school = service.nearest(new GeoPoint(31.2010, 29.9000)).orElseThrow();
        assertNull(school.nameEn());
        assertEquals("مدرسة الأمل", school.nameAr());

        Landmark shop = service.nearest(new GeoPoint(31.2000, 29.9015)).orElseThrow();
        assertEquals("Corner Shop", shop.nameEn());
        assertNull(shop.nameAr());
    }

    @Test
    void returnsEmptyWhenNoLandmarkIsInRange() {
        assertTrue(service.nearest(new GeoPoint(31.25, 29.85)).isEmpty());
        assertTrue(service.nearest(new GeoPoint(0.0, 0.0)).isEmpty());
    }

    @Test
    void theRadiusIsTheLimit() {
        // 200 m west of the mosque. The school is 229 m away and the shop 343 m.
        GeoPoint twoHundredMetresWest = new GeoPoint(31.2000, 29.8979);

        assertTrue(new LandmarkService(jdbc, 150).nearest(twoHundredMetresWest).isEmpty());

        Landmark landmark = new LandmarkService(jdbc, 300).nearest(twoHundredMetresWest).orElseThrow();
        assertEquals("MOSQUE", landmark.category());
        assertEquals(200.0, landmark.distanceMeters(), 2.0);
    }

    @Test
    void aTieGoesToTheOlderLandmark() {
        Landmark landmark = service.nearest(new GeoPoint(31.4000, 29.7000)).orElseThrow();

        assertEquals("First Tie", landmark.nameEn());
    }

    @Test
    void nearestAllLooksUpEachDistinctPointAndOmitsMisses() {
        GeoPoint nowhere = new GeoPoint(0.0, 0.0);

        Map<GeoPoint, Landmark> landmarks = service.nearestAll(List.of(MOSQUE, nowhere, MOSQUE));

        assertEquals(1, landmarks.size());
        assertEquals("Al-Mursi Mosque", landmarks.get(MOSQUE).nameEn());
    }

    @Test
    void theTableRefusesALandmarkWithoutAName() {
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
                () -> landmark("  ", null, "SHOP", 31.0, 29.0));
    }

    @Test
    void theTableRefusesAnUnknownCategory() {
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
                () -> landmark("Somewhere", null, "SPACESHIP", 31.0, 29.0));
    }

    @Test
    void rejectsANonPositiveRadius() {
        assertThrows(IllegalStateException.class, () -> new LandmarkService(jdbc, 0));
        assertThrows(IllegalStateException.class, () -> new LandmarkService(jdbc, Double.NaN));
    }
}
