package com.sweetpotato.anywherewithyou.routing.graph;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    // An L-shaped line: east, then north.
    private static final GeoPoint START = new GeoPoint(31.2000, 29.9000);
    private static final GeoPoint CORNER = new GeoPoint(31.2000, 29.9100);
    private static final GeoPoint END = new GeoPoint(31.2050, 29.9100);
    private static final List<GeoPoint> L_SHAPE = List.of(START, CORNER, END);

    @Test
    void slicePolyline_fullRangeReturnsEveryVertex() {
        assertThat(GeoMath.slicePolyline(L_SHAPE, 0.0, 1.0)).containsExactlyElementsOf(L_SHAPE);
    }

    @Test
    void slicePolyline_partialRangeKeepsTheCorner() {
        List<GeoPoint> slice = GeoMath.slicePolyline(L_SHAPE, 0.2, 0.9);

        assertThat(slice).containsExactly(
                GeoMath.interpolateAlongPolyline(L_SHAPE, 0.2),
                CORNER,
                GeoMath.interpolateAlongPolyline(L_SHAPE, 0.9));
    }

    @Test
    void slicePolyline_straightTwoPointSegment() {
        List<GeoPoint> line = List.of(START, CORNER);

        assertThat(GeoMath.slicePolyline(line, 0.25, 0.75)).containsExactly(
                GeoMath.interpolateAlongPolyline(line, 0.25),
                GeoMath.interpolateAlongPolyline(line, 0.75));
    }

    @Test
    void slicePolyline_cutOnAVertexDoesNotDuplicateIt() {
        double corner = cornerFraction();

        assertThat(GeoMath.slicePolyline(L_SHAPE, 0.0, corner)).hasSize(2);
        assertThat(GeoMath.slicePolyline(L_SHAPE, corner, 1.0)).hasSize(2);
    }

    @Test
    void slicePolyline_adjacentSlicesShareTheCutPoint() {
        assertThat(GeoMath.slicePolyline(L_SHAPE, 0.0, 0.3).getLast())
                .isEqualTo(GeoMath.slicePolyline(L_SHAPE, 0.3, 1.0).getFirst());
    }

    @Test
    void slicePolyline_zeroLengthIsASinglePoint() {
        assertThat(GeoMath.slicePolyline(L_SHAPE, 0.5, 0.5))
                .containsExactly(GeoMath.interpolateAlongPolyline(L_SHAPE, 0.5));
    }

    @Test
    void slicePolyline_reversedViewRunsBackwards() {
        assertThat(GeoMath.slicePolyline(L_SHAPE, 0.0, 1.0).reversed())
                .containsExactly(END, CORNER, START);
    }

    @Test
    void slicePolyline_rejectsReversedFractionsAndEmptyLines() {
        assertThatThrownBy(() -> GeoMath.slicePolyline(L_SHAPE, 0.8, 0.2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GeoMath.slicePolyline(List.of(), 0.0, 1.0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static double cornerFraction() {
        double first = GeoMath.haversineMeters(START, CORNER);
        return first / (first + GeoMath.haversineMeters(CORNER, END));
    }
}