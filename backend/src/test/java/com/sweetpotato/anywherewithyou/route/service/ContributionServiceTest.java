package com.sweetpotato.anywherewithyou.route.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.time.Instant;
import java.util.List;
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
import com.sweetpotato.anywherewithyou.route.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.mapper.ContributionMapper;
import com.sweetpotato.anywherewithyou.route.model.RouteRevision;
import com.sweetpotato.anywherewithyou.route.model.RouteRevisionStatus;
import com.sweetpotato.anywherewithyou.route.repository.RouteRevisionRepository;

@ExtendWith(MockitoExtension.class)
class ContributionServiceTest {
	private static final UUID USER_ID =
			UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");

	@Mock
	private RouteRevisionRepository routeRevisionRepository;

	@Spy
	private ContributionMapper contributionMapper = new ContributionMapper() {};

	@InjectMocks
	private ContributionService service;

	@Test
	void mapsVisibleRouteRevisionsAndIncludesRejectionReasonOnlyForRejected() {
		var pageable = PageRequest.of(0, 10);
		Instant approvedTime = Instant.parse("2026-12-01T10:00:00Z");
		Instant rejectedTime = Instant.parse("2026-12-02T10:00:00Z");

		RouteRevision approved = RouteRevision.builder()
				.id(10L)
				.titleEn("Stanley - Misr Station")
				.titleAr("ستانلي - محطة مصر")
				.status(RouteRevisionStatus.APPROVED)
				.rejectionReason("stale reason should be omitted")
				.createdAt(approvedTime)
				.build();

		RouteRevision rejected = RouteRevision.builder()
				.id(11L)
				.titleEn("Smouha - Mansheya")
				.titleAr("سموحة - المنشية")
				.status(RouteRevisionStatus.REJECTED)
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
						"Smouha - Mansheya",
						"سموحة - المنشية",
						"ROUTE",
						RouteRevisionStatus.REJECTED,
						"Path does not follow road network",
						rejectedTime),
				new ContributionDTO(
						"10",
						"Stanley - Misr Station",
						"ستانلي - محطة مصر",
						"ROUTE",
						RouteRevisionStatus.APPROVED,
						null,
						approvedTime));
		verify(routeRevisionRepository).findByAuthorIdAndStatusInOrderByCreatedAtDesc(
				USER_ID, ContributionService.VISIBLE_STATUSES, pageable);
	}
}
