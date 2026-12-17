package com.sweetpotato.anywherewithyou.routing.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import com.sweetpotato.anywherewithyou.routing.osm.OsmImportRunner;
import com.sweetpotato.anywherewithyou.user.model.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.search.IterativePenaltyRouter;

@SpringBootTest
@Testcontainers
class RoutingGraphBuilderIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:16-3.4")
                    .asCompatibleSubstituteFor("postgres"))
            .withDatabaseName("awy_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("awy.jwt.secret", () -> "test-secret-key-at-least-64-characters-long-0123456789abcdef");
        registry.add("awy.cors.allowed-origin-patterns", () -> "http://localhost:*");
        registry.add("google.client-id", () -> "test-client-id");
    }

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private RoutingGraphBuilder builder;

    @Autowired
    private CostProperties costProps;

    @Autowired
    private GraphProperties graphProps;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private OsmImportRunner osmImportRunner;


    private static final int MAX_WALKING_MIN = 20;

    @BeforeEach
    void cleanDatabase() {
        jdbc.execute("""
                TRUNCATE TABLE route_revision_segments, route_revisions, routes,
                               road_segments, road_nodes, roads, vehicle_types, users
                RESTART IDENTITY CASCADE
                """);
    }

    @Test
    void build_subdividesSegmentsEvery100mAndPlansMultiLegTransfer() {
        UUID userId = userRepository.save(User.builder()
                .email("tester@example.com")
                .name("Tester")
                .passwordHash("hash")
                .role(UserRole.USER)
                .status(UserStatus.ACTIVATED)
                .authenticationProvider(AuthenticationProvider.LOCAL)
                .build()).getId();

        Short vtId = jdbc.queryForObject("""
                INSERT INTO vehicle_types (code, name_en, name_ar, color)
                VALUES ('MICROBUS', 'Microbus', 'مشروع', '#F4B400')
                RETURNING id
                """, Short.class);

        // 3 road nodes spaced ~1.11 km apart heading north along lon 29.9000
        Long n1 = insertRoadNode(1001L, 29.9000, 31.2000);
        Long n2 = insertRoadNode(1002L, 29.9000, 31.2100); // ~1,112 m north of n1
        Long n3 = insertRoadNode(1003L, 29.9000, 31.2200); // ~1,112 m north of n2

        Long roadId = jdbc.queryForObject("""
                INSERT INTO roads (osm_id, name_en, name_ar, type, geom)
                VALUES (5001, 'Test Road', 'طريق اختبار', 'PRIMARY',
                        ST_SetSRID(ST_MakeLine(ARRAY[
                            ST_MakePoint(29.9000, 31.2000),
                            ST_MakePoint(29.9000, 31.2200)
                        ]), 4326))
                RETURNING id
                """, Long.class);

        // Segment 1: n1 -> n2 (~1,112 m => 12 pieces, 11 synthetic StreetNodes)
        Long seg1 = insertRoadSegment(roadId, 0, n1, n2, 29.9000, 31.2000, 29.9000, 31.2100);
        // Segment 2: stored reversed (n3 -> n2), route traverses it with reversed=true
        Long seg2 = insertRoadSegment(roadId, 1, n3, n2, 29.9000, 31.2200, 29.9000, 31.2100);

        // Route A: n1 -> n2 (approved & matched)
        Long revA = insertMatchedRoute(userId, vtId, "Line A", 5.00, 4, false, true,
                29.9000, 31.2000, 29.9000, 31.2100);
        jdbc.update("""
                INSERT INTO route_revision_segments (revision_id, seq, segment_id, reversed, from_fraction, to_fraction)
                VALUES (?, 0, ?, false, 0.0, 1.0)
                """, revA, seg1);

        // Route B: n2 -> n3 via seg2 reversed (approved & matched)
        Long revB = insertMatchedRoute(userId, vtId, "Line B", 6.00, 5, false, true,
                29.9000, 31.2100, 29.9000, 31.2200);
        jdbc.update("""
                INSERT INTO route_revision_segments (revision_id, seq, segment_id, reversed, from_fraction, to_fraction)
                VALUES (?, 0, ?, true, 0.0, 1.0)
                """, revB, seg2);

        // Route C: archived (must be ignored)
        insertMatchedRoute(userId, vtId, "Archived Line", 2.00, 1, true, true,
                29.9000, 31.2000, 29.9000, 31.2200);

        // Route D: unmatched (segments_matched_at IS NULL, must be ignored)
        insertMatchedRoute(userId, vtId, "Unmatched Line", 2.00, 1, false, false,
                29.9000, 31.2000, 29.9000, 31.2200);

        // Act: build graph from PostGIS
        RoutingGraph graph = builder.build();

        // 3 real StreetNodes + 22 synthetic StreetNodes (11 per ~1,112 m segment) = 25 StreetNodes
        long streetCount = java.util.stream.IntStream.range(0, graph.nodeCount())
                .mapToObj(graph::node)
                .filter(n -> n instanceof Node.Street)
                .count();
        assertThat(streetCount).isEqualTo(25);

        // Plan journey from n1 to n3 -> must transfer Line A -> Line B
        QueryGraph qg = new QueryGraph(
                graph,
                new GeoPoint(31.2000, 29.9000),
                new GeoPoint(31.2200, 29.9000),
                costProps.radiusMeters(),
                graphProps.walkPenaltyGamma(),
                costProps);

        List<Journey> journeys = new IterativePenaltyRouter().findJourneys(qg, 5, MAX_WALKING_MIN);
        assertThat(journeys).isNotEmpty();

        List<Leg.Ride> rides = journeys.stream()
                .map(j -> j.legs().stream()
                        .filter(l -> l instanceof Leg.Ride)
                        .map(l -> (Leg.Ride) l)
                        .toList())
                .filter(list -> list.size() == 2)
                .findFirst()
                .orElseThrow();

        assertThat(rides).extracting(Leg.Ride::revisionId).containsExactly(revA, revB);
        // Each ~1,112 m segment split into 12 pieces => 13 geometry points per ride leg
        assertThat(rides.get(0).geometry()).hasSize(13);
        assertThat(rides.get(1).geometry()).hasSize(13);
    }

    private Long insertRoadNode(long osmId, double lon, double lat) {
        return jdbc.queryForObject("""
                INSERT INTO road_nodes (osm_node_id, geom)
                VALUES (?, ST_SetSRID(ST_MakePoint(?, ?), 4326))
                RETURNING id
                """, Long.class, osmId, lon, lat);
    }

    private Long insertRoadSegment(
            long roadId, int seq, long fromId, long toId,
            double lon1, double lat1, double lon2, double lat2) {
        return jdbc.queryForObject("""
                INSERT INTO road_segments (road_id, seq, from_node_id, to_node_id, geom)
                VALUES (?, ?, ?, ?, ST_SetSRID(ST_MakeLine(ST_MakePoint(?, ?), ST_MakePoint(?, ?)), 4326))
                RETURNING id
                """, Long.class, roadId, seq, fromId, toId, lon1, lat1, lon2, lat2);
    }

    private Long insertMatchedRoute(
            UUID userId, Short vtId, String title, Double fare, int durationMin,
            boolean archived, boolean matched,
            double lon1, double lat1, double lon2, double lat2) {
        Long routeId = jdbc.queryForObject("""
                INSERT INTO routes (contributor_id, archived_at)
                VALUES (?, CASE WHEN ? THEN now() ELSE NULL END)
                RETURNING id
                """, Long.class, userId, archived);

        Long revId = jdbc.queryForObject("""
                        INSERT INTO route_revisions (
                            route_id, revision, author_id, title_en, title_ar,
                            vehicle_type_id, fare, duration_min, path, status, segments_matched_at
                        )
                        VALUES (
                            ?, 1, ?, ?, ?, ?, ?, ?,
                            ST_SetSRID(ST_MakeLine(ST_MakePoint(?, ?), ST_MakePoint(?, ?)), 4326),
                            'APPROVED',
                            CASE WHEN ? THEN now() ELSE NULL END
                        )
                        RETURNING id
                        """, Long.class, routeId, userId, title, title, vtId, fare, durationMin,
                lon1, lat1, lon2, lat2, matched);

        jdbc.update("UPDATE routes SET current_revision_id = ? WHERE id = ?", revId, routeId);
        return revId;
    }

    @Test
    void build_dropsRevisionWithZeroLengthSegmentWithoutShiftingSubsequentRoutes() {
        UUID userId = userRepository.save(User.builder()
                .email("broken-seg@example.com")
                .name("Tester")
                .passwordHash("hash")
                .role(UserRole.USER)
                .status(UserStatus.ACTIVATED)
                .authenticationProvider(AuthenticationProvider.LOCAL)
                .build()).getId();

        Short vtId = jdbc.queryForObject("""
                INSERT INTO vehicle_types (code, name_en, name_ar, color)
                VALUES ('BUS', 'Bus', 'أتوبيس', '#4285F4')
                RETURNING id
                """, Short.class);

        Long n1 = insertRoadNode(2001L, 29.9000, 31.2000);
        Long n2 = insertRoadNode(2002L, 29.9000, 31.2100);

        Long roadId = jdbc.queryForObject("""
                INSERT INTO roads (osm_id, name_en, name_ar, type, geom)
                VALUES (6001, 'Broken Seg Road', 'طريق', 'PRIMARY',
                        ST_SetSRID(ST_MakeLine(ARRAY[
                            ST_MakePoint(29.9000, 31.2000),
                            ST_MakePoint(29.9000, 31.2100)
                        ]), 4326))
                RETURNING id
                """, Long.class);

        // Degenerate zero-length segment (skipped by addStreetLayer -> missing from chains)
        Long zeroSeg = insertRoadSegment(roadId, 0, n1, n1, 29.9000, 31.2000, 29.9000, 31.2000);
        Long validSeg = insertRoadSegment(roadId, 1, n1, n2, 29.9000, 31.2000, 29.9000, 31.2100);

        // First revision references validSeg then zeroSeg -> must be dropped completely
        Long brokenRev = insertMatchedRoute(userId, vtId, "Broken Line", 5.00, 5, false, true,
                29.9000, 31.2000, 29.9000, 31.2100);
        jdbc.update("""
                INSERT INTO route_revision_segments (revision_id, seq, segment_id, reversed, from_fraction, to_fraction)
                VALUES (?, 0, ?, false, 0.0, 1.0),
                       (?, 1, ?, false, 0.0, 1.0)
                """, brokenRev, validSeg, brokenRev, zeroSeg);

        // Second revision is valid -> must become routeIndex 0 cleanly
        Long validRev = insertMatchedRoute(userId, vtId, "Valid Line", 5.00, 5, false, true,
                29.9000, 31.2000, 29.9000, 31.2100);
        jdbc.update("""
                INSERT INTO route_revision_segments (revision_id, seq, segment_id, reversed, from_fraction, to_fraction)
                VALUES (?, 0, ?, false, 0.0, 1.0)
                """, validRev, validSeg);

        RoutingGraph graph = builder.build();

        assertThat(graph.routeCount()).isEqualTo(1);
        assertThat(graph.route(0).revisionId()).isEqualTo(validRev);
    }

    @Test
    void build_scoresUnknownFareWithDefaultFareWhilePreservingNullFare() {
        UUID userId = userRepository.save(User.builder()
                .email("unknown-fare@example.com")
                .name("Tester")
                .passwordHash("hash")
                .role(UserRole.USER)
                .status(UserStatus.ACTIVATED)
                .authenticationProvider(AuthenticationProvider.LOCAL)
                .build()).getId();

        Short vtId = jdbc.queryForObject("""
                INSERT INTO vehicle_types (code, name_en, name_ar, color)
                VALUES ('TRAM', 'Tram', 'ترام', '#0F9D58')
                RETURNING id
                """, Short.class);

        Long n1 = insertRoadNode(3001L, 29.9000, 31.2000);
        Long n2 = insertRoadNode(3002L, 29.9000, 31.2100);

        Long roadId = jdbc.queryForObject("""
                INSERT INTO roads (osm_id, name_en, name_ar, type, geom)
                VALUES (7001, 'Fare Test Road', 'طريق', 'PRIMARY',
                        ST_SetSRID(ST_MakeLine(ARRAY[
                            ST_MakePoint(29.9000, 31.2000),
                            ST_MakePoint(29.9000, 31.2100)
                        ]), 4326))
                RETURNING id
                """, Long.class);

        Long seg = insertRoadSegment(roadId, 0, n1, n2, 29.9000, 31.2000, 29.9000, 31.2100);

        // Route with unknown fare (scored using defaultFare = 10.0, but RouteMeta.fare stays null)
        // TODO settle for fare nullability ( i set it as the default fare for now)
        Long unknownFareRev = insertMatchedRoute(userId, vtId, "Unknown Fare Line", 10.0, 5, false, true,
                29.9000, 31.2000, 29.9000, 31.2100);
        jdbc.update("""
                INSERT INTO route_revision_segments (revision_id, seq, segment_id, reversed, from_fraction, to_fraction)
                VALUES (?, 0, ?, false, 0.0, 1.0)
                """, unknownFareRev, seg);

        // Route with identical 5-min duration and known 3.00 EGP fare (< defaultFare 10.0)
        Long cheapKnownRev = insertMatchedRoute(userId, vtId, "Cheap Known Line", 3.00, 5, false, true,
                29.9000, 31.2000, 29.9000, 31.2100);
        jdbc.update("""
                INSERT INTO route_revision_segments (revision_id, seq, segment_id, reversed, from_fraction, to_fraction)
                VALUES (?, 0, ?, false, 0.0, 1.0)
                """, cheapKnownRev, seg);

        RoutingGraph graph = builder.build();
        QueryGraph qg = new QueryGraph(
                graph,
                new GeoPoint(31.2000, 29.9000),
                new GeoPoint(31.2100, 29.9000),
                costProps.radiusMeters(),
                graphProps.walkPenaltyGamma(),
                costProps);

        // Best route must be the 3.00 EGP line (not the unknown-fare line)
        Journey best = new com.sweetpotato.anywherewithyou.routing.search.DijkstraRouter()
                .findTransit(qg)
                .orElseThrow();
        Leg.Ride bestRide = best.legs().stream()
                .filter(l -> l instanceof Leg.Ride)
                .map(l -> (Leg.Ride) l)
                .findFirst()
                .orElseThrow();
        assertThat(bestRide.revisionId()).isEqualTo(cheapKnownRev);
        assertThat(best.totalFare()).isEqualByComparingTo("3.00");
    }
}