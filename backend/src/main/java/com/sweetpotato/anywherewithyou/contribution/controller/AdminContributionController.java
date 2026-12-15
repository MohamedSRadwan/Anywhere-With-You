package com.sweetpotato.anywherewithyou.contribution.controller;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDisplayDTO;
import com.sweetpotato.anywherewithyou.contribution.dto.RejectContributionRequest;
import com.sweetpotato.anywherewithyou.contribution.service.ContributionService;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;

import jakarta.validation.Valid;

/**
 * Admin/moderator review endpoints for route contributions. Pending
 * contributions can be applied (the route becomes visible) or rejected with a
 * reason.
 */
@RestController
@RequestMapping("/admin/contributions")
@PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
public class AdminContributionController {
	private static final Logger logger =
			LoggerFactory.getLogger(AdminContributionController.class);

	private final ContributionService contributionService;

	public AdminContributionController(ContributionService contributionService) {
		this.contributionService = contributionService;
	}

	@GetMapping
	public ResponseEntity<Page<ContributionDisplayDTO>> getContributions(
			@RequestParam(defaultValue = "UNDER_REVIEW") RevisionStatus status,
			Pageable pageable) {
		logger.info("Fetching {} contributions for review", status);
		return ResponseEntity.ok(
				contributionService.getContributionsForReview(status, pageable));
	}

	@PostMapping("/{contributionId}/apply")
	public ResponseEntity<ContributionDisplayDTO> applyContribution(
			Authentication authentication, @PathVariable Long contributionId) {
		UUID reviewerId = UUID.fromString(authentication.getName());
		logger.info("Applying contribution {} by reviewer {}", contributionId, reviewerId);
		return ResponseEntity.ok(
				contributionService.applyContribution(reviewerId, contributionId));
	}

	@PostMapping("/{contributionId}/reject")
	public ResponseEntity<ContributionDisplayDTO> rejectContribution(
			Authentication authentication,
			@PathVariable Long contributionId,
			@Valid @RequestBody RejectContributionRequest request) {
		UUID reviewerId = UUID.fromString(authentication.getName());
		logger.info("Rejecting contribution {} by reviewer {}", contributionId, reviewerId);
		return ResponseEntity.ok(contributionService.rejectContribution(
				reviewerId, contributionId, request.reason()));
	}
}
