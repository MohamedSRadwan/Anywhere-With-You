package com.sweetpotato.anywherewithyou.contribution.mapper;

import org.mapstruct.Mapper;

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDisplayDTO;
import com.sweetpotato.anywherewithyou.contribution.dto.ContributionRequestDTO;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;

@Mapper(componentModel = "spring")
public interface ContributionMapper {
	// Currently all contributions come from route_revisions; keeping an explicit
	// type field lets the frontend render the right icon and leaves room for
	// future contribution types (e.g. suggestions or reports).
	String CONTRIBUTION_TYPE_ROUTE = "ROUTE";

	default ContributionRequestDTO toRequest(RouteRevision revision) {
		return new ContributionRequestDTO(
				String.valueOf(revision.getId()),
				revision.getAuthorId(),
				revision.getTitleEn(),
				revision.getTitleAr(),
				CONTRIBUTION_TYPE_ROUTE,
				revision.getStatus(),
				rejectionReason(revision),
				revision.getCreatedAt());
	}

	default ContributionDisplayDTO toDisplay(RouteRevision revision, String username) {
		return new ContributionDisplayDTO(
				String.valueOf(revision.getId()),
				username,
				revision.getTitleEn(),
				revision.getTitleAr(),
				CONTRIBUTION_TYPE_ROUTE,
				revision.getStatus(),
				rejectionReason(revision),
				revision.getCreatedAt());
	}

	// Guard against leaking a stale rejection reason if a revision is not
	// currently in the REJECTED state.
	private static String rejectionReason(RouteRevision revision) {
		return revision.getStatus() == RevisionStatus.REJECTED
				? revision.getRejectionReason()
				: null;
	}
}
