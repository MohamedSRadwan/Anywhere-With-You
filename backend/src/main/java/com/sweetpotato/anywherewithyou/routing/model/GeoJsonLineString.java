package com.sweetpotato.anywherewithyou.routing.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Reads the GeoJSON that PostGIS produces. GeoJSON order is [lon, lat]; GeoPoint is (lat, lon).
 */
public final class GeoJsonLineString {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private GeoJsonLineString() {
    }

    public static List<GeoPoint> parse(String geoJson) {
        if (geoJson == null) {
            return List.of();
        }

        try {
            JsonNode root = MAPPER.readTree(geoJson);

            if (!"LineString".equals(root.path("type").asText())) {
                return List.of();
            }

            List<GeoPoint> points = new ArrayList<>();
            for (JsonNode coordinate : root.path("coordinates")) {
                points.add(new GeoPoint(coordinate.get(1).asDouble(), coordinate.get(0).asDouble()));
            }

            return List.copyOf(points);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Database returned invalid GeoJSON", e);
        }
    }
}