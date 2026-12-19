package com.sweetpotato.anywherewithyou.route.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.sweetpotato.anywherewithyou.authentication.config.SecurityConfig;
import com.sweetpotato.anywherewithyou.authentication.service.JwtAuthFilter;
import com.sweetpotato.anywherewithyou.route.dto.LatLngDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResult;
import com.sweetpotato.anywherewithyou.route.exception.RoadSnappingUnavailableException;
import com.sweetpotato.anywherewithyou.route.service.RoadSnappingService;

@WebMvcTest(controllers = RoadSnapController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = { JwtAuthFilter.class, SecurityConfig.class }))
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class RoadSnapControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private RoadSnappingService roadSnappingService;

    @Test
    void acceptsSnapRequestAndReturnsRoadCoordinates() {
        List<LatLngDto> points = List.of(new LatLngDto(30.0, 31.0), new LatLngDto(30.1, 31.1));
        LineString path = new GeometryFactory(new PrecisionModel(), 4326).createLineString(new Coordinate[] {
                new Coordinate(31.0, 30.0),
                new Coordinate(31.1, 30.1)
        });
        given(roadSnappingService.snapToRoads(points)).willReturn(new SnapResult(path, 1200, 3, false));

        var result = mvc.post().uri("/api/snap")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"points":[{"lat":30.0,"lng":31.0},{"lat":30.1,"lng":31.1}]}
                        """)
                .exchange();

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.coordinates[0].lat").isEqualTo(30.0);
        assertThat(result).bodyJson().extractingPath("$.coordinates[0].lon").isEqualTo(31.0);
        assertThat(result).bodyJson().extractingPath("$.fallback").isEqualTo(false);
        then(roadSnappingService).should().snapToRoads(points);
    }

    @Test
    void returnsServiceUnavailableWhenSnappingIsUnavailable() {
        List<LatLngDto> points = List.of(new LatLngDto(30.0, 31.0), new LatLngDto(30.1, 31.1));
        given(roadSnappingService.snapToRoads(points))
                .willThrow(new RoadSnappingUnavailableException("Road snapping is unavailable"));

        var result = mvc.post().uri("/api/snap")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"points":[{"lat":30.0,"lng":31.0},{"lat":30.1,"lng":31.1}]}
                        """)
                .exchange();

        assertThat(result).hasStatus(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(result).bodyJson().extractingPath("$.title").isEqualTo("Road Snapping Unavailable");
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
