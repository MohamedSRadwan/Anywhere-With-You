package com.sweetpotato.anywherewithyou.route.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.sweetpotato.anywherewithyou.authentication.config.SecurityConfig;
import com.sweetpotato.anywherewithyou.authentication.service.JwtAuthFilter;
import com.sweetpotato.anywherewithyou.route.dto.LatLngDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResult;
import com.sweetpotato.anywherewithyou.route.service.RoadSnappingService;

@WebMvcTest(controllers = RoadSnapController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = { JwtAuthFilter.class, SecurityConfig.class }))
@AutoConfigureMockMvc(addFilters = false)
class RoadSnapControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private RoadSnappingService roadSnappingService;

    @Test
    void acceptsSnapRequestAndReturnsRoadCoordinates() {
        List<LatLngDto> points = List.of(new LatLngDto(30.0, 31.0), new LatLngDto(30.1, 31.1));
        given(roadSnappingService.snapToRoads(points)).willReturn(SnapResult.straightLine(points));

        var result = mvc.post().uri("/api/snap")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"points":[{"lat":30.0,"lng":31.0},{"lat":30.1,"lng":31.1}]}
                        """)
                .exchange();

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.coordinates[0][0]").isEqualTo(31.0);
        assertThat(result).bodyJson().extractingPath("$.fallback").isEqualTo(true);
        then(roadSnappingService).should().snapToRoads(points);
    }

    @Test
    void rejectsControlPointsOutsideCoordinateBounds() {
        var result = mvc.post().uri("/api/snap")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"points":[{"lat":95.0,"lng":31.0},{"lat":30.1,"lng":31.1}]}
                        """)
                .exchange();

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        then(roadSnappingService).shouldHaveNoInteractions();
    }
}
