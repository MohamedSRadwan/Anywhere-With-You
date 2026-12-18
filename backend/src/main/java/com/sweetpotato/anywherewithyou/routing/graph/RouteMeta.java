package com.sweetpotato.anywherewithyou.routing.graph;

import java.math.BigDecimal;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

/** What a journey needs to know about a route, shared by all of its ride nodes. */
public record RouteMeta(
        long revisionId,
        String titleEn,
        String titleAr,
        VehicleType vehicleType,
        BigDecimal fare,
        double waitMinutes) {}
