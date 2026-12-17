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
                new Leg.Ride(7L, "en", "ar", VehicleType.BUS,
                        a, b, 5.0, 10.0, null, List.of(a, b))),
                16.0, null);

        JsonNode json = mapper.readTree(mapper.writeValueAsString(journey));

        assertThat(json.get("totalMinutes").asDouble()).isEqualTo(16.0);
        assertThat(json.get("totalFare").isNull()).isTrue();

        JsonNode walk = json.get("legs").get(0);
        assertThat(walk.get("type").asText()).isEqualTo("WALK");
        assertThat(walk.fieldNames()).toIterable()
                .containsExactlyInAnyOrder("type", "from", "to", "minutes");

        JsonNode ride = json.get("legs").get(1);
        assertThat(ride.get("type").asText()).isEqualTo("RIDE");
        assertThat(ride.fieldNames()).toIterable().containsExactlyInAnyOrder(
                "type", "revisionId", "titleEn", "titleAr", "vehicleType", "board", "alight",
                "waitMinutes", "minutes", "fare", "geometry");
        assertThat(ride.get("vehicleType").asText()).isEqualTo("BUS");
        assertThat(ride.get("board").get("lat").asDouble()).isEqualTo(31.2);
        assertThat(ride.get("board").get("lon").asDouble()).isEqualTo(29.9);
    }
}
