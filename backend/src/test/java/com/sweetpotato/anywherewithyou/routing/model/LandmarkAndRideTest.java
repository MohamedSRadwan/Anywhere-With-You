package com.sweetpotato.anywherewithyou.routing.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class LandmarkAndRideTest {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final GeoPoint A = new GeoPoint(31.20, 29.90);
    private static final GeoPoint B = new GeoPoint(31.22, 29.95);

    private static Leg.Ride plainRide() {
        return new Leg.Ride(10L, "Raml - Victoria", "المحطة - فيكتوريا",
                new VehicleInfo("MICROBUS", "Microbus", "ميكروباص", "#F4B400"),
                A, B, 5.0, 20.0, new BigDecimal("7.50"), List.of(A, B));
    }

    @Test
    void landmarkNeedsAtLeastOneName() {
        assertThrows(IllegalArgumentException.class, () -> new Landmark(null, null, "MOSQUE", 1.0));
        assertThrows(IllegalArgumentException.class, () -> new Landmark("  ", "", "MOSQUE", 1.0));
        assertEquals("الكورنيش", new Landmark(null, "الكورنيش", "MOSQUE", 1.0).nameAr());
    }

    @Test
    void landmarkStripsNamesAndTurnsBlankIntoNull() {
        Landmark landmark = new Landmark("  Corniche ", " ", "MOSQUE", 5.0);

        assertEquals("Corniche", landmark.nameEn());
        assertNull(landmark.nameAr());
    }

    @Test
    void landmarkCategoryDefaultsToOther() {
        assertEquals("OTHER", new Landmark("x", null, null, 1.0).category());
        assertEquals("OTHER", new Landmark("x", null, "  ", 1.0).category());
        assertEquals("SCHOOL", new Landmark("x", null, " SCHOOL ", 1.0).category());
    }

    @Test
    void landmarkDistanceMustBeFiniteAndNotNegative() {
        assertThrows(IllegalArgumentException.class, () -> new Landmark("x", null, "MOSQUE", -0.1));
        assertThrows(IllegalArgumentException.class, () -> new Landmark("x", null, "MOSQUE", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Landmark("x", null, "MOSQUE", Double.POSITIVE_INFINITY));
        assertEquals(0.0, new Landmark("x", null, "MOSQUE", 0.0).distanceMeters());
    }

    @Test
    void theTenArgumentConstructorStillWorksAndHasNoExtras() {
        Leg.Ride ride = plainRide();

        assertNull(ride.gestureAssetId());
        assertNull(ride.boardLandmark());
        assertNull(ride.alightLandmark());
    }

    @Test
    void withersReturnACopyAndKeepEveryOtherField() {
        Leg.Ride ride = plainRide();
        Landmark board = new Landmark("Corniche", null, "MOSQUE", 4.0);
        Landmark alight = new Landmark(null, "شارع", "MOSQUE", 9.0);

        Leg.Ride changed = ride.withGestureAssetId(42L).withLandmarks(board, alight);

        assertEquals(42L, changed.gestureAssetId());
        assertEquals(board, changed.boardLandmark());
        assertEquals(alight, changed.alightLandmark());
        assertEquals(ride.revisionId(), changed.revisionId());
        assertEquals(ride.vehicle(), changed.vehicle());
        assertEquals(ride.fare(), changed.fare());
        assertEquals(ride.geometry(), changed.geometry());
        assertNull(ride.gestureAssetId(), "the original is immutable");
    }

    @Test
    void landmarksSurviveSettingTheGestureAfterwards() {
        Landmark board = new Landmark("Corniche", null, "MOSQUE", 4.0);

        Leg.Ride ride = plainRide().withLandmarks(board, null).withGestureAssetId(1L);

        assertEquals(board, ride.boardLandmark());
        assertEquals(1L, ride.gestureAssetId());
    }

    @Test
    void jsonCarriesTheGestureAndLandmarks() throws Exception {
        Leg.Ride ride = plainRide().withGestureAssetId(42L)
                .withLandmarks(new Landmark("Corniche", "الكورنيش", "MOSQUE", 4.5), null);
        Journey journey = new Journey(List.<Leg>of(ride), 25.0, new BigDecimal("7.50"));

        JsonNode leg = JSON.readTree(JSON.writeValueAsString(journey)).get("legs").get(0);

        assertEquals("RIDE", leg.get("type").asText());
        assertEquals(42, leg.get("gestureAssetId").asInt());
        assertEquals("Corniche", leg.get("boardLandmark").get("nameEn").asText());
        assertEquals("الكورنيش", leg.get("boardLandmark").get("nameAr").asText());
        assertEquals("MOSQUE", leg.get("boardLandmark").get("category").asText());
        assertEquals(4.5, leg.get("boardLandmark").get("distanceMeters").asDouble());
        assertTrue(leg.get("alightLandmark").isNull());
    }

    @Test
    void jsonKeepsTheExistingRideFields() throws Exception {
        Journey journey = new Journey(List.<Leg>of(plainRide()), 25.0, new BigDecimal("7.50"));

        JsonNode leg = JSON.readTree(JSON.writeValueAsString(journey)).get("legs").get(0);

        for (String field : List.of("revisionId", "titleEn", "titleAr", "vehicle", "board", "alight",
                "waitMinutes", "minutes", "fare", "geometry")) {
            assertTrue(leg.has(field), "missing " + field);
        }
        assertTrue(leg.get("gestureAssetId").isNull());
        assertFalse(leg.get("geometry").isEmpty());
    }

    @Test
    void landmarkNameOnlyInOneLanguageSerializesTheOtherAsNull() throws Exception {
        JsonNode node = JSON.readTree(JSON.writeValueAsString(new Landmark("Corniche", null, "MOSQUE", 1.0)));

        assertEquals("Corniche", node.get("nameEn").asText());
        assertTrue(node.get("nameAr").isNull());
    }
}
