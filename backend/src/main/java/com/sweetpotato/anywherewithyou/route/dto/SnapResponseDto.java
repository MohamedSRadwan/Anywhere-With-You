package com.sweetpotato.anywherewithyou.route.dto;

import java.util.List;

import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

public record SnapResponseDto(
        List<GeoPoint> coordinates,
        int pathDistance,
        int durationMinutes,
        boolean fallback) {
}
