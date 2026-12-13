package com.sweetpotato.anywherewithyou.route.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sweetpotato.anywherewithyou.route.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.dto.RoutePathPointDto;
import com.sweetpotato.anywherewithyou.route.dto.RouteSubmissionRequest;
import com.sweetpotato.anywherewithyou.route.mapper.ContributionMapper;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.Route;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import com.sweetpotato.anywherewithyou.routing.repository.VehicleTypeRepository;

@ExtendWith(MockitoExtension.class)
class RouteSubmissionServiceTest {
	private static final UUID USER_ID =
			UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");

	@Mock
	private RouteRepository routeRepository;

	@Mock
	private RouteRevisionRepository revisionRepository;

	@Mock
	private VehicleTypeRepository vehicleTypeRepository;

	@Mock
	private ContributionMapper contributionMapper;

	@InjectMocks
	private RouteSubmissionService service;

	@Test
	void persistsSubmittedPathAsRevisionUnderReview() {
		var vehicle = VehicleType.builder().id((short) 1).code("MICROBUS").build();
		var route = Route.builder().id(42L).contributorId(USER_ID).build();
		var request = new RouteSubmissionRequest(
				"Stanley - Raml", null, null, null, "MICROBUS",
				new BigDecimal("5.00"), 20,
				List.of(
						new RoutePathPointDto(new BigDecimal("31.2"), new BigDecimal("29.9")),
						new RoutePathPointDto(new BigDecimal("31.3"), new BigDecimal("30.0"))));
		var expected = new ContributionDTO(
				"12", "Stanley - Raml", null, "ROUTE",
				RevisionStatus.UNDER_REVIEW, null,
				Instant.parse("2026-12-01T10:00:00Z"));
		when(vehicleTypeRepository.findByCode("MICROBUS")).thenReturn(Optional.of(vehicle));
		when(routeRepository.saveAndFlush(any(Route.class))).thenReturn(route);
		when(revisionRepository.saveAndFlush(any(RouteRevision.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		when(contributionMapper.toResponse(any(RouteRevision.class))).thenReturn(expected);

		var result = service.submit(USER_ID, request);

		ArgumentCaptor<RouteRevision> revisionCaptor =
				ArgumentCaptor.forClass(RouteRevision.class);
		verify(revisionRepository).saveAndFlush(revisionCaptor.capture());
		RouteRevision revision = revisionCaptor.getValue();
		assertThat(result).isEqualTo(expected);
		assertThat(revision.getRoute()).isSameAs(route);
		assertThat(revision.getAuthorId()).isEqualTo(USER_ID);
		assertThat(revision.getStatus()).isEqualTo(RevisionStatus.UNDER_REVIEW);
		assertThat(revision.getPath().getSRID()).isEqualTo(4326);
		assertThat(revision.getPath().getCoordinateN(0).x).isEqualTo(29.9);
		assertThat(revision.getPath().getCoordinateN(0).y).isEqualTo(31.2);
		assertThat(revision.getSubmittedAt()).isNotNull();
	}
}
