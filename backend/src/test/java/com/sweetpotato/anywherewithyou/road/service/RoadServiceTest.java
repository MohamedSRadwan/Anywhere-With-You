package com.sweetpotato.anywherewithyou.road.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.sweetpotato.anywherewithyou.road.repository.RoadRepository;
import com.sweetpotato.anywherewithyou.shared.spatial.TileCoordinate;

@ExtendWith(MockitoExtension.class)
class RoadServiceTest {
	@Mock
	private RoadRepository repository;

	@Captor
	private ArgumentCaptor<Double> tolerance;

	@Captor
	private ArgumentCaptor<java.util.List<String>> types;

	private RoadService service;

	@BeforeEach
	void setUp() {
		service = new RoadService(repository);
	}

	@Test
	@DisplayName("returns the repository's feature collection unchanged")
	void returnsRepositoryResult() {
		var geoJson = "{\"type\":\"FeatureCollection\",\"features\":[]}";
		given(repository.findTileFeatureCollection(anyInt(), anyInt(), anyInt(),
				anyDouble(), anyList())).willReturn(geoJson);

		assertThat(service.getTile(new TileCoordinate(4, 3, 2))).isEqualTo(geoJson);
	}

	@Test
	@DisplayName("passes z, x and y to the repository in the right order")
	void passesCoordinates() {
		service.getTile(new TileCoordinate(6, 7, 8));

		then(repository).should().findTileFeatureCollection(eq(6), eq(7), eq(8),
				anyDouble(), anyList());
		then(repository).shouldHaveNoMoreInteractions();
	}

	@ParameterizedTest(name = "zoom {0} -> tolerance {1}")
	@CsvSource({"0,0.703125", "1,0.3515625", "2,0.17578125",
			"9,0.001373291015625"})
	@DisplayName("tolerance is (360 / 2^z) / 512")
	void computesTolerance(int z, double expected) {
		service.getTile(new TileCoordinate(z, 0, 0));

		then(repository).should().findTileFeatureCollection(anyInt(), anyInt(),
				anyInt(), tolerance.capture(), anyList());
		assertThat(tolerance.getValue()).isCloseTo(expected, within(1e-12));
	}

	@Test
	@DisplayName("tolerance at maximum zoom is positive and does not underflow to zero")
	void toleranceAtMaximumZoom() {
		service.getTile(new TileCoordinate(22, 0, 0));

		then(repository).should().findTileFeatureCollection(anyInt(), anyInt(),
				anyInt(), tolerance.capture(), anyList());
		assertThat(tolerance.getValue()).isPositive()
				.isCloseTo(360.0 / (1L << 22) / 512.0, within(1e-15));
	}

	@Test
	@DisplayName("propagates repository exceptions")
	void propagatesRepositoryException() {
		given(repository.findTileFeatureCollection(anyInt(), anyInt(), anyInt(),
				anyDouble(), anyList()))
						.willThrow(new IllegalStateException("db down"));

		assertThatExceptionOfType(IllegalStateException.class)
				.isThrownBy(() -> service.getTile(new TileCoordinate(1, 0, 0)))
				.withMessage("db down");
	}

	@ParameterizedTest(name = "zoom {0} includes {1}")
	@CsvSource({"9, MOTORWAY", "10, PRIMARY", "12, SECONDARY", "14, TERTIARY",
			"15, RESIDENTIAL", "16, PEDESTRIAN"})
	@DisplayName("passes a zoom-appropriate road type list to the repository")
	void filtersRoadTypesByZoom(int zoom, String expectedType) {
		service.getTile(new TileCoordinate(zoom, 0, 0));

		then(repository).should().findTileFeatureCollection(anyInt(), anyInt(),
				anyInt(), anyDouble(), types.capture());

		assertThat(types.getValue()).contains(expectedType);
	}
}
