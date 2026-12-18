package com.sweetpotato.anywherewithyou.routing.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({@JsonSubTypes.Type(value = Leg.Walk.class, name = "WALK"), @JsonSubTypes.Type(value = Leg.Ride.class, name = "RIDE")})
public sealed interface Leg {
    double minutes();

    record Walk(GeoPoint from, GeoPoint to, double minutes, List<GeoPoint> geometry) implements Leg {
        public Walk {
            Objects.requireNonNull(from, "from must not be null");
            Objects.requireNonNull(to, "to must not be null");
            Objects.requireNonNull(geometry, "geometry must not be null");

            if (!(minutes >= 0.0) || Double.isInfinite(minutes)) {
                throw new IllegalArgumentException("minutes must be finite and not negative but was " + minutes);
            }
            geometry = List.copyOf(geometry);
            if (geometry.size() < 2) {
                throw new IllegalArgumentException(
                        "geometry must have at least two points but had " + geometry.size());
            }
            if (!geometry.getFirst().equals(from)) {
                throw new IllegalArgumentException("geometry must start at from");
            }
            if (!geometry.getLast().equals(to)) {
                throw new IllegalArgumentException("geometry must end at to");
            }
        }

        public Walk(GeoPoint from, GeoPoint to, double minutes) {
            this(from, to, minutes, List.of(from, to));
        }
    }

    /**
     * minutes is time on board only; fare is null when unknown.
     * gestureAssetId, boardLandmark and alightLandmark are null when there is none.
     */
    record Ride(Long revisionId, String titleEn, String titleAr, VehicleInfo vehicle,
                GeoPoint board, GeoPoint alight, double waitMinutes, double minutes,
                BigDecimal fare, List<GeoPoint> geometry,
                Long gestureAssetId, Landmark boardLandmark, Landmark alightLandmark) implements Leg {

        /** A ride with no gesture and no landmarks (they are added after planning). */
        public Ride(Long revisionId, String titleEn, String titleAr, VehicleInfo vehicle,
                    GeoPoint board, GeoPoint alight, double waitMinutes, double minutes,
                    BigDecimal fare, List<GeoPoint> geometry) {
            this(revisionId, titleEn, titleAr, vehicle, board, alight, waitMinutes, minutes,
                    fare, geometry, null, null, null);
        }

        public Ride withGestureAssetId(Long assetId) {
            return new Ride(revisionId, titleEn, titleAr, vehicle, board, alight, waitMinutes,
                    minutes, fare, geometry, assetId, boardLandmark, alightLandmark);
        }

        public Ride withLandmarks(Landmark boardLandmark, Landmark alightLandmark) {
            return new Ride(revisionId, titleEn, titleAr, vehicle, board, alight, waitMinutes,
                    minutes, fare, geometry, gestureAssetId, boardLandmark, alightLandmark);
        }
    }
}