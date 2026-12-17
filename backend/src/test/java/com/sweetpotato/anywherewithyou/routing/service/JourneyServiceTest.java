package com.sweetpotato.anywherewithyou.routing.service;

import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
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
}