package com.sweetpotato.anywherewithyou.routing.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LegWalkTest {

    private static final GeoPoint A = new GeoPoint(31.2000, 29.9000);
    private static final GeoPoint B = new GeoPoint(31.2000, 29.9100);
    private static final GeoPoint C = new GeoPoint(31.2050, 29.9100);

    @Test
    void shortConstructor_walksStraightFromStartToEnd() {
        assertThat(new Leg.Walk(A, C, 5.0).geometry()).containsExactly(A, C);
    }

    @Test
    void keepsEveryPointOfAMultiPointGeometry() {
        Leg.Walk walk = new Leg.Walk(A, C, 9.0, List.of(A, B, C));

        assertThat(walk.geometry()).containsExactly(A, B, C);
    }

    @Test
    void acceptsAZeroLengthWalk() {
        assertThatCode(() -> new Leg.Walk(A, A, 0.0)).doesNotThrowAnyException();
    }

    @Test
    void rejectsFewerThanTwoGeometryPoints() {
        assertThatThrownBy(() -> new Leg.Walk(A, A, 1.0, List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least two points");
        assertThatThrownBy(() -> new Leg.Walk(A, A, 1.0, List.of(A)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least two points");
    }

    @Test
    void rejectsGeometryThatDoesNotStartAtFrom() {
        assertThatThrownBy(() -> new Leg.Walk(A, C, 1.0, List.of(B, C)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("start at from");
    }

    @Test
    void rejectsGeometryThatDoesNotEndAtTo() {
        assertThatThrownBy(() -> new Leg.Walk(A, C, 1.0, List.of(A, B)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("end at to");
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.001, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsMinutesThatAreNegativeOrNotFinite(double minutes) {
        assertThatThrownBy(() -> new Leg.Walk(A, C, minutes))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("minutes");
    }

    @Test
    void rejectsNulls() {
        assertThatThrownBy(() -> new Leg.Walk(null, C, 1.0, List.of(A, C)))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Leg.Walk(A, null, 1.0, List.of(A, C)))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Leg.Walk(A, C, 1.0, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Leg.Walk(A, C, 1.0, Arrays.asList(A, null, C)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void copiesTheGeometryAndExposesItReadOnly() {
        List<GeoPoint> source = new ArrayList<>(List.of(A, B, C));
        Leg.Walk walk = new Leg.Walk(A, C, 9.0, source);

        source.add(A);

        assertThat(walk.geometry()).containsExactly(A, B, C);
        assertThatThrownBy(() -> walk.geometry().add(A)).isInstanceOf(UnsupportedOperationException.class);
    }
}
