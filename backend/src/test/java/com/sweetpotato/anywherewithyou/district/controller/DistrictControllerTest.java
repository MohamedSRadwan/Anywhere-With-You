package com.sweetpotato.anywherewithyou.district.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sweetpotato.anywherewithyou.district.dto.DistrictDTO;
import com.sweetpotato.anywherewithyou.district.service.DistrictService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;

@ExtendWith(MockitoExtension.class)
class DistrictControllerTest {
    @Mock
    private DistrictService districtService;

    @InjectMocks
    private DistrictController controller;

    @Test
    void mapsDistrictsAtRootPath() {
        RequestMapping mapping = DistrictController.class.getAnnotation(RequestMapping.class);
        assertThat(mapping.value()).containsExactly("/districts");
    }

    @Test
    void returnsDistrictListFromService() {
        List<DistrictDTO> districts = List.of(
                new DistrictDTO(
                        1L, "smouha", "Smouha", "سموحة",
                        new Coordinate(29.9465, 31.2156))
        );
        when(districtService.getAllDistricts()).thenReturn(districts);

        var response = controller.getDistricts();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(districts);
        verify(districtService).getAllDistricts();
    }
}
