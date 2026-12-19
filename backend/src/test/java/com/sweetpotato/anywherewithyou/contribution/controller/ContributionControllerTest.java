package com.sweetpotato.anywherewithyou.contribution.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.dto.LatLngDto;
import com.sweetpotato.anywherewithyou.route.dto.RouteSubmissionRequest;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.contribution.service.ContributionService;
import com.sweetpotato.anywherewithyou.route.service.RouteSubmissionService;

@ExtendWith(MockitoExtension.class)
class ContributionControllerTest {
	private static final UUID USER_ID =
			UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");

	@Mock
	private ContributionService contributionService;

	@Mock
	private RouteSubmissionService routeSubmissionService;

	@Mock
	private Authentication authentication;

	@InjectMocks
	private ContributionController controller;

	@BeforeEach
	void setUp() {
		when(authentication.getName()).thenReturn(USER_ID.toString());
	}

	@Test
	void getsContributionsForAuthenticatedUser() {
		var pageable = PageRequest.of(0, 10);
		Page<ContributionDTO> contributions = new PageImpl<>(
				List.of(new ContributionDTO(
						"1",
						USER_ID,
						"Stanley - Misr Station",
						"ستانلي - محطة مصر",
						"ROUTE",
						RevisionStatus.APPROVED,
						null,
						Instant.parse("2026-12-01T10:00:00Z"))),
				pageable, 1);
		when(contributionService.getMyContributions(USER_ID, pageable))
				.thenReturn(contributions);

		var response = controller.getMyContributions(authentication, pageable);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isSameAs(contributions);
		verify(contributionService).getMyContributions(USER_ID, pageable);
	}

	@Test
	void submitsRouteAsAuthenticatedUser() {
		var request = new RouteSubmissionRequest(
				"Stanley - Raml", null, null, null, VehicleType.MICROBUS,
				new java.math.BigDecimal("5.00"), 20, null,
				List.of(
						new LatLngDto(31.2, 29.9),
						new LatLngDto(31.3, 30.0)));
		var contribution = new ContributionDTO(
				"12", USER_ID, "Stanley - Raml", null, "ROUTE",
				RevisionStatus.UNDER_REVIEW, null,
				Instant.parse("2026-12-01T10:00:00Z"));
		when(routeSubmissionService.submit(USER_ID, request)).thenReturn(contribution);

		var response = controller.submitRoute(authentication, request);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(response.getBody()).isEqualTo(contribution);
		verify(routeSubmissionService).submit(USER_ID, request);
	}
}
