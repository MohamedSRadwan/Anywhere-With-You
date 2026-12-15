package com.sweetpotato.anywherewithyou.contribution.controller;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionRequestDTO;
import com.sweetpotato.anywherewithyou.contribution.service.ContributionService;
import com.sweetpotato.anywherewithyou.route.dto.RouteSubmissionRequest;
import com.sweetpotato.anywherewithyou.route.service.RouteSubmissionService;

import jakarta.validation.Valid;

// Scoped under /users/contributions to match /users/profile and /users/favorites.
@RestController
@RequestMapping("/users/contributions")
public class ContributionController {
	private static final Logger logger =
			LoggerFactory.getLogger(ContributionController.class);

	private final ContributionService contributionService;
	private final RouteSubmissionService routeSubmissionService;

	public ContributionController(
			ContributionService contributionService,
			RouteSubmissionService routeSubmissionService) {
		this.contributionService = contributionService;
		this.routeSubmissionService = routeSubmissionService;
	}

	@GetMapping
	public ResponseEntity<Page<ContributionRequestDTO>> getMyContributions(
			Authentication authentication, Pageable pageable) {
		// Always derive the user ID from the verified JWT principal rather than a
		// request parameter so users can only ever view their own contributions.
		UUID userId = UUID.fromString(authentication.getName());
		logger.info("Fetching contributions for user {}", userId);
		return ResponseEntity.ok(
				contributionService.getMyContributions(userId, pageable));
	}

	@PostMapping
	public ResponseEntity<ContributionRequestDTO> submitRoute(
			Authentication authentication,
			@Valid @RequestBody RouteSubmissionRequest request) {
		UUID userId = UUID.fromString(authentication.getName());
		ContributionRequestDTO contribution = routeSubmissionService.submit(userId, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(contribution);
	}
}
