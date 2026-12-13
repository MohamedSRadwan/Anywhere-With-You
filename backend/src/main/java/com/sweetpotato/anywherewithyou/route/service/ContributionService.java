package com.sweetpotato.anywherewithyou.route.service;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.route.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.model.RouteRevision;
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

	// Currently all contributions come from route_revisions; keeping an explicit
	// type field lets the frontend render the right icon and leaves room for
	// future contribution types (e.g. suggestions or reports).
	private static final String CONTRIBUTION_TYPE_ROUTE = "ROUTE";

	private final RouteRevisionRepository routeRevisionRepository;

	public ContributionService(RouteRevisionRepository routeRevisionRepository) {
		this.routeRevisionRepository = routeRevisionRepository;
	}

	// Read-only transaction avoids unnecessary Hibernate dirty-checking overhead.
	@Transactional(readOnly = true)
	public Page<ContributionDTO> getMyContributions(UUID userId, Pageable pageable) {
		return routeRevisionRepository
				.findByAuthorIdAndStatusInOrderByCreatedAtDesc(
						userId, VISIBLE_STATUSES, pageable)
				.map(this::toDto);
	}

	private ContributionDTO toDto(RouteRevision revision) {
		// Guard against leaking a stale rejection reason if a revision is not
		// currently in the REJECTED state.
		String rejectionReason = revision.getStatus() == RouteRevisionStatus.REJECTED
				? revision.getRejectionReason()
				: null;

		return new ContributionDTO(
				String.valueOf(revision.getId()),
				revision.getTitleEn(),
				revision.getTitleAr(),
				CONTRIBUTION_TYPE_ROUTE,
				revision.getStatus(),
				rejectionReason,
				revision.getCreatedAt());
	}
}
