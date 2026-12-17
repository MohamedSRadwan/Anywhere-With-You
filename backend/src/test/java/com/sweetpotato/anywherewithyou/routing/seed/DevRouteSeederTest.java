package com.sweetpotato.anywherewithyou.routing.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import com.sweetpotato.anywherewithyou.route.dto.LatLngDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResult;
import com.sweetpotato.anywherewithyou.route.exception.RoadSnappingUnavailableException;
import com.sweetpotato.anywherewithyou.route.service.RoadSnappingService;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphProvider;
import com.sweetpotato.anywherewithyou.routing.model.Route;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import com.sweetpotato.anywherewithyou.routing.repository.VehicleTypeRepository;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedNode;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedRoute;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedSegment;

/**
 * The seeder against mocked repositories and a recording {@link JdbcTemplate}. Checks what it
 * writes and in which order, not what PostgreSQL does with it; the SQL is exercised by running the
 * dev profile against the real database.
 */
@ExtendWith(MockitoExtension.class)
class DevRouteSeederTest {

    private static final UUID AUTHOR_ID = UUID.randomUUID();
    private static final GeometryFactory GEOMETRY = new GeometryFactory(new PrecisionModel(), 4326);

    @Mock
    private RouteRepository routeRepository;
    @Mock
    private RouteRevisionRepository revisionRepository;
    @Mock
    private VehicleTypeRepository vehicleTypeRepository;
    @Mock
    private TransactionTemplate transaction;
    @Mock
    private RoadSnappingService roadSnappingService;
    @Mock
    private RoutingGraphProvider graphProvider;

    private RecordingJdbc jdbc;
    private final AtomicLong revisionIds = new AtomicLong(500);

