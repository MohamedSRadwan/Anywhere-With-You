package com.sweetpotato.anywherewithyou.road.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
import com.sweetpotato.anywherewithyou.road.service.RoadService;
import com.sweetpotato.anywherewithyou.shared.exception.InvalidTileCoordinateException;
import com.sweetpotato.anywherewithyou.shared.spatial.TileCoordinate;

@WebMvcTest(controllers = RoadController.class,
		excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
				classes = {JwtAuthFilter.class, SecurityConfig.class}))
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class RoadControllerTest {
	private static final String TILE_URI = "/roads/tiles/{z}/{x}/{y}";
	private static final String EMPTY_COLLECTION =
			"{\"type\":\"FeatureCollection\",\"features\":[]}";

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private RoadService service;

	@Test
	@DisplayName("200 with the GeoJSON body when geo+json is requested")
	void returnsGeoJson() {
		given(service.getTile(any())).willReturn(EMPTY_COLLECTION);

		assertThat(mvc.get().uri(TILE_URI, 3, 2, 1).accept("application/geo+json"))
				.hasStatusOk().hasContentTypeCompatibleWith("application/geo+json")
				.bodyText().isEqualTo(EMPTY_COLLECTION);
	}

	@Test
	@DisplayName("200 when plain application/json is requested")
	void returnsJson() {
		given(service.getTile(any())).willReturn(EMPTY_COLLECTION);

		var result = mvc.get().uri(TILE_URI, 0, 0, 0)
				.accept(MediaType.APPLICATION_JSON).exchange();

		assertThat(result).hasStatusOk()
				.hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
		assertThat(result).bodyJson().extractingPath("$.type")
				.isEqualTo("FeatureCollection");
	}

	@Test
	@DisplayName("builds the TileCoordinate from the path in z/x/y order")
	void mapsPathVariables() {
		given(service.getTile(any())).willReturn(EMPTY_COLLECTION);

		assertThat(mvc.get().uri(TILE_URI, 5, 10, 20)).hasStatusOk();

		then(service).should().getTile(new TileCoordinate(5, 10, 20));
	}

	@Test
	@DisplayName("400 problem detail for out-of-range zoom; service is not called")
	void invalidZoom() {
		var result = mvc.get().uri(TILE_URI, 23, 0, 0).exchange();

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(result).bodyJson().extractingPath("$.title")
				.isEqualTo("Invalid Tile Coordinate");
		assertThat(result).bodyJson().extractingPath("$.status").isEqualTo(400);
		assertThat(result).bodyJson().extractingPath("$.detail")
				.isEqualTo("Zoom must be between 0 and 22 but was 23");
		assertThat(result).bodyJson().extractingPath("$.timestamp").isNotNull();
		then(service).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("400 problem detail for out-of-range x")
	void invalidX() {
		var result = mvc.get().uri(TILE_URI, 2, 4, 0).exchange();

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(result).bodyJson().extractingPath("$.detail")
				.isEqualTo("x must be between 0 and 3 at zoom 2 but was 4");
		then(service).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("400 problem detail for negative y")
	void invalidY() {
		var result = mvc.get().uri(TILE_URI, 2, 0, -1).exchange();

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(result).bodyJson().extractingPath("$.detail")
				.isEqualTo("y must be between 0 and 3 at zoom 2 but was -1");
	}

	@Test
	@DisplayName("400 when a path variable is not an integer")
	void nonNumericPath() {
		assertThat(mvc.get().uri(TILE_URI, "a", "b", "c"))
				.hasStatus(HttpStatus.BAD_REQUEST);

		then(service).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("an InvalidTileCoordinateException thrown by the service is also a 400")
	void serviceThrowsInvalidCoordinate() {
		given(service.getTile(any()))
				.willThrow(new InvalidTileCoordinateException("boom"));

		var result = mvc.get().uri(TILE_URI, 1, 0, 0).exchange();

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("boom");
	}

	@Test
	@DisplayName("404 for a path with a missing segment")
	void unknownPath() {
		assertThat(mvc.get().uri("/roads/tiles/1/1"))
				.hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	@DisplayName("406 when the client only accepts an unsupported media type")
	void unsupportedAccept() {
		assertThat(
				mvc.get().uri(TILE_URI, 1, 0, 0).accept(MediaType.APPLICATION_XML))
						.hasStatus(HttpStatus.NOT_ACCEPTABLE);
	}

	@Test
	@DisplayName("405 for non-GET methods")
	void wrongMethod() {
		assertThat(mvc.post().uri(TILE_URI, 1, 0, 0))
				.hasStatus(HttpStatus.METHOD_NOT_ALLOWED);
	}
}
