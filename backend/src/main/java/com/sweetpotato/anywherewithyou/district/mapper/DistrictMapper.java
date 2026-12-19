package com.sweetpotato.anywherewithyou.district.mapper;

import com.sweetpotato.anywherewithyou.district.dto.DistrictDTO;
import com.sweetpotato.anywherewithyou.district.model.District;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Point;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DistrictMapper {
    DistrictDTO toDTO(District district);

    default Coordinate map(Point point) {
        return point == null ? null : point.getCoordinate();
    }
}
