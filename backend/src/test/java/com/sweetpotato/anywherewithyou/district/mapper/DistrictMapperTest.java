package com.sweetpotato.anywherewithyou.district.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.sweetpotato.anywherewithyou.district.dto.DistrictDTO;
import com.sweetpotato.anywherewithyou.district.model.District;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class DistrictMapperTest {
    private final DistrictMapper mapper = Mappers.getMapper(DistrictMapper.class);

    @Test
    void mapsDistrictFieldsToDTO() {
        District district = District.builder()
                .id(1L)
                .code("smouha")
                .nameEn("Smouha")
                .nameAr("سموحة")
                .latitude(31.2156)
                .longitude(29.9465)
                .build();

        assertThat(mapper.toDTO(district)).isEqualTo(
                new DistrictDTO(1L, "smouha", "Smouha", "سموحة", 31.2156, 29.9465));
    }
}
