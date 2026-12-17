package com.sweetpotato.anywherewithyou.routing.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.math.BigDecimal;
import java.util.List;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({@JsonSubTypes.Type(value = Leg.Walk.class, name = "WALK"), @JsonSubTypes.Type(value = Leg.Ride.class, name = "RIDE")})
public sealed interface Leg {
    double minutes();

    record Walk(GeoPoint from, GeoPoint to, double minutes) implements Leg {
    }

    /**
     * minutes is time on board only; fare is null when unknown.
     */
    record Ride(Long revisionId, String titleEn, String titleAr, VehicleType vehicleType,
                GeoPoint board, GeoPoint alight, double waitMinutes, double minutes,
                BigDecimal fare, List<GeoPoint> geometry) implements Leg {
    }
}