package com.sweetpotato.anywherewithyou.route.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.shared.spatial.TileCoordinate;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {
	@Mock
	private RouteRepository repository;

	@Captor
	private ArgumentCaptor<Double> tolerance;

	private RouteService service;

	@BeforeEach
	void setUp() {
		service = new RouteService(repository);
	}

	@Test
	void fetchesApprovedRoutesForTheTileUsingSharedSimplificationTolerance() {
		String geoJson = "{\"type\":\"FeatureCollection\",\"features\":[]}";
		given(repository.findApprovedRouteTile(
				eq(9), eq(12), eq(35), anyDouble())).willReturn(geoJson);

		assertThat(service.getTile(new TileCoordinate(9, 12, 35))).isEqualTo(geoJson);

		then(repository).should().findApprovedRouteTile(
				eq(9), eq(12), eq(35), tolerance.capture());
		assertThat(tolerance.getValue())
				.isCloseTo(0.001373291015625, within(1e-12));
	}

	@Test
	void fetchesAllApprovedRoutes() {
		String geoJson = "{\"type\":\"FeatureCollection\",\"features\":[]}";
		given(repository.findAllApprovedRoutes()).willReturn(geoJson);

		assertThat(service.getAllRoutes()).isEqualTo(geoJson);
		then(repository).should().findAllApprovedRoutes();
	}
}
