package com.sweetpotato.anywherewithyou.routing.service;

import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;
import org.junit.jupiter.api.BeforeEach;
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

    private JourneyService service;

    @BeforeEach
    void setUp() {
        service = new JourneyService(planner);
    }

    @Nested
    class CoordinateValidation {

        @ParameterizedTest
        @CsvSource({
                "-90.0, -180.0,  90.0,  180.0",
                " 90.0,  180.0, -90.0, -180.0",
                "  0.0,    0.0,  31.2,   29.9"
        })
        void findJourneys_acceptsExactCoordinateBoundaries(double oLat, double oLon, double dLat, double dLon) {
            GeoPoint origin = new GeoPoint(oLat, oLon);
            GeoPoint destination = new GeoPoint(dLat, dLon);
            when(planner.plan(origin, destination)).thenReturn(List.of());

            List<Journey> result = service.findJourneys(origin, destination);

            assertThat(result).isEmpty();
            verify(planner).plan(origin, destination);
        }

        @ParameterizedTest
        @CsvSource({
                "-90.0001,  29.9, latitude",
                " 90.0001,  29.9, latitude",
                " NaN,      29.9, latitude",
                " Infinity, 29.9, latitude",
                "-Infinity, 29.9, latitude",
                " 31.2,    -180.0001, longitude",
                " 31.2,     180.0001, longitude",
                " 31.2,     NaN,      longitude",
                " 31.2,     Infinity, longitude",
                " 31.2,    -Infinity, longitude"
        })
        void findJourneys_rejectsInvalidOriginWithoutCallingPlanner(double lat, double lon, String expectedField) {
            GeoPoint badOrigin = new GeoPoint(lat, lon);
            GeoPoint validDest = new GeoPoint(31.25, 29.95);

            assertThatThrownBy(() -> service.findJourneys(badOrigin, validDest))
                    .isInstanceOf(InvalidJourneyRequestException.class)
                    .hasMessageContaining("origin")
                    .hasMessageContaining(expectedField);

            verifyNoInteractions(planner);
        }

        @ParameterizedTest
        @CsvSource({
                "-90.0001,  29.9, latitude",
                " 90.0001,  29.9, latitude",
                " NaN,      29.9, latitude",
                " 31.2,    -180.0001, longitude",
                " 31.2,     180.0001, longitude",
                " 31.2,     NaN,      longitude"
        })
        void findJourneys_rejectsInvalidDestinationWithoutCallingPlanner(double lat, double lon, String expectedField) {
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

            assertThat(result)
                    .hasSize(10)
                    .containsExactlyElementsOf(fifteenJourneys.subList(0, 10));
        }

        private List<Journey> createJourneys(int count) {
            return IntStream.range(0, count)
                    .mapToObj(i -> new Journey(List.of(), 10.0 + i, BigDecimal.ONE))
                    .toList();
        }
    }

    @Nested
    class Filtering {

        private final GeoPoint origin = new GeoPoint(31.20, 29.91);
        private final GeoPoint mid = new GeoPoint(31.22, 29.93);
        private final GeoPoint destination = new GeoPoint(31.25, 29.95);

        private final VehicleInfo bus = new VehicleInfo("BUS", "Bus", "أتوبيس", "#4285F4");
        private final VehicleInfo microbus = new VehicleInfo("MICROBUS", "Microbus", "مشروع", "#F4B400");
        private final VehicleInfo minivan = new VehicleInfo("MINIVAN", "Minivan", "تونايه", "#0F9D58");

        private Leg.Ride ride(VehicleInfo vehicle, BigDecimal fare) {
            return new Leg.Ride(1L, "Route", "مسار", vehicle, origin, destination, 2.0, 10.0, fare, List.of(origin, destination));
        }

        private Leg.Walk walk() {
            return new Leg.Walk(origin, mid, 3.0);
        }

        @Test
        void findJourneys_filtersBySingleVehicleType() {
            Journey busOnly = new Journey(List.of(walk(), ride(bus, new BigDecimal("5"))), 15.0, new BigDecimal("5"));
            Journey microbusOnly = new Journey(List.of(ride(microbus, new BigDecimal("6"))), 12.0, new BigDecimal("6"));
            Journey mixed = new Journey(List.of(ride(bus, new BigDecimal("5")), ride(microbus, new BigDecimal("6"))), 25.0, new BigDecimal("11"));
            when(planner.plan(origin, destination)).thenReturn(List.of(busOnly, microbusOnly, mixed));

            List<Journey> result = service.findJourneys(origin, destination, List.of("bus"), null);

            assertThat(result).containsExactly(busOnly);
        }

        @Test
        void findJourneys_filtersByMultipleVehicleTypes() {
            Journey busOnly = new Journey(List.of(ride(bus, new BigDecimal("5"))), 15.0, new BigDecimal("5"));
            Journey mixedAllowed = new Journey(List.of(ride(bus, new BigDecimal("5")), ride(microbus, new BigDecimal("6"))), 25.0, new BigDecimal("11"));
            Journey mixedDisallowed = new Journey(List.of(ride(bus, new BigDecimal("5")), ride(minivan, new BigDecimal("7"))), 20.0, new BigDecimal("12"));
            when(planner.plan(origin, destination)).thenReturn(List.of(busOnly, mixedAllowed, mixedDisallowed));

            List<Journey> result = service.findJourneys(origin, destination, List.of("BUS", "MICROBUS"), null);

            assertThat(result).containsExactly(busOnly, mixedAllowed);
        }

        @Test
        void findJourneys_filtersByMaxFareAndExcludesUnknownFare() {
            Journey cheap = new Journey(List.of(ride(bus, new BigDecimal("5"))), 15.0, new BigDecimal("5"));
            Journey exact = new Journey(List.of(ride(microbus, new BigDecimal("10.00"))), 12.0, new BigDecimal("10.00"));
            Journey expensive = new Journey(List.of(ride(minivan, new BigDecimal("15"))), 10.0, new BigDecimal("15"));
            Journey unknownFare = new Journey(List.of(ride(bus, null)), 14.0, null);
            when(planner.plan(origin, destination)).thenReturn(List.of(cheap, exact, expensive, unknownFare));

            List<Journey> result = service.findJourneys(origin, destination, null, new BigDecimal("10"));

            assertThat(result).containsExactly(cheap, exact);
        }

        @Test
        void findJourneys_appliesVehicleTypeAndMaxFareTogether() {
            Journey busCheap = new Journey(List.of(ride(bus, new BigDecimal("5"))), 15.0, new BigDecimal("5"));
            Journey busExpensive = new Journey(List.of(ride(bus, new BigDecimal("12"))), 12.0, new BigDecimal("12"));
            Journey microbusCheap = new Journey(List.of(ride(microbus, new BigDecimal("6"))), 10.0, new BigDecimal("6"));
            when(planner.plan(origin, destination)).thenReturn(List.of(busCheap, busExpensive, microbusCheap));

            List<Journey> result = service.findJourneys(origin, destination, List.of("BUS"), new BigDecimal("10"));

            assertThat(result).containsExactly(busCheap);
        }

        @Test
        void findJourneys_restoresAllWhenFiltersEmptyOrNull() {
            Journey j1 = new Journey(List.of(ride(bus, new BigDecimal("5"))), 15.0, new BigDecimal("5"));
            Journey j2 = new Journey(List.of(ride(microbus, new BigDecimal("12"))), 12.0, new BigDecimal("12"));
            when(planner.plan(origin, destination)).thenReturn(List.of(j1, j2));

            List<Journey> result = service.findJourneys(origin, destination, List.of(), null);

            assertThat(result).containsExactly(j1, j2);
        }

        @Test
        void findJourneys_rejectsNegativeMaxFare() {
            assertThatThrownBy(() -> service.findJourneys(origin, destination, null, new BigDecimal("-1")))
                    .isInstanceOf(InvalidJourneyRequestException.class)
                    .hasMessageContaining("maxFare");

            verifyNoInteractions(planner);
        }
    }
}