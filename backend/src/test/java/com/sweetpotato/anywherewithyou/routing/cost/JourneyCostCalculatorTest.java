package com.sweetpotato.anywherewithyou.routing.cost;

import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;
import com.sweetpotato.anywherewithyou.routing.repository.DirectJourneyCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JourneyCostCalculatorTest {

    private JourneyCostCalculator calculator;

    @BeforeEach
    void setUp() {
        // radiusMeters = 500, waitMinutes = 5, walkMetersPerMinute = 80, detourFactor = 1.3
        CostProperties properties = new CostProperties(500, 5, 80, 1.3);
        calculator = new JourneyCostCalculator(properties);
    }

    @Nested
    class DistanceAndDurationMath {

        @Test
        void walkMinutes_zeroMeters_returnsZero() {
            assertThat(calculator.walkMinutes(0.0)).isZero();
        }

        @Test
        void walkMinutes_appliesDetourFactorAndWalkingSpeed() {
            // 200m * 1.3 / 80 = 3.25 minutes
            assertThat(calculator.walkMinutes(200.0)).isCloseTo(3.25, within(1e-6));
        }

        @Test
        void rideMinutes_fullRoute_returnsFullDuration() {
            assertThat(calculator.rideMinutes(0.0, 1.0, 45)).isCloseTo(45.0, within(1e-6));
        }

        @Test
        void rideMinutes_partialRoute_scalesLinearlyByFraction() {
            // (0.75 - 0.25) * 40 = 20.0 minutes
            assertThat(calculator.rideMinutes(0.25, 0.75, 40)).isCloseTo(20.0, within(1e-6));
        }

        @Test
        void rideMinutes_identicalBoardAndAlightFractions_returnsZero() {
            assertThat(calculator.rideMinutes(0.4, 0.4, 40)).isZero();
        }
    }

    @Nested
    class ToJourneyMapping {

        private final GeoPoint origin = new GeoPoint(31.2000, 29.9100);
        private final GeoPoint destination = new GeoPoint(31.2500, 29.9500);

        @Test
        void toJourney_whenDurationIsNull_returnsEmpty() {
            DirectJourneyCandidate candidate = mock(DirectJourneyCandidate.class);
            when(candidate.getDurationMin()).thenReturn(null);

            assertThat(calculator.toJourney(origin, destination, candidate)).isEmpty();
        }

        @Test
        void toJourney_validCandidate_mapsAllLegsAndAggregatesTotalMinutes() {
            DirectJourneyCandidate c = baseValidCandidate();

            Optional<Journey> result = calculator.toJourney(origin, destination, c);

            assertThat(result).isPresent();
            Journey journey = result.get();

            // 3.25 (walk to board) + 5.0 (wait) + 20.0 (ride) + 6.50 (walk from alight) = 34.75
            assertThat(journey.totalMinutes()).isCloseTo(34.75, within(1e-6));
            assertThat(journey.totalFare()).isEqualByComparingTo("5.50");
            assertThat(journey.legs()).hasSize(3);

            GeoPoint expectedBoard = new GeoPoint(31.2010, 29.9110);
            GeoPoint expectedAlight = new GeoPoint(31.2490, 29.9490);

            assertThat(journey.legs().get(0)).isEqualTo(new Leg.Walk(origin, expectedBoard, 3.25));

            assertThat(journey.legs().get(1)).isInstanceOfSatisfying(Leg.Ride.class, ride -> {
                assertThat(ride.revisionId()).isEqualTo(42L);
                assertThat(ride.titleEn()).isEqualTo("Corniche Microbus");
                assertThat(ride.titleAr()).isEqualTo("ميكروباص الكورنيش");
                assertThat(ride.vehicle()).isEqualTo(
                        new VehicleInfo("MICROBUS", "Microbus", "ميكروباص", "#FF5733")
                );
                assertThat(ride.board()).isEqualTo(expectedBoard);
                assertThat(ride.alight()).isEqualTo(expectedAlight);
                assertThat(ride.waitMinutes()).isCloseTo(5.0, within(1e-6));
                assertThat(ride.minutes()).isCloseTo(20.0, within(1e-6));
                assertThat(ride.fare()).isEqualByComparingTo("5.50");
                assertThat(ride.geometry()).containsExactly(expectedBoard, expectedAlight);
            });

            assertThat(journey.legs().get(2)).isEqualTo(new Leg.Walk(expectedAlight, destination, 6.50));
        }

        @Test
        void toJourney_nullFareAndNullGeometry_preservesNullFareAndEmptyGeometry() {
            DirectJourneyCandidate c = baseValidCandidate();
            when(c.getFare()).thenReturn(null);
            when(c.getRideGeometry()).thenReturn(null);

            Journey journey = calculator.toJourney(origin, destination, c).orElseThrow();

            assertThat(journey.totalFare()).isNull();
            assertThat(journey.legs().get(1)).isInstanceOfSatisfying(Leg.Ride.class, ride -> {
                assertThat(ride.fare()).isNull();
                assertThat(ride.geometry()).isEmpty();
            });
        }

        @Test
        void toJourney_zeroWalkingDistances_createsZeroMinuteWalkLegs() {
            DirectJourneyCandidate c = baseValidCandidate();
            when(c.getWalkToBoardMeters()).thenReturn(0.0);
            when(c.getWalkFromAlightMeters()).thenReturn(0.0);

            Journey journey = calculator.toJourney(origin, destination, c).orElseThrow();

            // 0.0 + 5.0 (wait) + 20.0 (ride) + 0.0 = 25.0
            assertThat(journey.totalMinutes()).isCloseTo(25.0, within(1e-6));
            assertThat(((Leg.Walk) journey.legs().get(0)).minutes()).isZero();
            assertThat(((Leg.Walk) journey.legs().get(2)).minutes()).isZero();
        }

        private DirectJourneyCandidate baseValidCandidate() {
            DirectJourneyCandidate c = mock(DirectJourneyCandidate.class);
            when(c.getRevisionId()).thenReturn(42L);
            when(c.getTitleEn()).thenReturn("Corniche Microbus");
            when(c.getTitleAr()).thenReturn("ميكروباص الكورنيش");
            when(c.getVehicleCode()).thenReturn("MICROBUS");
            when(c.getVehicleNameEn()).thenReturn("Microbus");
            when(c.getVehicleNameAr()).thenReturn("ميكروباص");
            when(c.getVehicleColor()).thenReturn("#FF5733");
            when(c.getFare()).thenReturn(new BigDecimal("5.50"));
            when(c.getDurationMin()).thenReturn(40);
            when(c.getBoardFraction()).thenReturn(0.25);
            when(c.getAlightFraction()).thenReturn(0.75);
            when(c.getBoardLat()).thenReturn(31.2010);
            when(c.getBoardLon()).thenReturn(29.9110);
            when(c.getAlightLat()).thenReturn(31.2490);
            when(c.getAlightLon()).thenReturn(29.9490);
            when(c.getWalkToBoardMeters()).thenReturn(200.0);
            when(c.getWalkFromAlightMeters()).thenReturn(400.0);
            when(c.getRideGeometry()).thenReturn("""
                    {"type":"LineString","coordinates":[[29.9110,31.2010],[29.9490,31.2490]]}
                    """);
            return c;
        }
    }
}