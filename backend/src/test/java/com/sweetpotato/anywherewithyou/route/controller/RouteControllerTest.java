package com.sweetpotato.anywherewithyou.route.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import com.sweetpotato.anywherewithyou.authentication.config.SecurityConfig;
import com.sweetpotato.anywherewithyou.authentication.service.JwtAuthFilter;
import com.sweetpotato.anywherewithyou.route.service.RouteService;
import com.sweetpotato.anywherewithyou.shared.spatial.TileCoordinate;

@WebMvcTest(controllers = RouteController.class,
		excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
				classes = {JwtAuthFilter.class, SecurityConfig.class}))
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class RouteControllerTest {
	private static final String TILE_URI = "/routes/tiles/{z}/{x}/{y}";
	private static final String ROUTE_COLLECTION = """
			{"type":"FeatureCollection","features":[{
			  "type":"Feature","id":42,"properties":{},
			  "geometry":{"type":"LineString","coordinates":[[29.9,31.2],[30.0,31.3]]}
			}]}
			""";

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private RouteService service;

	@Test
	void servesAllApprovedRoutesAsGeoJson() {
		given(service.getAllRoutes()).willReturn(ROUTE_COLLECTION);

		var result = mvc.get().uri("/routes").exchange();

		assertThat(result).hasStatusOk().bodyJson().extractingPath("$.type")
				.isEqualTo("FeatureCollection");
		assertThat(result).bodyJson().extractingPath("$.features[0].id")
				.isEqualTo(42);
		then(service).should().getAllRoutes();
	}

	@Test
	void servesRouteGeoJsonForMapTile() {
		given(service.getTile(any())).willReturn(ROUTE_COLLECTION);

		var result = mvc.get().uri(TILE_URI, 12, 2234, 1361).exchange();

		assertThat(result).hasStatusOk().bodyJson().extractingPath("$.type")
				.isEqualTo("FeatureCollection");
		assertThat(result).bodyJson().extractingPath("$.features[0].geometry.coordinates[0][0]")
				.isEqualTo(29.9);
		then(service).should().getTile(new TileCoordinate(12, 2234, 1361));
	}

	@Test
	void rejectsInvalidTileCoordinates() {
		var result = mvc.get().uri(TILE_URI, 2, 4, 0).exchange();

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		then(service).shouldHaveNoInteractions();
	}
}
