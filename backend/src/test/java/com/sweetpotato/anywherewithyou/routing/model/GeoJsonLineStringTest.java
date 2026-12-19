package com.sweetpotato.anywherewithyou.routing.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeoJsonLineStringTest {

    @Nested
    class ValidLineStrings {

        @Test
        void parse_flipsGeoJsonLonLatToGeoPointLatLon() {
            String geoJson = """
                    {
                      "type": "LineString",
                      "coordinates": [
                        [29.9187, 31.2001],
                        [29.9340, 31.2080],
                        [29.9500, 31.2150]
                      ]
                    }
                    """;

            List<GeoPoint> result = GeoJsonLineString.parse(geoJson);

            assertThat(result).containsExactly(
                    new GeoPoint(31.2001, 29.9187),
                    new GeoPoint(31.2080, 29.9340),
                    new GeoPoint(31.2150, 29.9500)
            );
        }

        @Test
        void parse_ignoresAltitudeWhenThirdCoordinateIsPresent() {
            String geoJson3d = """
                    {
                      "type": "LineString",
                      "coordinates": [
                        [29.9187, 31.2001, 14.5],
                        [29.9500, 31.2150, 22.0]
                      ]
                    }
                    """;

            List<GeoPoint> result = GeoJsonLineString.parse(geoJson3d);

            assertThat(result).containsExactly(
                    new GeoPoint(31.2001, 29.9187),
                    new GeoPoint(31.2150, 29.9500)
            );
        }

        @Test
        void parse_emptyCoordinatesArray_returnsEmptyList() {
            String geoJson = """
                    {
                      "type": "LineString",
                      "coordinates": []
                    }
                    """;

            assertThat(GeoJsonLineString.parse(geoJson)).isEmpty();
        }

        @Test
        void parse_returnsUnmodifiableList() {
            String geoJson = """
                    {
                      "type": "LineString",
                      "coordinates": [[29.9187, 31.2001]]
                    }
                    """;

            List<GeoPoint> result = GeoJsonLineString.parse(geoJson);
            GeoPoint extraPoint = new GeoPoint(0, 0);

            assertThatThrownBy(() -> result.add(extraPoint))
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    class IgnoredAndMalformedInputs {

        @Test
        void parse_nullInput_returnsEmptyList() {
            assertThat(GeoJsonLineString.parse(null)).isEmpty();
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "",
                "   ",
                "{}",
                """
                {"type": "Point", "coordinates": [29.9187, 31.2001]}
                """,
                """
                {"type": "Polygon", "coordinates": [[[29.9, 31.2], [29.95, 31.2], [29.95, 31.25], [29.9, 31.2]]]}
                """,
                """
                {"type": "LineString"}
                """
        })
        void parse_blankNonLineStringOrMissingCoordinates_returnsEmptyList(String geoJson) {
            assertThat(GeoJsonLineString.parse(geoJson)).isEmpty();
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "{not-valid-json",
                "{\"type\": \"LineString\", \"coordinates\": ["
        })
        void parse_malformedJson_throwsIllegalStateException(String badJson) {
            assertThatThrownBy(() -> GeoJsonLineString.parse(badJson))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Database returned invalid GeoJSON");
        }
    }
}