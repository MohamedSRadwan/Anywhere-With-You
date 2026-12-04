package com.sweetpotato.anywherewithyou.user.mapper;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PointMapper {
    default Point toPoint(Coordinate coordinate) {
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        Point point = geometryFactory.createPoint(
                new Coordinate(coordinate.x, coordinate.y));
        point.setSRID(4326);
        return point;
    }

    Coordinate toCoordinate(Point point);
}