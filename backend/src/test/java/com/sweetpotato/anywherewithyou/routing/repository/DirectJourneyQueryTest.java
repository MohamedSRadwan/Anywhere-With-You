package com.sweetpotato.anywherewithyou.routing.repository;

import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.cost.JourneyCostCalculator;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes;
import com.sweetpotato.anywherewithyou.routing.service.DirectJourneyPlanner;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.data.jpa.repository.Query;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * The v1 direct query ({@code findDirectCandidates}) against PostGIS. It reads only a route's
 * {@code path}: it knows nothing about road segments or {@code segments_matched_at}, and the
 * tables below are a reduced copy of the real ones, enough for that query.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DirectJourneyQueryTest {

    // Synthetic north-south corridor: A (north) -> B (south), about 3.3 km.
    private static final double LON = 29.9400;
    private static final double A_LAT = 31.1900;
    private static final double B_LAT = 31.1600;
    private static final double[][] SOUTHBOUND = {{A_LAT, LON}, {B_LAT, LON}};

    private PostgreSQLContainer<?> postgres;
    private JdbcTemplate jdbc;
    private RouteRevisionRepository repository;
    private long vehicleTypeId;

    @BeforeAll
    void startDatabase() {
        assumeTrue(DockerClientFactory.instance().isDockerAvailable(), "Skipped: needs Docker for PostGIS");
        postgres = new PostgreSQLContainer<>(
                DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbc = new JdbcTemplate(dataSource);
        repository = repositoryOver(new NamedParameterJdbcTemplate(dataSource));

        jdbc.execute("CREATE EXTENSION IF NOT EXISTS postgis");
        jdbc.execute("DROP TABLE IF EXISTS routes, route_revisions, vehicle_types");
        jdbc.execute("CREATE TABLE vehicle_types (id bigserial PRIMARY KEY, code text, name_en text, "
                + "name_ar text, color text)");
        // Fare and duration are nullable here on purpose, to test how the query maps unknowns. In the
        // real schema both are NOT NULL (V4).
        jdbc.execute("CREATE TABLE route_revisions (id bigserial PRIMARY KEY, title_en text, title_ar text, "
                + "vehicle_type_id bigint, fare numeric(8,2), duration_min int, "
                + "path geometry(LineString, 4326))");
        jdbc.execute("CREATE TABLE routes (id bigserial PRIMARY KEY, current_revision_id bigint, "
                + "archived_at timestamptz)");
    }

    @org.junit.jupiter.api.AfterAll
    void stopDatabase() {
        if (postgres != null) {
            postgres.stop();
        }
    }

    @BeforeEach
    void cleanTables() {
        jdbc.execute("TRUNCATE routes, route_revisions, vehicle_types");
        vehicleTypeId = jdbc.queryForObject("INSERT INTO vehicle_types (code, name_en, name_ar, color) "
                + "VALUES ('MICROBUS', 'Microbus', 'مشروع', '#F4B400') RETURNING id", Long.class);
    }

    @Nested
    class Matching {

        @Test
        void mapsEveryColumnOfTheProjection() {
            long id = insertRoute("T1", "6.00", 12, SOUTHBOUND);

            DirectJourneyCandidate c = single(find(31.1825, LON, 31.1675, LON, 500));

            assertThat(c.getRevisionId()).isEqualTo(id);
            assertThat(c.getTitleEn()).isEqualTo("T1");
            assertThat(c.getTitleAr()).isEqualTo("T1 ar");
            assertThat(c.getVehicleCode()).isEqualTo("MICROBUS");
            assertThat(c.getVehicleNameEn()).isEqualTo("Microbus");
            assertThat(c.getVehicleNameAr()).isEqualTo("مشروع");
            assertThat(c.getVehicleColor()).isEqualTo("#F4B400");
            assertThat(c.getFare()).isEqualByComparingTo("6.00");
            assertThat(c.getDurationMin()).isEqualTo(12);
        }

        @Test
        void computesFractionsAndBoardAndAlightPoints() {
            insertRoute("T1", "6.00", 12, SOUTHBOUND);

            // A quarter and three quarters of the way down.
            DirectJourneyCandidate c = single(find(31.1825, LON, 31.1675, LON, 500));

            assertThat(c.getBoardFraction()).isCloseTo(0.25, within(1e-9));
            assertThat(c.getAlightFraction()).isCloseTo(0.75, within(1e-9));
            assertThat(c.getBoardLat()).isCloseTo(31.1825, within(1e-9));
            assertThat(c.getBoardLon()).isCloseTo(LON, within(1e-9));
            assertThat(c.getAlightLat()).isCloseTo(31.1675, within(1e-9));
            assertThat(c.getAlightLon()).isCloseTo(LON, within(1e-9));
        }

        @Test
        void rideGeometryIsOnlyTheRiddenPartIncludingBends() {
            double[][] bent = {{31.1900, 29.9400}, {31.1750, 29.9400}, {31.1750, 29.9600}};
            insertRoute("L", "6.00", 12, bent);

            Journey journey = new JourneyCostCalculator(new CostProperties(500, 5, 80, 1.3))
                    .toJourney(new GeoPoint(31.1825, 29.9400), new GeoPoint(31.1750, 29.9500),
                            single(find(31.1825, 29.9400, 31.1750, 29.9500, 500)))
                    .orElseThrow();

            List<GeoPoint> geometry = ((Leg.Ride) journey.legs().get(1)).geometry();
            assertThat(geometry).containsExactly(
                    new GeoPoint(31.1825, 29.94), new GeoPoint(31.175, 29.94), new GeoPoint(31.175, 29.95));
        }

        @Test
        void walkDistancesAreInMetresAndNotSwapped() {
            insertRoute("T1", "6.00", 12, SOUTHBOUND);

            // At 31.18 N, 0.001 degrees of longitude is about 95 m. Origin 1x off, destination 3x off.
            DirectJourneyCandidate c = single(find(31.1825, LON + 0.001, 31.1675, LON + 0.003, 500));

            assertThat(c.getWalkToBoardMeters()).isCloseTo(95.3, within(1.0));
            assertThat(c.getWalkFromAlightMeters()).isCloseTo(285.9, within(2.0));
        }
    }

    @Nested
    class Filtering {

        @Test
        void excludesTravelAgainstTheDirectionOfTheLine() {
            insertRoute("T1", "6.00", 12, SOUTHBOUND);

            assertThat(find(B_LAT, LON, A_LAT, LON, 500)).isEmpty();
        }

        @Test
        void excludesAZeroLengthRide() {
            insertRoute("T1", "6.00", 12, SOUTHBOUND);

            assertThat(find(31.1750, LON, 31.1750, LON, 500)).isEmpty();
        }

        @Test
        void requiresTheOriginToBeWithinTheRadius() {
            insertRoute("T1", "6.00", 12, SOUTHBOUND);

            // 0.006 degrees of longitude is about 572 m.
            assertThat(find(31.1825, LON + 0.006, 31.1675, LON, 500)).isEmpty();
            assertThat(find(31.1825, LON + 0.006, 31.1675, LON, 600)).hasSize(1);
        }

        @Test
        void requiresTheDestinationToBeWithinTheRadius() {
            insertRoute("T1", "6.00", 12, SOUTHBOUND);

            assertThat(find(31.1825, LON, 31.1675, LON + 0.006, 500)).isEmpty();
            assertThat(find(31.1825, LON, 31.1675, LON + 0.006, 600)).hasSize(1);
        }

        @Test
        void excludesArchivedRoutes() {
            insertRoute("T1", "6.00", 12, SOUTHBOUND);
            jdbc.update("UPDATE routes SET archived_at = now()");

            assertThat(find(A_LAT, LON, B_LAT, LON, 500)).isEmpty();
        }

        @Test
        void returnsOnlyTheCurrentRevisionOfARoute() {
            long old = insertRoute("old", "6.00", 12, SOUTHBOUND);
            long current = insertRevision("current", "7.00", 12, SOUTHBOUND);
            jdbc.update("UPDATE routes SET current_revision_id = ? WHERE current_revision_id = ?", current, old);
            insertRevision("under review", "8.00", 12, SOUTHBOUND);

            assertThat(find(A_LAT, LON, B_LAT, LON, 500))
                    .extracting(DirectJourneyCandidate::getTitleEn)
                    .containsExactly("current");
        }

        @Test
        void keepsUnknownFareAndDurationAsNull() {
            insertRoute("unknown", null, null, SOUTHBOUND);

            DirectJourneyCandidate c = single(find(A_LAT, LON, B_LAT, LON, 500));

            assertThat(c.getFare()).isNull();
            assertThat(c.getDurationMin()).isNull();
        }
    }

    /**
     * What the direct planner returns on the seeded test grid ({@code SeedRoutes.testNetworkNodes()}).
     * Each route is stored with the path {@code SeedRoutes.routePath} builds from its segments.
     *
     * <p>
     * This planner is the v1 one: one ride, no transfers, and no idea of road segments. So it
     * differs from the graph planner on the same data (see {@code SeededJourneysTest}):
     * <ul>
     * <li>T12 (approved, not matched to segments) <em>is</em> found here; the graph never loads it.</li>
     * <li>A0 to E returns only the slow direct bus T10. The faster T8 + T9 transfer needs the graph.</li>
     * <li>A0 to SE returns nothing: it needs two transfers.</li>
     * <li>Fractions are planar (lon/lat), so a ride over a bend (T10) is timed slightly differently
     * from the graph's metre-based one: 22.1 min here against 23.7 min there for A0 to MID.</li>
     * </ul>
     * Expected values were computed by reproducing the query's arithmetic (planar
     * {@code ST_LineLocatePoint}, wait 5 min, walking about 0 m); they have not been run
     * against PostGIS by the author.
     */
    @Nested
    class SeedFixtureExpectations {

        @BeforeEach
        void seed() {
            SeedRoutes.Network network = SeedRoutes.network();
            for (SeedRoutes.SeedRoute s : SeedRoutes.all()) {
                double[][] path = SeedRoutes.routePath(s, key -> network.straightGeometry(network.segment(key)))
                        .toArray(new double[0][]);
                if (s.state() == SeedRoutes.State.UNDER_REVIEW) {
                    insertRevision(s.titleEn(), money(s), s.durationMin(), path);
                    continue;
                }
                insertRoute(s.titleEn(), money(s), s.durationMin(), path);
                if (s.state() == SeedRoutes.State.ARCHIVED) {
                    jdbc.update("UPDATE routes SET archived_at = now() WHERE id = (SELECT max(id) FROM routes)");
                }
            }
        }

        @Test
        void southbound() {
            // T12 is approved but unmatched: the direct planner does not care, so it is here too.
            assertJourneys("t_a0", "t_a1", "T12=15.0", "T1=17.0", "T4=19.0", "T2=25.0");
        }

        @Test
        void northbound() {
            assertJourneys("t_a1", "t_a0", "T3=17.0");
        }

        @Test
        void halfWay() {
            // T1 and T8 tie, and the planner's sort is stable over an unordered query, so their
            // relative order is not asserted. T10 bends at MID: planar fraction 3/7, not 1/2.
            assertThat(plan("t_a0", "t_mid"))
                    .containsExactlyInAnyOrder("T12=10.0", "T1=11.0", "T8=11.0", "T4=12.0", "T2=15.0", "T10=22.1");
        }

        @Test
        void aSlowDirectLineIsTheOnlyCandidateAcrossTheBend() {
            // The graph also offers T8 + T9 with one transfer (24.0 min); the direct planner cannot.
            assertJourneys("t_a0", "t_e", "T10=45.0");
        }

        @Test
        void startingMidwayPicksTheFeederOverTheLongLine() {
            assertJourneys("t_mid", "t_e", "T9=13.0", "T10=27.9");
        }

        @Test
        void aDestinationThatNeedsTransfersHasNoDirectJourney() {
            assertThat(plan("t_a0", "t_se")).isEmpty();
        }

        @Test
        void archivedAndUnderReviewRoutesAreNeverReturned() {
            String[][] queries = {{"t_a0", "t_a1"}, {"t_a1", "t_a0"}, {"t_a0", "t_mid"}, {"t_a0", "t_e"},
                    {"t_mid", "t_e"}};
            for (String[] query : queries) {
                assertThat(plan(query[0], query[1])).noneMatch(j -> j.startsWith("T6=") || j.startsWith("T7="));
            }
        }

        @Test
        void unreachableDestination() {
            assertThat(planTo("t_a0", new double[] {31.316667, 30.066667})).isEmpty();
        }

        private void assertJourneys(String from, String to, String... expected) {
            assertThat(plan(from, to)).containsExactly(expected);
        }

        private List<String> plan(String from, String to) {
            return planTo(from, at(to));
        }

        private List<String> planTo(String from, double[] to) {
            CostProperties properties = new CostProperties(500, 5, 80, 1.3);
            DirectJourneyPlanner planner = new DirectJourneyPlanner(
                    repository, new JourneyCostCalculator(properties), properties);
            double[] origin = at(from);

            return planner.plan(new GeoPoint(origin[0], origin[1]), new GeoPoint(to[0], to[1])).stream()
                    .map(j -> {
                        String title = ((Leg.Ride) j.legs().get(1)).titleEn();
                        String code = title.substring(SeedRoutes.TEST_PREFIX.length()).split(" ")[0];
                        return code + "=" + Math.round(j.totalMinutes() * 10) / 10.0;
                    })
                    .toList();
        }

        /** (lat, lon) of a seeded test junction. */
        private double[] at(String nodeKey) {
            SeedRoutes.SeedNode node = SeedRoutes.network().node(nodeKey);
            return new double[] {node.lat(), node.lon()};
        }

        private String money(SeedRoutes.SeedRoute s) {
            BigDecimal fare = s.fare();
            return fare == null ? null : fare.toPlainString();
        }
    }

    // ---- helpers ----

    private List<DirectJourneyCandidate> find(double oLat, double oLon, double dLat, double dLon, double radius) {
        return repository.findDirectCandidates(oLon, oLat, dLon, dLat, radius);
    }

    private static DirectJourneyCandidate single(List<DirectJourneyCandidate> candidates) {
        assertThat(candidates).hasSize(1);
        return candidates.get(0);
    }

    private long insertRoute(String title, String fare, Integer durationMin, double[][] latLon) {
        long revision = insertRevision(title, fare, durationMin, latLon);
        jdbc.update("INSERT INTO routes (current_revision_id) VALUES (?)", revision);
        return revision;
    }

    private long insertRevision(String title, String fare, Integer durationMin, double[][] latLon) {
        String wkt = Arrays.stream(latLon)
                .map(p -> p[1] + " " + p[0])
                .collect(java.util.stream.Collectors.joining(",", "LINESTRING(", ")"));
        return jdbc.queryForObject("INSERT INTO route_revisions "
                        + "(title_en, title_ar, vehicle_type_id, fare, duration_min, path) "
                        + "VALUES (?, ?, ?, CAST(? AS numeric), CAST(? AS int), ST_GeomFromText(?, 4326)) RETURNING id",
                Long.class, title, title + " ar", vehicleTypeId, fare, durationMin, wkt);
    }

    /** Binds parameters by their @Param order and maps columns to getters by alias, as Spring Data does. */
    private static RouteRevisionRepository repositoryOver(NamedParameterJdbcTemplate named) {
        return (RouteRevisionRepository) Proxy.newProxyInstance(
                RouteRevisionRepository.class.getClassLoader(),
                new Class<?>[] {RouteRevisionRepository.class},
                (proxy, method, args) -> {
                    Query query = method.getAnnotation(Query.class);
                    Map<String, Object> params = new java.util.HashMap<>();
                    for (int i = 0; i < args.length; i++) {
                        params.put(method.getParameters()[i]
                                .getAnnotation(org.springframework.data.repository.query.Param.class).value(), args[i]);
                    }
                    return named.queryForList(query.value(), params).stream()
                            .map(DirectJourneyQueryTest::asCandidate)
                            .toList();
                });
    }

    private static DirectJourneyCandidate asCandidate(Map<String, Object> row) {
        return (DirectJourneyCandidate) Proxy.newProxyInstance(
                DirectJourneyCandidate.class.getClassLoader(),
                new Class<?>[] {DirectJourneyCandidate.class},
                (proxy, method, args) -> column(row, method));
    }

    private static Object column(Map<String, Object> row, Method getter) {
        String name = getter.getName().substring(3);
        String alias = Character.toLowerCase(name.charAt(0)) + name.substring(1);
        // Exact, case-sensitive match: a misspelt alias in the query must fail the test.
        assertThat(row.keySet().stream().anyMatch(alias::equals))
                .as("query returns a column named %s", alias).isTrue();
        return row.get(alias);
    }
}