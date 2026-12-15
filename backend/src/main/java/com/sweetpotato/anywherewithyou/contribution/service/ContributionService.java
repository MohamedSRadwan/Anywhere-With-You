package com.sweetpotato.anywherewithyou.contribution.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDisplayDTO;
import com.sweetpotato.anywherewithyou.contribution.dto.ContributionRequestDTO;
import com.sweetpotato.anywherewithyou.contribution.exception.ContributionAlreadyReviewedException;
import com.sweetpotato.anywherewithyou.contribution.mapper.ContributionMapper;
import com.sweetpotato.anywherewithyou.road.model.Road;
import com.sweetpotato.anywherewithyou.road.model.RoadType;
import com.sweetpotato.anywherewithyou.road.repository.RoadRepository;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.Route;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@Service
public class ContributionService {
	// Only submitted/reviewed revisions belong on the contributions feedback page;
	// DRAFT and WITHDRAWN revisions are intentionally excluded.
	static final List<RevisionStatus> VISIBLE_STATUSES = List.of(
			RevisionStatus.APPROVED,
			RevisionStatus.UNDER_REVIEW,
			RevisionStatus.REJECTED);

	static final String UNKNOWN_CONTRIBUTOR = "Unknown contributor";

	private final RouteRevisionRepository routeRevisionRepository;
	private final RouteRepository routeRepository;
	private final RoadRepository roadRepository;
	private final UserRepository userRepository;
	private final ContributionMapper contributionMapper;

	public ContributionService(
			RouteRevisionRepository routeRevisionRepository,
			RouteRepository routeRepository,
			RoadRepository roadRepository,
			UserRepository userRepository,
			ContributionMapper contributionMapper) {
		this.routeRevisionRepository = routeRevisionRepository;
		this.routeRepository = routeRepository;
		this.roadRepository = roadRepository;
		this.userRepository = userRepository;
		this.contributionMapper = contributionMapper;
	}

	// Read-only transaction avoids unnecessary Hibernate dirty-checking overhead.
	@Transactional(readOnly = true)
	public Page<ContributionRequestDTO> getMyContributions(UUID userId, Pageable pageable) {
		return routeRevisionRepository
				.findByAuthorIdAndStatusInOrderByCreatedAtDesc(
						userId, VISIBLE_STATUSES, pageable)
				.map(contributionMapper::toRequest);
	}

	/**
	 * Review queue for admins and moderators. Defaults to pending
	 * ({@link RevisionStatus#UNDER_REVIEW}) contributions when no status is given.
	 */
	@Transactional(readOnly = true)
	public Page<ContributionDisplayDTO> getContributionsForReview(
			RevisionStatus status, Pageable pageable) {
		Page<RouteRevision> revisions = routeRevisionRepository
				.findByStatusOrderByCreatedAtDesc(status, pageable);
		Map<UUID, String> usernames = usernamesByAuthorId(revisions.getContent());
		return revisions.map(revision -> contributionMapper.toDisplay(
				revision,
				usernames.getOrDefault(revision.getAuthorId(), UNKNOWN_CONTRIBUTOR)));
	}

	/**
	 * Approves a contribution: the reviewed revision becomes the current,
	 * APPROVED revision of its route and its traced path is persisted as a road.
	 */
	@Transactional
	public ContributionDisplayDTO applyContribution(UUID reviewerId, Long revisionId) {
		RouteRevision revision = requirePendingRevision(revisionId);

		revision.setStatus(RevisionStatus.APPROVED);
		revision.setRejectionReason(null);
		revision.setReviewerId(reviewerId);
		revision.setReviewedAt(Instant.now());
		RouteRevision approved = routeRevisionRepository.save(revision);

		Route route = approved.getRoute();
		route.setCurrentRevision(approved);
		routeRepository.save(route);

		saveRoad(approved);

		return contributionMapper.toDisplay(approved, usernameOf(approved.getAuthorId()));
	}

	/**
	 * Rejects a contribution with a mandatory reason, leaving the route and its
	 * current revision untouched.
	 */
	@Transactional
	public ContributionDisplayDTO rejectContribution(
			UUID reviewerId, Long revisionId, String reason) {
		RouteRevision revision = requirePendingRevision(revisionId);

		revision.setStatus(RevisionStatus.REJECTED);
		revision.setRejectionReason(reason);
		revision.setReviewerId(reviewerId);
		revision.setReviewedAt(Instant.now());
		RouteRevision rejected = routeRevisionRepository.save(revision);

		return contributionMapper.toDisplay(rejected, usernameOf(rejected.getAuthorId()));
	}

	private RouteRevision requirePendingRevision(Long revisionId) {
		RouteRevision revision = routeRevisionRepository.findById(revisionId)
				.orElseThrow(() -> new ResourceNotFoundException("Contribution not found."));
		if (revision.getStatus() != RevisionStatus.UNDER_REVIEW) {
			throw new ContributionAlreadyReviewedException(
					"This contribution has already been reviewed.");
		}
		return revision;
	}

	// Persist the approved path as a road so it can be rendered by the road tiles.
	// Contributed roads have no OSM id, so a stable synthetic negative id is used.
	private void saveRoad(RouteRevision revision) {
		if (revision.getPath() == null) {
			return;
		}
		long osmId = -revision.getId();
		if (roadRepository.existsById(osmId)) {
			return;
		}
		roadRepository.save(Road.builder()
				.osmId(osmId)
				.nameEn(revision.getTitleEn())
				.nameAr(revision.getTitleAr())
				.type(RoadType.OTHER)
				.geom(revision.getPath())
				.build());
	}

	private Map<UUID, String> usernamesByAuthorId(List<RouteRevision> revisions) {
		List<UUID> authorIds = revisions.stream()
				.map(RouteRevision::getAuthorId)
				.distinct()
				.toList();
		return userRepository.findAllById(authorIds).stream()
				.collect(Collectors.toMap(User::getId, User::getName));
	}

	private String usernameOf(UUID authorId) {
		return userRepository.findById(authorId)
				.map(User::getName)
				.orElse(UNKNOWN_CONTRIBUTOR);
	}
}
