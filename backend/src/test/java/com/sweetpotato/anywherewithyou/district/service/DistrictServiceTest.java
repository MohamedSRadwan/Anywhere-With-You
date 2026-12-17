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
                .latitude(31.2156)
                .longitude(29.9465)
                .build();
        District stanley = District.builder()
                .id(2L)
                .code("stanley")
                .nameEn("Stanley")
                .nameAr("ستانلي")
                .latitude(31.2345)
                .longitude(29.9499)
                .build();
        when(districtRepository.findAllByOrderByNameEnAsc())
                .thenReturn(List.of(smouha, stanley));
        DistrictDTO smouhaDTO = new DistrictDTO(
                1L, "smouha", "Smouha", "سموحة", 31.2156, 29.9465);
        DistrictDTO stanleyDTO = new DistrictDTO(
                2L, "stanley", "Stanley", "ستانلي", 31.2345, 29.9499);
        when(districtMapper.toDTO(smouha)).thenReturn(smouhaDTO);
        when(districtMapper.toDTO(stanley)).thenReturn(stanleyDTO);

        List<DistrictDTO> result = service.getAllDistricts();

        assertThat(result).containsExactly(smouhaDTO, stanleyDTO);
        verify(districtRepository).findAllByOrderByNameEnAsc();
        verify(districtMapper).toDTO(smouha);
        verify(districtMapper).toDTO(stanley);
    }
}
