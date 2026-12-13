package com.sweetpotato.anywherewithyou.route.mapper;

import org.mapstruct.Mapper;
import com.sweetpotato.anywherewithyou.route.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.model.RouteRevision;
import com.sweetpotato.anywherewithyou.route.model.RouteRevisionStatus;

@Mapper(componentModel = "spring")
public interface ContributionMapper {
	// Currently all contributions come from route_revisions; keeping an explicit
	// type field lets the frontend render the right icon and leaves room for
	// future contribution types (e.g. suggestions or reports).
	String CONTRIBUTION_TYPE_ROUTE = "ROUTE";

	default ContributionDTO toResponse(RouteRevision revision) {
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
