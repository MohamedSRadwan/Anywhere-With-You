package com.sweetpotato.anywherewithyou.routing.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.math.BigDecimal;
import java.util.List;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({@JsonSubTypes.Type(value = Leg.Walk.class, name = "WALK"), @JsonSubTypes.Type(value = Leg.Ride.class, name = "RIDE")})
public sealed interface Leg {
    double minutes();

    record Walk(GeoPoint from, GeoPoint to, double minutes,List<GeoPoint> geometry) implements Leg {
        public Walk(GeoPoint from, GeoPoint to, double minutes) {
            this(from, to, minutes, List.of(from, to));
        }
    }

    /**
     * minutes is time on board only; fare is null when unknown.
     */
    record Ride(Long revisionId, String titleEn, String titleAr, VehicleInfo vehicle,
                GeoPoint board, GeoPoint alight, double waitMinutes, double minutes,
                BigDecimal fare, List<GeoPoint> geometry) implements Leg {
    }
}