package com.sweetpotato.anywherewithyou.route.service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sweetpotato.anywherewithyou.route.dto.LatLngDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResult;
import com.sweetpotato.anywherewithyou.route.exception.InvalidSnapRequestException;
import com.sweetpotato.anywherewithyou.route.exception.RoadSnappingUnavailableException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoadSnappingService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final WebClient.Builder webClientBuilder;

    @Value("${ORS_API_KEY:}")
    private String orsApiKey;

    @Value("${ors.base-url:https://api.heigit.org/openrouteservice}")
    private String orsBaseUrl;

    public SnapResult snapToRoads(List<LatLngDto> points) {

        if (points == null || points.size() < 2) {
            throw new InvalidSnapRequestException(
                    "At least 2 points are required for road snapping");
        }

        String apiKey = orsApiKey == null ? "" : orsApiKey.trim();
        if (apiKey.isEmpty()) {
            log.error("ORS_API_KEY is not configured");
            throw new RoadSnappingUnavailableException("Road snapping is unavailable");
        }

        String baseUrl = orsBaseUrl.trim().replaceAll("/+$", "");

        // ORS wants [[lng, lat], [lng, lat], ...]
        List<double[]> coordinates = points.stream()
                .map(p -> new double[]{p.lng(), p.lat()})
                .toList();

        Map<String, Object> body = Map.of("coordinates", coordinates);

        try {
            String rawResponse = webClientBuilder.build().post()
                    .uri(baseUrl + "/v2/directions/driving-car/geojson")
                    .header("Authorization", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(7))
                    .block();

            if (rawResponse == null || rawResponse.isBlank()) {
                log.warn("ORS returned an empty response");
                throw new RoadSnappingUnavailableException("Road snapping is unavailable");
            }

            JsonNode response = OBJECT_MAPPER.readTree(rawResponse);

            JsonNode feature = response.at("/features/0");
            JsonNode coords = feature.at("/geometry/coordinates");
            JsonNode summary = feature.at("/properties/summary");

            if (!coords.isArray() || coords.size() < 2) {
                log.warn("ORS response did not contain a valid route geometry");
                throw new RoadSnappingUnavailableException("Road snapping is unavailable");
            }

            // Build JTS LineString (SRID 4326)
            LineString path = buildLineString(coords);
            double distanceMeters = summary.at("/distance").asDouble();
            double durationSeconds = summary.at("/duration").asDouble();

            return new SnapResult(path, (int) distanceMeters,
                    (int) Math.ceil(durationSeconds / 60.0), false);

        } catch (RoadSnappingUnavailableException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Error occurred while snapping to roads: {}", e.getMessage(), e);
            throw new RoadSnappingUnavailableException("Road snapping is unavailable", e);
        }

    }

    private LineString buildLineString(JsonNode coordinatesArray) {
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        Coordinate[] coordinates = new Coordinate[coordinatesArray.size()];
        Double longitude, latitude;
        for (int i = 0; i < coordinatesArray.size(); i++) {
            JsonNode coordinate = coordinatesArray.get(i);
            longitude = coordinate.get(0).asDouble();
            latitude = coordinate.get(1).asDouble();
            coordinates[i] = new Coordinate(longitude, latitude);
        }
        return geometryFactory.createLineString(coordinates);
    }

}
