package com.sweetpotato.anywherewithyou.routing.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JourneyJsonTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void legsCarryATypeDiscriminatorAndStableFieldNames() throws Exception {
        GeoPoint a = new GeoPoint(31.2, 29.9);
        GeoPoint b = new GeoPoint(31.3, 30.0);
        Journey journey = new Journey(List.of(
                new Leg.Walk(a, a, 1.0),
                new Leg.Ride(7L, "en", "ar", new VehicleInfo("BUS", "Bus", "أتوبيس", "#4285F4"),
                        a, b, 5.0, 10.0, null, List.of(a, b))),
                16.0, null);

        JsonNode json = mapper.readTree(mapper.writeValueAsString(journey));

        assertThat(json.get("totalMinutes").asDouble()).isEqualTo(16.0);
        assertThat(json.get("totalFare").isNull()).isTrue();

        JsonNode walk = json.get("legs").get(0);
        assertThat(walk.get("type").asText()).isEqualTo("WALK");
        assertThat(walk.fieldNames()).toIterable()
                .containsExactlyInAnyOrder("type", "from", "to", "minutes", "geometry");
        assertThat(walk.get("geometry")).hasSize(2);

        JsonNode ride = json.get("legs").get(1);
        assertThat(ride.get("type").asText()).isEqualTo("RIDE");
        assertThat(ride.fieldNames()).toIterable().containsExactlyInAnyOrder(
                "type", "revisionId", "titleEn", "titleAr", "vehicle", "board", "alight",
                "waitMinutes", "minutes", "fare", "geometry",
                "gestureAssetId", "boardLandmark", "alightLandmark");
        assertThat(ride.get("gestureAssetId").isNull()).isTrue();
        assertThat(ride.get("boardLandmark").isNull()).isTrue();
        assertThat(ride.get("alightLandmark").isNull()).isTrue();
        assertThat(ride.get("board").get("lat").asDouble()).isEqualTo(31.2);
        assertThat(ride.get("board").get("lon").asDouble()).isEqualTo(29.9);
    }

    @Test
    void walkGeometryIsAListOfLatLonObjectsThatKeepsEveryBendInOrder() throws Exception {
        GeoPoint start = new GeoPoint(31.2000, 29.9000);
        GeoPoint corner = new GeoPoint(31.2000, 29.9100);
        GeoPoint end = new GeoPoint(31.2050, 29.9100);
        Journey journey = new Journey(
                List.of(new Leg.Walk(start, end, 9.0, List.of(start, corner, end))), 9.0, BigDecimal.ZERO);

        JsonNode geometry = mapper.readTree(mapper.writeValueAsString(journey))
                .get("legs").get(0).get("geometry");

        assertThat(geometry).hasSize(3);
        for (JsonNode point : geometry) {
            assertThat(point.fieldNames()).toIterable().containsExactlyInAnyOrder("lat", "lon");
        }
        assertThat(geometry.get(0).get("lat").asDouble()).isEqualTo(31.2000);
        assertThat(geometry.get(0).get("lon").asDouble()).isEqualTo(29.9000);
        assertThat(geometry.get(1).get("lat").asDouble()).isEqualTo(31.2000);
        assertThat(geometry.get(1).get("lon").asDouble()).isEqualTo(29.9100);
        assertThat(geometry.get(2).get("lat").asDouble()).isEqualTo(31.2050);
        assertThat(geometry.get(2).get("lon").asDouble()).isEqualTo(29.9100);
    }
    @Test
    void rideSerializesItsGestureAssetId() throws Exception {
        GeoPoint a = new GeoPoint(31.2, 29.9);
        GeoPoint b = new GeoPoint(31.3, 30.0);
        Leg.Ride ride = new Leg.Ride(7L, "en", "ar",
                new VehicleInfo("BUS", "Bus", "أتوبيس", "#4285F4"),
                a, b, 5.0, 10.0, null, List.of(a, b))
                .withGestureAssetId(42L);
        Journey journey = new Journey(List.of(ride), 15.0, null);

        JsonNode json = mapper.readTree(mapper.writeValueAsString(journey))
                .get("legs").get(0);

        assertThat(json.get("gestureAssetId").asLong()).isEqualTo(42L);
    }
}