package com.sweetpotato.anywherewithyou.contribution.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDisplayDTO;
import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.contribution.exception.ContributionAlreadyReviewedException;
import com.sweetpotato.anywherewithyou.contribution.mapper.ContributionMapper;
import com.sweetpotato.anywherewithyou.gesture.mapper.GestureMapper;
import com.sweetpotato.anywherewithyou.gesture.service.GestureService;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.Route;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ContributionServiceTest {
	private static final UUID USER_ID =
			UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");
	private static final UUID REVIEWER_ID =
			UUID.fromString("d0d8c9a2-1a9e-4b8d-8a0b-7f6f5a4e3c2b");
	private static final Instant CREATED_AT = Instant.parse("2026-12-01T10:00:00Z");

	@Mock
	private RouteRevisionRepository routeRevisionRepository;

	@Mock
	private RouteRepository routeRepository;

	@Mock
	private UserRepository userRepository;

	@Spy
	private ContributionMapper contributionMapper =
			new ContributionMapper(mock(GestureMapper.class));

	@Mock
	private GestureService gestureService;

	@InjectMocks
	private ContributionService service;

	@Test
	void mapsVisibleRouteRevisionsAndIncludesRejectionReasonOnlyForRejected() {
		var pageable = PageRequest.of(0, 10);
		Instant approvedTime = Instant.parse("2026-12-01T10:00:00Z");
		Instant rejectedTime = Instant.parse("2026-12-02T10:00:00Z");

		RouteRevision approved = RouteRevision.builder()
				.id(10L)
				.authorId(USER_ID)
				.titleEn("Stanley - Misr Station")
				.titleAr("ستانلي - محطة مصر")
				.status(RevisionStatus.APPROVED)
				.rejectionReason("stale reason should be omitted")
				.createdAt(approvedTime)
				.build();

		RouteRevision rejected = RouteRevision.builder()
				.id(11L)
				.authorId(USER_ID)
				.titleEn("Smouha - Mansheya")
				.titleAr("سموحة - المنشية")
				.status(RevisionStatus.REJECTED)
				.rejectionReason("Path does not follow road network")
				.createdAt(rejectedTime)
				.build();

		Page<RouteRevision> page =
				new PageImpl<>(List.of(rejected, approved), pageable, 2);
		when(routeRevisionRepository.findByAuthorIdAndStatusInOrderByCreatedAtDesc(
				USER_ID, ContributionService.VISIBLE_STATUSES, pageable))
				.thenReturn(page);

		Page<ContributionDTO> result = service.getMyContributions(USER_ID, pageable);

		assertThat(result.getTotalElements()).isEqualTo(2);
		assertThat(result.getContent()).containsExactly(
				new ContributionDTO(
						"11",
						USER_ID,
						"Smouha - Mansheya",
						"سموحة - المنشية",
						"ROUTE",
						RevisionStatus.REJECTED,
						"Path does not follow road network",
						rejectedTime),
				new ContributionDTO(
						"10",
						USER_ID,
						"Stanley - Misr Station",
						"ستانلي - محطة مصر",
						"ROUTE",
						RevisionStatus.APPROVED,
						null,
						approvedTime));
		verify(routeRevisionRepository).findByAuthorIdAndStatusInOrderByCreatedAtDesc(
				USER_ID, ContributionService.VISIBLE_STATUSES, pageable);
	}

	@Test
	void reviewQueueReplacesContributorIdWithUsername() {
		var pageable = PageRequest.of(0, 10);
		var path = new org.locationtech.jts.geom.GeometryFactory().createLineString(
				new org.locationtech.jts.geom.Coordinate[] {
						new org.locationtech.jts.geom.Coordinate(29.9, 31.2),
						new org.locationtech.jts.geom.Coordinate(30.0, 31.3)
				});
		RouteRevision revision = RouteRevision.builder()
				.id(21L)
				.authorId(USER_ID)
				.titleEn("Stanley - Raml")
				.status(RevisionStatus.UNDER_REVIEW)
				.path(path)
				.createdAt(CREATED_AT)
				.build();
		when(routeRevisionRepository.findByStatusOrderByCreatedAtDesc(
				RevisionStatus.UNDER_REVIEW, pageable))
				.thenReturn(new PageImpl<>(List.of(revision), pageable, 1));
		when(userRepository.findAllById(List.of(USER_ID)))
				.thenReturn(List.of(User.builder().id(USER_ID).name("Mona Khaled").build()));

		Page<ContributionDisplayDTO> result = service.getContributionsForReview(
				RevisionStatus.UNDER_REVIEW, pageable);

		assertThat(result.getContent()).containsExactly(new ContributionDisplayDTO(
				"21",
				"Mona Khaled",
				"Stanley - Raml",
				null,
				"ROUTE",
				RevisionStatus.UNDER_REVIEW,
				null,
				CREATED_AT,
				null,
				List.of(new GeoPoint(31.2, 29.9), new GeoPoint(31.3, 30.0))));
	}

	@Test
	void applyApprovesRevisionAndMakesItCurrent() {
		var path = new org.locationtech.jts.geom.GeometryFactory().createLineString(
				new org.locationtech.jts.geom.Coordinate[] {
						new org.locationtech.jts.geom.Coordinate(29.9, 31.2),
						new org.locationtech.jts.geom.Coordinate(30.0, 31.3)
				});
		Route route = Route.builder().id(7L).contributorId(USER_ID).build();
		RouteRevision revision = RouteRevision.builder()
				.id(21L)
				.route(route)
				.authorId(USER_ID)
				.titleEn("Stanley - Raml")
				.status(RevisionStatus.UNDER_REVIEW)
				.path(path)
				.createdAt(CREATED_AT)
				.build();
		when(routeRevisionRepository.findById(21L)).thenReturn(Optional.of(revision));
		when(routeRevisionRepository.save(revision)).thenReturn(revision);
		when(userRepository.findById(USER_ID))
				.thenReturn(Optional.of(User.builder().id(USER_ID).name("Mona Khaled").build()));

		ContributionDisplayDTO result = service.applyContribution(REVIEWER_ID, 21L);

		assertThat(revision.getStatus()).isEqualTo(RevisionStatus.APPROVED);
		assertThat(revision.getReviewerId()).isEqualTo(REVIEWER_ID);
		assertThat(revision.getReviewedAt()).isNotNull();
		assertThat(route.getCurrentRevision()).isSameAs(revision);
		assertThat(result.status()).isEqualTo(RevisionStatus.APPROVED);
		verify(routeRepository).save(route);
	}

	@Test
	void rejectStoresReasonAndLeavesRouteUnchanged() {
		Route route = Route.builder().id(7L).contributorId(USER_ID).build();
		RouteRevision revision = RouteRevision.builder()
				.id(21L)
				.route(route)
				.authorId(USER_ID)
				.titleEn("Stanley - Raml")
				.status(RevisionStatus.UNDER_REVIEW)
				.createdAt(CREATED_AT)
				.build();
		when(routeRevisionRepository.findById(21L)).thenReturn(Optional.of(revision));
		when(routeRevisionRepository.save(revision)).thenReturn(revision);
		when(userRepository.findById(USER_ID))
				.thenReturn(Optional.of(User.builder().id(USER_ID).name("Mona Khaled").build()));

		ContributionDisplayDTO result = service.rejectContribution(
				REVIEWER_ID, 21L, "Path is not accurate");

		assertThat(revision.getStatus()).isEqualTo(RevisionStatus.REJECTED);
		assertThat(revision.getRejectionReason()).isEqualTo("Path is not accurate");
		assertThat(revision.getReviewerId()).isEqualTo(REVIEWER_ID);
		assertThat(route.getCurrentRevision()).isNull();
		assertThat(result.rejectionReason()).isEqualTo("Path is not accurate");
		verify(routeRepository, never()).save(any());
	}

	@Test
	void rejectsReviewOfMissingContribution() {
		when(routeRevisionRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.applyContribution(REVIEWER_ID, 99L))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void rejectsReviewOfAlreadyReviewedContribution() {
		RouteRevision revision = RouteRevision.builder()
				.id(21L)
				.authorId(USER_ID)
				.status(RevisionStatus.APPROVED)
				.build();
		when(routeRevisionRepository.findById(21L)).thenReturn(Optional.of(revision));

		assertThatThrownBy(() -> service.rejectContribution(REVIEWER_ID, 21L, "late"))
				.isInstanceOf(ContributionAlreadyReviewedException.class);
	}
}
