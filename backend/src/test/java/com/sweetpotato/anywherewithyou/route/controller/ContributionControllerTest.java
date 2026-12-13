package com.sweetpotato.anywherewithyou.route.controller;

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
import com.sweetpotato.anywherewithyou.route.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.dto.RoutePathPointDto;
import com.sweetpotato.anywherewithyou.route.dto.RouteSubmissionRequest;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.route.service.ContributionService;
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
				"Stanley - Raml", null, null, null, "MICROBUS",
				new java.math.BigDecimal("5.00"), 20,
				List.of(
						new RoutePathPointDto(
								new java.math.BigDecimal("31.2"),
								new java.math.BigDecimal("29.9")),
						new RoutePathPointDto(
								new java.math.BigDecimal("31.3"),
								new java.math.BigDecimal("30.0"))));
		var contribution = new ContributionDTO(
				"12", "Stanley - Raml", null, "ROUTE",
				RevisionStatus.UNDER_REVIEW, null,
				Instant.parse("2026-12-01T10:00:00Z"));
		when(routeSubmissionService.submit(USER_ID, request)).thenReturn(contribution);

		var response = controller.submitRoute(authentication, request);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(response.getBody()).isEqualTo(contribution);
		verify(routeSubmissionService).submit(USER_ID, request);
	}
}
