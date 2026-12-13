package com.sweetpotato.anywherewithyou.route.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import com.sun.net.httpserver.HttpServer;
import com.sweetpotato.anywherewithyou.route.dto.LatLngDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResult;

class RoadSnappingServiceTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void snapsToRoadFromGeoJsonResponse() throws IOException {
        AtomicReference<String> authHeader = new AtomicReference<>();
        String geoJson = """
                {
                  "type": "FeatureCollection",
                  "features": [
                    {
                      "type": "Feature",
                      "geometry": {
                        "type": "LineString",
                        "coordinates": [[29.925, 31.206], [29.930, 31.210], [29.935, 31.216]]
                      },
                      "properties": {
                        "summary": { "distance": 2642.1, "duration": 223.8 }
                      }
                    }
                  ]
                }
                """;

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v2/directions/driving-car/geojson", exchange -> {
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] bytes = geoJson.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/geo+json;charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();

        RoadSnappingService service = new RoadSnappingService(WebClient.builder());
        ReflectionTestUtils.setField(service, "orsApiKey", " test-key \r");
        ReflectionTestUtils.setField(
                service,
                "orsBaseUrl",
                "http://127.0.0.1:" + server.getAddress().getPort() + "/");

        SnapResult result = service.snapToRoads(List.of(
                new LatLngDto(31.206, 29.925),
                new LatLngDto(31.216, 29.935)));

        assertThat(authHeader.get()).isEqualTo("test-key");
        assertThat(result.isFallback()).isFalse();
        assertThat(result.pathDistance()).isEqualTo(2642);
        assertThat(result.durationMinutes()).isEqualTo(4);
        assertThat(result.path().getNumPoints()).isEqualTo(3);
    }

    @Test
    void fallsBackToStraightLineOnHttpError() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v2/directions/driving-car/geojson", exchange -> {
            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });
        server.start();

        RoadSnappingService service = new RoadSnappingService(WebClient.builder());
        ReflectionTestUtils.setField(service, "orsApiKey", "test-key");
        ReflectionTestUtils.setField(
                service,
                "orsBaseUrl",
                "http://127.0.0.1:" + server.getAddress().getPort());

        SnapResult result = service.snapToRoads(List.of(
                new LatLngDto(31.206, 29.925),
                new LatLngDto(31.216, 29.935)));

        assertThat(result.isFallback()).isTrue();
        assertThat(result.pathDistance()).isZero();
        assertThat(result.durationMinutes()).isZero();
        assertThat(result.path().getNumPoints()).isEqualTo(2);
    }
}
