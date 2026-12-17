package com.sweetpotato.anywherewithyou.district.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.sweetpotato.anywherewithyou.district.dto.DistrictDTO;
import com.sweetpotato.anywherewithyou.district.model.District;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.mapstruct.factory.Mappers;

class DistrictMapperTest {
    private final DistrictMapper mapper = Mappers.getMapper(DistrictMapper.class);
    private final GeometryFactory geometryFactory =
            new GeometryFactory(new PrecisionModel(), 4326);

    @Test
    void mapsDistrictFieldsToDTO() {
        Point point = geometryFactory.createPoint(new Coordinate(29.9465, 31.2156));
        point.setSRID(4326);
        District district = District.builder()
                .id(1L)
                .code("smouha")
                .nameEn("Smouha")
                .nameAr("سموحة")
                .point(point)
                .build();

        assertThat(mapper.toDTO(district)).isEqualTo(
                new DistrictDTO(
                        1L, "smouha", "Smouha", "سموحة",
                        new Coordinate(29.9465, 31.2156)));
    }
}
