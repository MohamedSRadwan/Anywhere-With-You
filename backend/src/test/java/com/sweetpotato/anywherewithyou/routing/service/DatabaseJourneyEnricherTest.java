package com.sweetpotato.anywherewithyou.routing.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.landmark.LandmarkService;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Landmark;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;
import com.sweetpotato.anywherewithyou.routing.repository.RouteGestureRepository;

class DatabaseJourneyEnricherTest {

    private static final GeoPoint ORIGIN = new GeoPoint(31.20, 29.90);
    private static final GeoPoint STOP_A = new GeoPoint(31.21, 29.91);
    private static final GeoPoint STOP_B = new GeoPoint(31.22, 29.93);
    private static final GeoPoint STOP_C = new GeoPoint(31.23, 29.95);
    private static final GeoPoint DESTINATION = new GeoPoint(31.24, 29.96);
    private static final VehicleInfo MICROBUS = new VehicleInfo("MICROBUS", "Microbus", "ميكروباص", "#F4B400");

    private static Leg.Ride ride(long revisionId, GeoPoint board, GeoPoint alight) {
        return new Leg.Ride(revisionId, "Line " + revisionId, null, MICROBUS, board, alight, 5.0, 10.0,
                new BigDecimal("7.50"), List.of(board, alight));
    }

    private static Journey direct(Leg.Ride ride) {
        return new Journey(List.of(new Leg.Walk(ORIGIN, ride.board(), 2.0), ride,
                new Leg.Walk(ride.alight(), DESTINATION, 3.0)), 20.0, ride.fare());
    }

    /** Looks up from a fixed table and records what it was asked. */
    private static final class FakeLandmarks extends LandmarkService {
        final Map<GeoPoint, Landmark> known = new HashMap<>();
        final List<Collection<GeoPoint>> asked = new ArrayList<>();
        RuntimeException failure;

        FakeLandmarks() {
            super(null, 100);
        }

        @Override
        public Map<GeoPoint, Landmark> nearestAll(Collection<GeoPoint> points) {
            asked.add(points);
            if (failure != null) {
                throw failure;
            }
            Map<GeoPoint, Landmark> found = new HashMap<>();
            points.forEach(p -> {
                if (known.containsKey(p)) {
                    found.put(p, known.get(p));
                }
            });
            return found;
        }
    }

    private static final class FakeGestures extends RouteGestureRepository {
        final Map<Long, Long> known = new HashMap<>();
        final List<Collection<Long>> asked = new ArrayList<>();

        FakeGestures() {
            super(null);
        }

        @Override
        public Map<Long, Long> findGestureAssetIds(Collection<Long> revisionIds) {
            asked.add(revisionIds);
            Map<Long, Long> found = new HashMap<>();
            revisionIds.forEach(id -> {
                if (known.containsKey(id)) {
                    found.put(id, known.get(id));
                }
            });
            return found;
        }
    }

    private final FakeLandmarks landmarks = new FakeLandmarks();
    private final FakeGestures gestures = new FakeGestures();
    private final DatabaseJourneyEnricher enricher = new DatabaseJourneyEnricher(landmarks, gestures);

    @Test
    void addsTheGestureAndBothLandmarksToARide() {
        landmarks.known.put(STOP_A, new Landmark("Corniche", "الكورنيش", "MOSQUE", 12.0));
        landmarks.known.put(STOP_B, new Landmark("Abu Qir Road", null, "MOSQUE", 30.0));
        gestures.known.put(10L, 77L);

        Journey enriched = enricher.enrich(List.of(direct(ride(10, STOP_A, STOP_B)))).getFirst();

        Leg.Ride ride = (Leg.Ride) enriched.legs().get(1);
        assertEquals(77L, ride.gestureAssetId());
        assertEquals("Corniche", ride.boardLandmark().nameEn());
        assertEquals("Abu Qir Road", ride.alightLandmark().nameEn());
    }

    @Test
    void leavesTheRestOfTheJourneyUntouched() {
        landmarks.known.put(STOP_A, new Landmark("Corniche", null, "MOSQUE", 12.0));
        Journey original = direct(ride(10, STOP_A, STOP_B));

        Journey enriched = enricher.enrich(List.of(original)).getFirst();

        assertEquals(original.totalMinutes(), enriched.totalMinutes());
        assertEquals(original.totalFare(), enriched.totalFare());
        assertEquals(3, enriched.legs().size());
        assertEquals(original.legs().get(0), enriched.legs().get(0));
        assertEquals(original.legs().get(2), enriched.legs().get(2));
        Leg.Ride before = (Leg.Ride) original.legs().get(1);
        Leg.Ride after = (Leg.Ride) enriched.legs().get(1);
        assertEquals(before.revisionId(), after.revisionId());
        assertEquals(before.minutes(), after.minutes());
        assertEquals(before.fare(), after.fare());
        assertEquals(before.geometry(), after.geometry());
    }

