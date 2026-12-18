package com.sweetpotato.anywherewithyou.routing.service;

import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.mapper.GestureMapper;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;
import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JourneyServiceTest {

    @Mock
    private JourneyPlanner planner;

    @Mock
    private RouteRevisionRepository routeRevisionRepository;

    @Mock
    private GestureMapper gestureMapper;

    @InjectMocks
    private JourneyService service;

    @Nested
    class GestureEnrichment {

        private final GeoPoint origin = new GeoPoint(31.20, 29.91);
        private final GeoPoint destination = new GeoPoint(31.25, 29.95);

        @Test
        void findJourneys_attachesEachGestureToItsMatchingRide() {
            Gesture firstGesture = Gesture.builder().id(101L).build();
            Gesture secondGesture = Gesture.builder().id(202L).build();
            GestureDTO firstDto = new GestureDTO(101L,
                    "https://example.test/1.jpg", "image/jpeg", 100L);
            GestureDTO secondDto = new GestureDTO(202L,
                    "https://example.test/2.jpg", "image/jpeg", 200L);
            Journey journey = new Journey(List.of(ride(11L), ride(22L)), 30.0,
                    BigDecimal.TEN);
            when(planner.plan(origin, destination))
                    .thenReturn(List.of(journey));
            when(routeRevisionRepository.findByIdIn(List.of(11L, 22L)))
                    .thenReturn(List.of(
                            RouteRevision.builder().id(11L)
                                    .gesture(firstGesture).build(),
                            RouteRevision.builder().id(22L)
                                    .gesture(secondGesture).build()));
            when(gestureMapper.toDto(firstGesture, false)).thenReturn(firstDto);
            when(gestureMapper.toDto(secondGesture, false))
                    .thenReturn(secondDto);

            List<Journey> result = service.findJourneys(origin, destination);

            assertThat(result.getFirst().legs())
                    .extracting(leg -> ((Leg.Ride) leg).gesture())
                    .containsExactly(firstDto, secondDto);
        }

        @Test
        void findJourneys_omitsRemovedAndMissingGestures() {
            Gesture removedGesture = Gesture.builder().id(303L)
                    .removedAt(java.time.Instant.now()).build();
            Journey journey = new Journey(List.of(ride(33L), ride(44L)), 20.0,
                    BigDecimal.ONE);
            when(planner.plan(origin, destination))
                    .thenReturn(List.of(journey));
            when(routeRevisionRepository.findByIdIn(List.of(33L, 44L)))
                    .thenReturn(List.of(RouteRevision.builder().id(33L)
                            .gesture(removedGesture).build()));

            List<Journey> result = service.findJourneys(origin, destination);

            assertThat(result.getFirst().legs())
                    .extracting(leg -> ((Leg.Ride) leg).gesture())
                    .containsExactly(null, null);
            verifyNoInteractions(gestureMapper);
        }

        @Test
        void findJourneys_skipsGestureLookupWhenThereAreNoRides() {
            when(planner.plan(origin, destination)).thenReturn(
                    List.of(new Journey(List.of(), 0.0, BigDecimal.ZERO)));

            service.findJourneys(origin, destination);

            verifyNoInteractions(routeRevisionRepository, gestureMapper);
        }

        private Leg.Ride ride(long revisionId) {
            GeoPoint board = new GeoPoint(31.21, 29.92);
            GeoPoint alight = new GeoPoint(31.24, 29.94);
            return new Leg.Ride(revisionId, "Route", null, VehicleType.BUS,
                    board, alight, 2.0, 10.0, BigDecimal.ONE,
                    List.of(board, alight));
        }
    }

    @Nested
    class CoordinateValidation {

        @ParameterizedTest
        @CsvSource({"-90.0, -180.0,  90.0,  180.0",
                " 90.0,  180.0, -90.0, -180.0", "  0.0,    0.0,  31.2,   29.9"})
        void findJourneys_acceptsExactCoordinateBoundaries(double oLat,
                double oLon, double dLat, double dLon) {
            GeoPoint origin = new GeoPoint(oLat, oLon);
            GeoPoint destination = new GeoPoint(dLat, dLon);
            when(planner.plan(origin, destination)).thenReturn(List.of());

            List<Journey> result = service.findJourneys(origin, destination);

            assertThat(result).isEmpty();
            verify(planner).plan(origin, destination);
        }

        @ParameterizedTest
        @CsvSource({"-90.0001,  29.9, latitude", " 90.0001,  29.9, latitude",
                " NaN,      29.9, latitude", " Infinity, 29.9, latitude",
                "-Infinity, 29.9, latitude", " 31.2,    -180.0001, longitude",
                " 31.2,     180.0001, longitude",
                " 31.2,     NaN,      longitude",
                " 31.2,     Infinity, longitude",
                " 31.2,    -Infinity, longitude"})
        void findJourneys_rejectsInvalidOriginWithoutCallingPlanner(double lat,
                double lon, String expectedField) {
            GeoPoint badOrigin = new GeoPoint(lat, lon);
            GeoPoint validDest = new GeoPoint(31.25, 29.95);

            assertThatThrownBy(() -> service.findJourneys(badOrigin, validDest))
                    .isInstanceOf(InvalidJourneyRequestException.class)
                    .hasMessageContaining("origin")
                    .hasMessageContaining(expectedField);

            verifyNoInteractions(planner);
        }

        @ParameterizedTest
        @CsvSource({"-90.0001,  29.9, latitude", " 90.0001,  29.9, latitude",
                " NaN,      29.9, latitude", " 31.2,    -180.0001, longitude",
                " 31.2,     180.0001, longitude",
                " 31.2,     NaN,      longitude"})
        void findJourneys_rejectsInvalidDestinationWithoutCallingPlanner(
                double lat, double lon, String expectedField) {
            GeoPoint validOrigin = new GeoPoint(31.20, 29.91);
            GeoPoint badDest = new GeoPoint(lat, lon);

            assertThatThrownBy(() -> service.findJourneys(validOrigin, badDest))
                    .isInstanceOf(InvalidJourneyRequestException.class)
                    .hasMessageContaining("destination")
                    .hasMessageContaining(expectedField);

            verifyNoInteractions(planner);
        }
    }

    @Nested
    class ResultLimiting {

        private final GeoPoint origin = new GeoPoint(31.20, 29.91);
        private final GeoPoint destination = new GeoPoint(31.25, 29.95);

        @Test
        void findJourneys_returnsAllWhenAtMostTen() {
            List<Journey> tenJourneys = createJourneys(10);
            when(planner.plan(origin, destination)).thenReturn(tenJourneys);

            List<Journey> result = service.findJourneys(origin, destination);

            assertThat(result).containsExactlyElementsOf(tenJourneys);
        }

        @Test
        void findJourneys_capsAtFirstTenPreservingPlannerOrder() {
            List<Journey> fifteenJourneys = createJourneys(15);
            when(planner.plan(origin, destination)).thenReturn(fifteenJourneys);

            List<Journey> result = service.findJourneys(origin, destination);

            assertThat(result).hasSize(10)
                    .containsExactlyElementsOf(fifteenJourneys.subList(0, 10));
        }

        private List<Journey> createJourneys(int count) {
            return IntStream.range(0, count).mapToObj(
                    i -> new Journey(List.of(), 10.0 + i, BigDecimal.ONE))
                    .toList();
        }
    }
}
