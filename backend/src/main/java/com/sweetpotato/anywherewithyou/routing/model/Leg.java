package com.sweetpotato.anywherewithyou.routing.model;

import java.math.BigDecimal;

public sealed interface Leg {
    double minutes();

    record Walk(GeoPoint from, GeoPoint to, double minutes) implements Leg {
    }

    /** minutes is time on board only; fare is null when unknown. */
    record Ride(Long revisionId, GeoPoint board, GeoPoint alight, double waitMinutes, double minutes, BigDecimal fare) implements Leg {
    }
}