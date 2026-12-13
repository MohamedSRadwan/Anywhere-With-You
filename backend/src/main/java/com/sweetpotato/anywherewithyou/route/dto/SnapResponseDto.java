package com.sweetpotato.anywherewithyou.route.dto;

import java.util.List;

public record SnapResponseDto(
        List<double[]> coordinates,
        int pathDistance,
        int durationMinutes,
        boolean fallback) {

    public static SnapResponseDto fromPoints(List<LatLngDto> points) {
        List<double[]> coords = points.stream()
                .map(p -> new double[] { p.lng(), p.lat() })
                .toList();
        return new SnapResponseDto(coords, 0, 0, false);
    }

}
