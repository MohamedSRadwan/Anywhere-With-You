package com.sweetpotato.anywherewithyou.route.dto;

import java.util.List;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;

public record SnapResult(
    LineString path,
    int pathDistance,
    int durationMinutes,
    boolean isFallback
) {

    public static SnapResult straightLine(List<LatLngDto> points) {
        GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
        Coordinate[] coords = points.stream()
                .map(p -> new Coordinate(p.lng(), p.lat()))
                .toArray(Coordinate[]::new);
        LineString ls = coords.length >= 2 ? gf.createLineString(coords) : null;
        return new SnapResult(ls, 0, 0, true);
    }

}
