package com.sweetpotato.anywherewithyou.route.controller;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sweetpotato.anywherewithyou.route.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.service.ContributionService;

// Scoped under /users/contributions to match /users/profile and /users/favorites.
@RestController
@RequestMapping("/users/contributions")
public class ContributionController {
	private static final Logger logger =
			LoggerFactory.getLogger(ContributionController.class);

	private final ContributionService contributionService;

	public ContributionController(ContributionService contributionService) {
		this.contributionService = contributionService;
	}

	@GetMapping
	public ResponseEntity<Page<ContributionDTO>> getMyContributions(
			Authentication authentication, Pageable pageable) {
		// Always derive the user ID from the verified JWT principal rather than a
		// request parameter so users can only ever view their own contributions.
		UUID userId = UUID.fromString(authentication.getName());
		logger.info("Fetching contributions for user {}", userId);
		return ResponseEntity.ok(
				contributionService.getMyContributions(userId, pageable));
	}
}