    @BeforeEach
    void setUp() {
        jdbc = new RecordingJdbc();

        lenient().when(transaction.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> action = invocation.getArgument(0);
            return action.doInTransaction(mock(TransactionStatus.class));
        });
        lenient().when(vehicleTypeRepository.findAll()).thenReturn(List.of(vehicleType("MICROBUS"),
                vehicleType("MINIVAN"), vehicleType("BUS")));
        lenient().when(routeRepository.save(any(Route.class))).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(revisionRepository.save(any(RouteRevision.class))).thenAnswer(invocation -> {
            RouteRevision revision = invocation.getArgument(0);
            ReflectionTestUtils.setField(revision, "id", revisionIds.incrementAndGet()); // the database does this
            return revision;
        });
        lenient().when(roadSnappingService.snapToRoads(anyList())).thenReturn(snappedPath());
    }

    // ------------------------------------------------------------------ seeding

    @Test
    void seedsEveryRouteAsSegmentsOnTheRoadNetwork() {
        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        List<RouteRevision> saved = savedRevisions();
        assertThat(saved).hasSize(SeedRoutes.all().size());
        // The snapped stand-in has 3 points per segment, ends pinned to the junctions. Neighbouring
        // segments share a junction, so a route of n segments has 2n + 1 points. Test routes are
        // never snapped: 2 points per segment, n + 1 in all.
        for (RouteRevision revision : saved) {
            int segments = SeedRoutes.byTitle().get(revision.getTitleEn()).segments().size();
            int expected = revision.getTitleEn().startsWith(SeedRoutes.TEST_PREFIX) ? segments + 1 : 2 * segments + 1;
            assertThat(revision.getPath().getNumPoints()).as(revision.getTitleEn()).isEqualTo(expected);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void asksOrsOnlyForTheRealSegments() {
        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        long realSegments = SeedRoutes.network().segments().stream().filter(SeedSegment::snap).count();
        ArgumentCaptor<List<LatLngDto>> requests = ArgumentCaptor.forClass(List.class);
        verify(roadSnappingService, times((int) realSegments)).snapToRoads(requests.capture());

        SeedNode testA0 = SeedRoutes.testNetworkNodes().getFirst();
        assertThat(requests.getAllValues())
                .noneMatch(points -> points.contains(new LatLngDto(testA0.lat(), testA0.lon())));
    }

    @Test
    void keepsSegmentsStraightWhenOrsIsUnavailable() {
        doThrow(new RoadSnappingUnavailableException("Road snapping is unavailable")).when(roadSnappingService)
                .snapToRoads(anyList());

        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        // Nothing is skipped: the network needs every segment, or routes would have gaps.
        List<RouteRevision> saved = savedRevisions();
        assertThat(saved).hasSize(SeedRoutes.all().size());
        for (RouteRevision revision : saved) {
            int segments = SeedRoutes.byTitle().get(revision.getTitleEn()).segments().size();
            assertThat(revision.getPath().getNumPoints()).as(revision.getTitleEn()).isEqualTo(segments + 1);
        }
    }

    @Test
    void writesSegmentRowsAndMatchTimeOnlyForMatchedRoutes() {
        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        List<RouteRevision> saved = savedRevisions();
        List<SeedRoute> all = SeedRoutes.all();
        long matched = all.stream().filter(SeedRoute::matched).count();
        int expectedRows = all.stream().filter(SeedRoute::matched).mapToInt(r -> r.segments().size()).sum();

        assertThat(saved.stream().filter(r -> r.getSegmentsMatchedAt() != null).count()).isEqualTo(matched);
        assertThat(jdbc.statementsStartingWith("INSERT INTO route_revision_segments")).hasSize(expectedRows);
        for (RouteRevision revision : saved) {
            boolean seedMatched = SeedRoutes.byTitle().get(revision.getTitleEn()).matched();
            assertThat(revision.getSegmentsMatchedAt() != null).as(revision.getTitleEn()).isEqualTo(seedMatched);
        }
    }

    @Test
    void aReversedUseIsStoredAsReversed() {
        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        RouteRevision northbound = savedRevisions().stream()
                .filter(r -> r.getTitleEn().startsWith(SeedRoutes.TEST_PREFIX + "T3")).findFirst().orElseThrow();
        List<Statement> rows = jdbc.statementsStartingWith("INSERT INTO route_revision_segments").stream()
                .filter(s -> s.args().get(0).equals(northbound.getId())).toList();

        // args: revision id, seq, segment id, reversed
        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).args().get(1)).isEqualTo(1);
        assertThat(rows.get(1).args().get(1)).isEqualTo(2);
        assertThat(rows.get(0).args().get(3)).isEqualTo(true);
        assertThat(rows.get(1).args().get(3)).isEqualTo(true);
    }

    @Test
    void writesTheNetworkBeforeTheRoutesThatUseIt() {
        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        int nodes = jdbc.firstIndexOf("INSERT INTO road_nodes");
        int roads = jdbc.firstIndexOf("INSERT INTO roads");
        int segments = jdbc.firstIndexOf("INSERT INTO road_segments");
        int routeSegments = jdbc.firstIndexOf("INSERT INTO route_revision_segments");

        assertThat(nodes >= 0).isTrue();
        assertThat(nodes < roads).isTrue();
        assertThat(roads < segments).isTrue();
        assertThat(segments < routeSegments).isTrue();
    }

    @Test
    void skipsRoutesThatAreAlreadySeeded() {
        SeedRoutes.all().forEach(route -> jdbc.existingTitles.add(route.titleEn()));

        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        verify(revisionRepository, never()).save(any(RouteRevision.class));
        assertThat(jdbc.statementsStartingWith("INSERT INTO route_revision_segments")).isEmpty();
    }

    // ------------------------------------------------------- upgrade and reset

    @Test
    void removesRoutesTheV1SeederLeftWithoutSegmentsAndSeedsThemAgain() {
        jdbc.routeIdsToDelete.add(7L);

        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        // Route and revision point at each other: the pointer goes first, then children, then the route.
        int clearPointer = jdbc.firstIndexOf("UPDATE routes SET current_revision_id = NULL");
        int revisionSegments = jdbc.firstIndexOf("DELETE FROM route_revision_segments");
        int revisions = jdbc.firstIndexOf("DELETE FROM route_revisions");
        int routes = jdbc.firstIndexOf("DELETE FROM routes");
        assertThat(clearPointer >= 0).isTrue();
        assertThat(clearPointer < revisionSegments).isTrue();
        assertThat(revisionSegments < revisions).isTrue();
        assertThat(revisions < routes).isTrue();
        assertThat(jdbc.statementsStartingWith("DELETE FROM routes").getFirst().args()).containsExactly(7L);
        assertThat(routes < jdbc.firstIndexOf("INSERT INTO road_nodes")).isTrue();

        assertThat(savedRevisions()).hasSize(SeedRoutes.all().size());
    }

    @Test
    void neverTreatsTheDeliberatelyUnmatchedFixturesAsStale() {
        jdbc.routeIdsToDelete.add(7L);

        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        List<Object> titlesChecked = jdbc.statements.stream().filter(s -> s.sql().contains("segments_matched_at IS NULL"))
                .map(s -> s.args().get(0)).toList();
        long matchedSeeds = SeedRoutes.all().stream().filter(SeedRoute::matched).count();
        assertThat(titlesChecked).hasSize((int) matchedSeeds);
        for (SeedRoute seed : SeedRoutes.all()) {
            if (!seed.matched()) {
                assertThat(titlesChecked).doesNotContain(seed.titleEn()); // T7 and T12
            }
        }
    }

    @Test
    void resetRemovesTheSeedRoutesThenTheSeedNetworkAndSeedsAgain() {
        jdbc.routeIdsToDelete.add(7L);

        seeder(true, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        int routes = jdbc.firstIndexOf("DELETE FROM routes");
        int segments = jdbc.firstIndexOf("DELETE FROM road_segments");
        int roads = jdbc.firstIndexOf("DELETE FROM roads");
        int nodes = jdbc.firstIndexOf("DELETE FROM road_nodes");
        // Segments before roads and nodes, and routes first of all: route_revision_segments
        // restricts the deletion of a segment that a route still uses.
        assertThat(routes >= 0).isTrue();
        assertThat(routes < segments).isTrue();
        assertThat(segments < roads).isTrue();
        assertThat(roads < nodes).isTrue();
        assertThat(nodes < jdbc.firstIndexOf("INSERT INTO road_nodes")).isTrue();

        // Only rows in the synthetic id range are removed.
        assertThat(jdbc.statementsStartingWith("DELETE FROM roads").getFirst().args())
                .containsExactly(SeedRoutes.SEED_ID_BASE);
        assertThat(jdbc.statementsStartingWith("DELETE FROM road_nodes").getFirst().args())
                .containsExactly(SeedRoutes.SEED_ID_BASE);

        // Reset replaces the stale check; it does not run both.
        assertThat(jdbc.statements.stream().anyMatch(s -> s.sql().contains("segments_matched_at IS NULL"))).isFalse();
        assertThat(savedRevisions()).hasSize(SeedRoutes.all().size());
    }

    @Test
    void withoutResetTheNetworkIsNeverDeleted() {
        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        assertThat(jdbc.statementsStartingWith("DELETE FROM road_segments")).isEmpty();
        assertThat(jdbc.statementsStartingWith("DELETE FROM roads")).isEmpty();
        assertThat(jdbc.statementsStartingWith("DELETE FROM road_nodes")).isEmpty();
    }

    // ----------------------------------------------------- graph and failures

    @Test
    void reloadsTheRoutingGraphAfterSeeding() {
        seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class));

        verify(graphProvider).reload();
    }

    @Test
    void seedsNothingAndLeavesTheGraphAloneWithoutAnAuthor() {
        jdbc.users.clear(); // nobody configured, and the users table is empty

        seeder(false, "").run(mock(ApplicationArguments.class));

        verify(revisionRepository, never()).save(any(RouteRevision.class));
        verify(graphProvider, never()).reload();
    }

    @Test
    void aFailedReloadDoesNotStopStartup() {
        doThrow(new IllegalStateException("database unavailable")).when(graphProvider).reload();

        assertThatCode(() -> seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class)))
                .doesNotThrowAnyException();
    }

    @Test
    void aFailedSeedIsLoggedNotThrownAndDoesNotReload() {
        doThrow(new IllegalStateException("constraint violation")).when(transaction).execute(any());

        assertThatCode(() -> seeder(false, AUTHOR_ID.toString()).run(mock(ApplicationArguments.class)))
                .doesNotThrowAnyException();
        verify(graphProvider, never()).reload();
    }

    // ------------------------------------------------------------------ helpers

    private DevRouteSeeder seeder(boolean reset, String authorId) {
        return new DevRouteSeeder(routeRepository, revisionRepository, vehicleTypeRepository, jdbc, transaction,
                roadSnappingService, graphProvider, authorId, reset);
    }

    private List<RouteRevision> savedRevisions() {
        ArgumentCaptor<RouteRevision> revisions = ArgumentCaptor.forClass(RouteRevision.class);
        verify(revisionRepository, atLeastOnce()).save(revisions.capture());
        return revisions.getAllValues();
    }

    private static VehicleType vehicleType(String code) {
        return VehicleType.builder().code(code).build();
    }

    /** Three points, so a snapped segment is told apart from a straight one (two). */
    private static SnapResult snappedPath() {
        LineString path = GEOMETRY.createLineString(new Coordinate[] {new Coordinate(29.9, 31.2),
                new Coordinate(29.91, 31.21), new Coordinate(29.92, 31.22)});
        return new SnapResult(path, 3000, 10, false);
    }

    private record Statement(String method, String sql, List<Object> args) {
    }

    /**
     * Remembers every statement in order and answers the few queries the seeder makes. Everything
     * the seeder looks up is "not there yet" unless a test says otherwise.
     */
    private static class RecordingJdbc extends JdbcTemplate {

        final List<Statement> statements = new ArrayList<>();
        final List<String> existingTitles = new ArrayList<>();
        final List<Long> routeIdsToDelete = new ArrayList<>();
        final List<UUID> users = new ArrayList<>(List.of(AUTHOR_ID));
        private long nextId = 1000;

        @Override
        public int update(String sql, Object... args) {
            record("update", sql, args);
            return 1;
        }

        @Override
        public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) {
            record("query", sql, args);
            return new ArrayList<>();
        }

        /**
         * The no-argument overload the seeder calls (title lookup, author lookup). Spring's version
         * does not delegate to the varargs one, so without this the call reaches the real
         * JdbcTemplate and fails with "No DataSource set".
         */
        @Override
        public <T> List<T> queryForList(String sql, Class<T> elementType) {
            return queryForList(sql, elementType, new Object[0]);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> List<T> queryForList(String sql, Class<T> elementType, Object... args) {
            record("queryForList", sql, args);
            if (elementType == UUID.class) {
                return (List<T>) new ArrayList<>(users);
            }
            if (elementType == String.class) {
                return (List<T>) new ArrayList<>(existingTitles);
            }
            return (List<T>) new ArrayList<>(routeIdsToDelete);
        }

        @Override
        public <T> T queryForObject(String sql, Class<T> requiredType, Object... args) {
            record("queryForObject", sql, args);
            return requiredType.cast(nextId++); // RETURNING id
        }

        private void record(String method, String sql, Object[] args) {
            statements.add(new Statement(method, sql.trim().replaceAll("\\s+", " "), Arrays.asList(args)));
        }

        List<Statement> statementsStartingWith(String prefix) {
            return statements.stream().filter(s -> s.sql().startsWith(prefix)).toList();
        }

        int firstIndexOf(String prefix) {
            for (int i = 0; i < statements.size(); i++) {
                if (statements.get(i).sql().startsWith(prefix)) {
                    return i;
                }
            }
            return -1;
        }
    }
}