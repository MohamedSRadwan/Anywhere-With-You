package com.sweetpotato.anywherewithyou.route.dto;

import org.locationtech.jts.geom.LineString;

public record SnapResult(
    LineString path,
    int pathDistance,
    int durationMinutes,
    boolean isFallback
) {
}