    @Test
    void rideWithNoGestureOrLandmarkKeepsNulls() {
        Leg.Ride ride = (Leg.Ride) enricher.enrich(List.of(direct(ride(10, STOP_A, STOP_B)))).getFirst().legs().get(1);

        assertNull(ride.gestureAssetId());
        assertNull(ride.boardLandmark());
        assertNull(ride.alightLandmark());
    }

    @Test
    void aMissingBoardLandmarkDoesNotDropTheAlightOne() {
        landmarks.known.put(STOP_B, new Landmark("Abu Qir Road", null, "MOSQUE", 30.0));

        Leg.Ride ride = (Leg.Ride) enricher.enrich(List.of(direct(ride(10, STOP_A, STOP_B)))).getFirst().legs().get(1);

        assertNull(ride.boardLandmark());
        assertEquals("Abu Qir Road", ride.alightLandmark().nameEn());
    }

    @Test
    void enrichesEveryRideOfATransferJourney() {
        landmarks.known.put(STOP_A, new Landmark("A", null, "MOSQUE", 1.0));
        landmarks.known.put(STOP_B, new Landmark("B", null, "MOSQUE", 1.0));
        landmarks.known.put(STOP_C, new Landmark("C", null, "MOSQUE", 1.0));
        gestures.known.put(10L, 1L);
        gestures.known.put(11L, 2L);
        Journey transfer = new Journey(List.of(
                new Leg.Walk(ORIGIN, STOP_A, 1.0), ride(10, STOP_A, STOP_B),
                new Leg.Walk(STOP_B, STOP_B, 0.0), ride(11, STOP_B, STOP_C),
                new Leg.Walk(STOP_C, DESTINATION, 1.0)), 30.0, new BigDecimal("15.00"));

        Journey enriched = enricher.enrich(List.of(transfer)).getFirst();

        Leg.Ride first = (Leg.Ride) enriched.legs().get(1);
        Leg.Ride second = (Leg.Ride) enriched.legs().get(3);
        assertEquals(1L, first.gestureAssetId());
        assertEquals("A", first.boardLandmark().nameEn());
        assertEquals("B", first.alightLandmark().nameEn());
        assertEquals(2L, second.gestureAssetId());
        assertEquals("B", second.boardLandmark().nameEn());
        assertEquals("C", second.alightLandmark().nameEn());
    }

    @Test
    void looksUpEachDistinctPointAndRevisionOnceAcrossAlternatives() {
        List<Journey> alternatives = List.of(
                direct(ride(10, STOP_A, STOP_B)),
                direct(ride(11, STOP_A, STOP_B)),
                direct(ride(10, STOP_A, STOP_C)));

        enricher.enrich(alternatives);

        assertEquals(1, landmarks.asked.size());
        assertEquals(3, landmarks.asked.getFirst().size()); // A, B, C
        assertEquals(1, gestures.asked.size());
        assertEquals(2, gestures.asked.getFirst().size()); // 10, 11
    }

    @Test
    void keepsTheOrderOfTheJourneys() {
        landmarks.known.put(STOP_B, new Landmark("B", null, "MOSQUE", 1.0));
        List<Journey> alternatives = List.of(direct(ride(10, STOP_A, STOP_B)), direct(ride(11, STOP_A, STOP_C)));

        List<Journey> enriched = enricher.enrich(alternatives);

        assertEquals(10L, ((Leg.Ride) enriched.get(0).legs().get(1)).revisionId());
        assertEquals(11L, ((Leg.Ride) enriched.get(1).legs().get(1)).revisionId());
    }

    @Test
    void doesNotLookUpAnythingForAWalkOnlyJourney() {
        Journey walkOnly = new Journey(List.of(new Leg.Walk(ORIGIN, DESTINATION, 12.0)), 12.0, BigDecimal.ZERO);
        List<Journey> journeys = List.of(walkOnly);

        assertSame(journeys, enricher.enrich(journeys));
        assertEquals(0, landmarks.asked.size());
        assertEquals(0, gestures.asked.size());
    }

    @Test
    void noJourneysIsNotAnError() {
        List<Journey> none = List.of();

        assertSame(none, enricher.enrich(none));
    }

    @Test
    void aFailedLookupReturnsTheJourneysAsPlanned() {
        landmarks.failure = new IllegalStateException("database down");
        List<Journey> journeys = List.of(direct(ride(10, STOP_A, STOP_B)));

        assertSame(journeys, enricher.enrich(journeys));
    }

    @Test
    void theNoneEnricherLeavesJourneysAsTheyAre() {
        List<Journey> journeys = List.of(direct(ride(10, STOP_A, STOP_B)));

        assertSame(journeys, JourneyEnricher.NONE.enrich(journeys));
    }
}
