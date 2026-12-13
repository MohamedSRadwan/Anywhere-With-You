package com.sweetpotato.anywherewithyou.route.service;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.route.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.mapper.ContributionMapper;
import com.sweetpotato.anywherewithyou.route.model.RouteRevisionStatus;
import com.sweetpotato.anywherewithyou.route.repository.RouteRevisionRepository;

@Service
public class ContributionService {
	// Only submitted/reviewed revisions belong on the contributions feedback page;
	// DRAFT and WITHDRAWN revisions are intentionally excluded.
	static final List<RouteRevisionStatus> VISIBLE_STATUSES = List.of(
			RouteRevisionStatus.APPROVED,
			RouteRevisionStatus.UNDER_REVIEW,
			RouteRevisionStatus.REJECTED);

	private final RouteRevisionRepository routeRevisionRepository;
	private final ContributionMapper contributionMapper;

	public ContributionService(
			RouteRevisionRepository routeRevisionRepository,
			ContributionMapper contributionMapper) {
		this.routeRevisionRepository = routeRevisionRepository;
		this.contributionMapper = contributionMapper;
	}

	// Read-only transaction avoids unnecessary Hibernate dirty-checking overhead.
	@Transactional(readOnly = true)
	public Page<ContributionDTO> getMyContributions(UUID userId, Pageable pageable) {
		return routeRevisionRepository
				.findByAuthorIdAndStatusInOrderByCreatedAtDesc(
						userId, VISIBLE_STATUSES, pageable)
				.map(contributionMapper::toResponse);
	}
}
