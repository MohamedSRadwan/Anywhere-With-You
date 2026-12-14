package com.sweetpotato.anywherewithyou.routing.graph;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

class GeoMathTest {

    @Test
    void haversineMeters_samePointIsZero() {
        GeoPoint raml = new GeoPoint(31.201459, 29.901005);
        assertThat(GeoMath.haversineMeters(raml, raml)).isCloseTo(0.0, within(1e-6));
    }

    @Test
    void haversineMeters_matchesKnownAlexandriaDistance() {
        // Raml Station -> Sidi Gaber (~4.45 km)
        GeoPoint raml = new GeoPoint(31.201459, 29.901005);
        GeoPoint sidiGaber = new GeoPoint(31.219371, 29.942787);

        double meters = GeoMath.haversineMeters(raml, sidiGaber);
        assertThat(meters).isBetween(4_350.0, 4_550.0);
    }

    @Test
    void interpolateAlongPolyline_handlesBoundsAndMidpoint() {
        List<GeoPoint> line = List.of(
                new GeoPoint(31.2000, 29.9000),
                new GeoPoint(31.2000, 29.9100),
                new GeoPoint(31.2000, 29.9200));

        assertThat(GeoMath.interpolateAlongPolyline(line, 0.0)).isEqualTo(line.get(0));
        assertThat(GeoMath.interpolateAlongPolyline(line, 1.0)).isEqualTo(line.get(2));

        GeoPoint mid = GeoMath.interpolateAlongPolyline(line, 0.5);
        assertThat(mid.lat()).isCloseTo(31.2000, within(1e-6));
        assertThat(mid.lon()).isCloseTo(29.9100, within(1e-5));
    }

    @Test
    void interpolateAlongPolyline_handlesSinglePointOrZeroLength() {
        GeoPoint p = new GeoPoint(31.2000, 29.9000);
        assertThat(GeoMath.interpolateAlongPolyline(List.of(p), 0.5)).isEqualTo(p);
        assertThat(GeoMath.interpolateAlongPolyline(List.of(p, p), 0.5)).isEqualTo(p);
    }
}