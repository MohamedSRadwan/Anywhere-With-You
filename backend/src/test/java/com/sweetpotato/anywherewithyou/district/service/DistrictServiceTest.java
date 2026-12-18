package com.sweetpotato.anywherewithyou.district.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sweetpotato.anywherewithyou.district.dto.DistrictDTO;
import com.sweetpotato.anywherewithyou.district.mapper.DistrictMapper;
import com.sweetpotato.anywherewithyou.district.model.District;
import com.sweetpotato.anywherewithyou.district.repository.DistrictRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DistrictServiceTest {
    @Mock
    private DistrictRepository districtRepository;

    @Mock
    private DistrictMapper districtMapper;

    @InjectMocks
    private DistrictService service;

    @Test
    void returnsDistrictsOrderedByEnglishName() {
        District smouha = District.builder()
                .id(1L)
                .code("smouha")
                .nameEn("Smouha")
                .nameAr("سموحة")
                .build();
        District stanley = District.builder()
                .id(2L)
                .code("stanley")
                .nameEn("Stanley")
                .nameAr("ستانلي")
                .build();
        when(districtRepository.findAllByOrderByNameEnAsc())
                .thenReturn(List.of(smouha, stanley));
        DistrictDTO smouhaDTO = new DistrictDTO(
                1L, "smouha", "Smouha", "سموحة",
                new Coordinate(29.9465, 31.2156));
        DistrictDTO stanleyDTO = new DistrictDTO(
                2L, "stanley", "Stanley", "ستانلي",
                new Coordinate(29.9499, 31.2345));
        when(districtMapper.toDTO(smouha)).thenReturn(smouhaDTO);
        when(districtMapper.toDTO(stanley)).thenReturn(stanleyDTO);

        List<DistrictDTO> result = service.getAllDistricts();

        assertThat(result).containsExactly(smouhaDTO, stanleyDTO);
        verify(districtRepository).findAllByOrderByNameEnAsc();
        verify(districtMapper).toDTO(smouha);
        verify(districtMapper).toDTO(stanley);
    }
}
