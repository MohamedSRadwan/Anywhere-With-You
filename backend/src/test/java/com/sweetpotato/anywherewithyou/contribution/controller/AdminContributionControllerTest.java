package com.sweetpotato.anywherewithyou.contribution.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.lenient;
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

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDisplayDTO;
import com.sweetpotato.anywherewithyou.contribution.dto.RejectContributionRequest;
import com.sweetpotato.anywherewithyou.contribution.service.ContributionService;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;

@ExtendWith(MockitoExtension.class)
class AdminContributionControllerTest {
	private static final UUID REVIEWER_ID =
			UUID.fromString("d0d8c9a2-1a9e-4b8d-8a0b-7f6f5a4e3c2b");

	@Mock
	private ContributionService contributionService;

	@Mock
	private Authentication authentication;

	@InjectMocks
	private AdminContributionController controller;

	@BeforeEach
	void setUp() {
		lenient().when(authentication.getName()).thenReturn(REVIEWER_ID.toString());
	}

	@Test
	void listsPendingContributions() {
		var pageable = PageRequest.of(0, 10);
		Page<ContributionDisplayDTO> page = new PageImpl<>(
				List.of(display(RevisionStatus.UNDER_REVIEW, null)), pageable, 1);
		when(contributionService.getContributionsForReview(
				RevisionStatus.UNDER_REVIEW, pageable)).thenReturn(page);

		var response = controller.getContributions(RevisionStatus.UNDER_REVIEW, pageable);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isSameAs(page);
	}

	@Test
	void appliesContributionAsReviewer() {
		ContributionDisplayDTO applied = display(RevisionStatus.APPROVED, null);
		when(contributionService.applyContribution(REVIEWER_ID, 21L)).thenReturn(applied);

		var response = controller.applyContribution(authentication, 21L);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isEqualTo(applied);
		verify(contributionService).applyContribution(REVIEWER_ID, 21L);
	}

	@Test
	void rejectsContributionWithReasonAsReviewer() {
		ContributionDisplayDTO rejected =
				display(RevisionStatus.REJECTED, "Path is not accurate");
		when(contributionService.rejectContribution(
				REVIEWER_ID, 21L, "Path is not accurate")).thenReturn(rejected);

		var response = controller.rejectContribution(
				authentication, 21L, new RejectContributionRequest("Path is not accurate"));

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isEqualTo(rejected);
		verify(contributionService).rejectContribution(
				REVIEWER_ID, 21L, "Path is not accurate");
	}

	private static ContributionDisplayDTO display(
			RevisionStatus status, String rejectionReason) {
		return new ContributionDisplayDTO(
				"21",
				"Mona Khaled",
				"Stanley - Raml",
				null,
				"ROUTE",
				status,
				rejectionReason,
				Instant.parse("2026-12-01T10:00:00Z"),
				null,
				List.of(new GeoPoint(31.2, 29.9), new GeoPoint(31.3, 30.0)));
	}
}
