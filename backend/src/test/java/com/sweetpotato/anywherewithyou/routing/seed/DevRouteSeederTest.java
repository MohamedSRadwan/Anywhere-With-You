//package com.sweetpotato.anywherewithyou.routing.seed;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyList;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.atLeastOnce;
//import static org.mockito.Mockito.doAnswer;
//import static org.mockito.Mockito.lenient;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.util.List;
//import java.util.UUID;
//import java.util.function.Consumer;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.locationtech.jts.geom.Coordinate;
//import org.locationtech.jts.geom.GeometryFactory;
//import org.locationtech.jts.geom.LineString;
//import org.locationtech.jts.geom.PrecisionModel;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.transaction.TransactionStatus;
//import org.springframework.transaction.support.TransactionTemplate;
//import com.sweetpotato.anywherewithyou.route.dto.LatLngDto;
//import com.sweetpotato.anywherewithyou.route.dto.SnapResult;
//import com.sweetpotato.anywherewithyou.route.exception.RoadSnappingUnavailableException;
//import com.sweetpotato.anywherewithyou.route.service.RoadSnappingService;
//import com.sweetpotato.anywherewithyou.routing.model.Route;
//import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
//import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
//import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
//import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
//import com.sweetpotato.anywherewithyou.routing.repository.VehicleTypeRepository;
//import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedRoute;
//
//@ExtendWith(MockitoExtension.class)
//class DevRouteSeederTest {
//
//	private static final UUID AUTHOR_ID = UUID.randomUUID();
//	private static final GeometryFactory GEOMETRY = new GeometryFactory(new PrecisionModel(), 4326);
//
//	@Mock
//	private RouteRepository routeRepository;
//	@Mock
//	private RouteRevisionRepository revisionRepository;
//	@Mock
//	private VehicleTypeRepository vehicleTypeRepository;
//	@Mock
//	private JdbcTemplate jdbc;
//	@Mock
//	private TransactionTemplate transaction;
//	@Mock
//	private RoadSnappingService roadSnappingService;
//
//	private DevRouteSeeder seeder;
//
//	@BeforeEach
//	void setUp() {
//		seeder = new DevRouteSeeder(routeRepository, revisionRepository, vehicleTypeRepository, jdbc, transaction,
//				roadSnappingService, AUTHOR_ID.toString());
//
//		doAnswer(invocation -> {
//			Consumer<TransactionStatus> action = invocation.getArgument(0);
//			action.accept(mock(TransactionStatus.class));
//			return null;
//		}).when(transaction).executeWithoutResult(any());
//		lenient().when(jdbc.queryForList(anyString(), eq(String.class))).thenReturn(List.of());
//		when(vehicleTypeRepository.findAll()).thenReturn(List.of(
//				vehicleType("MICROBUS"), vehicleType("MINIVAN"), vehicleType("BUS")));
//		when(routeRepository.save(any(Route.class))).thenAnswer(invocation -> invocation.getArgument(0));
//		when(revisionRepository.save(any(RouteRevision.class))).thenAnswer(invocation -> invocation.getArgument(0));
//		when(roadSnappingService.snapToRoads(anyList())).thenReturn(snappedPath());
//	}
//
//	@Test
//	void snapsPlaceRoutesAndLeavesSyntheticFixturesUnchanged() {
//		seeder.run(mock(ApplicationArguments.class));
//
//		ArgumentCaptor<RouteRevision> revisions = ArgumentCaptor.forClass(RouteRevision.class);
//		verify(revisionRepository, atLeastOnce()).save(revisions.capture());
//		List<RouteRevision> saved = revisions.getAllValues();
//
//		assertThat(saved).hasSize(SeedRoutes.all().size());
//		assertThat(saved.stream().filter(revision -> !revision.getTitleEn().startsWith(SeedRoutes.TEST_PREFIX)))
//				.allSatisfy(revision -> assertThat(revision.getPath().getNumPoints()).isEqualTo(3));
//		assertThat(saved.stream().filter(revision -> revision.getTitleEn().startsWith(SeedRoutes.TEST_PREFIX)))
//				.allSatisfy(revision -> assertThat(revision.getPath().getNumPoints()).isEqualTo(2));
//		ArgumentCaptor<List<LatLngDto>> requests = ArgumentCaptor.forClass(List.class);
//		verify(roadSnappingService, org.mockito.Mockito.times(12)).snapToRoads(requests.capture());
//		assertThat(requests.getAllValues())
//				.allSatisfy(points -> assertThat(points).doesNotContain(
//						new LatLngDto(SeedRoutes.TEST_A0[0], SeedRoutes.TEST_A0[1])));
//	}
//
//	@Test
//	void doesNotInsertPlaceRoutesWhenOrsIsUnavailable() {
//		when(roadSnappingService.snapToRoads(anyList()))
//				.thenThrow(new RoadSnappingUnavailableException("Road snapping is unavailable"));
//
//		seeder.run(mock(ApplicationArguments.class));
//
//		ArgumentCaptor<RouteRevision> revisions = ArgumentCaptor.forClass(RouteRevision.class);
//		verify(revisionRepository, atLeastOnce()).save(revisions.capture());
//		assertThat(revisions.getAllValues())
//				.allSatisfy(revision -> assertThat(revision.getTitleEn()).startsWith(SeedRoutes.TEST_PREFIX));
//	}
//
//	@Test
//	void refreshesExistingPlaceSeedGeometryWhileItIsStillMarkedStraight() {
//		SeedRoute seed = SeedRoutes.all().getFirst();
//		Route route = Route.builder().contributorId(AUTHOR_ID).build();
//		RouteRevision legacyRevision = RouteRevision.builder()
//				.route(route)
//				.id(1L)
//				.revision(1)
//				.authorId(AUTHOR_ID)
//				.titleEn(seed.titleEn())
//				.descriptionEn(seed.descriptionEn().replace("Path snapped to the road network with OpenRouteService",
//						SeedRoutes.LEGACY_STRAIGHT_PATH_MARKER))
//				.path(lineString())
//				.build();
//		route.setCurrentRevision(legacyRevision);
//		when(jdbc.queryForList(anyString(), eq(String.class))).thenReturn(List.of(seed.titleEn()));
//		when(revisionRepository.findByTitleEnAndDescriptionEnContaining(seed.titleEn(),
//				SeedRoutes.LEGACY_STRAIGHT_PATH_MARKER)).thenReturn(List.of(legacyRevision));
//
//		seeder.run(mock(ApplicationArguments.class));
//
//		assertThat(legacyRevision.getPath().getNumPoints()).isEqualTo(3);
//		assertThat(legacyRevision.getDescriptionEn()).doesNotContain(SeedRoutes.LEGACY_STRAIGHT_PATH_MARKER);
//	}
//
//	private static VehicleType vehicleType(String code) {
//		return VehicleType.builder().code(code).build();
//	}
//
//	private static SnapResult snappedPath() {
//		LineString path = GEOMETRY.createLineString(new Coordinate[] {
//				new Coordinate(29.9, 31.2),
//				new Coordinate(29.91, 31.21),
//				new Coordinate(29.92, 31.22)
//		});
//		return new SnapResult(path, 3000, 10, false);
//	}
//
//	private static LineString lineString() {
//		return GEOMETRY.createLineString(new Coordinate[] {
//				new Coordinate(29.9, 31.2),
//				new Coordinate(29.91, 31.21)
//		});
//	}
//}
