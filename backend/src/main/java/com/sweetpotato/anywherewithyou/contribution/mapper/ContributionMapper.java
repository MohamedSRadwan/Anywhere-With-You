package com.sweetpotato.anywherewithyou.contribution.mapper;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDisplayDTO;
import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.mapper.GestureMapper;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;

@RequiredArgsConstructor
@Component
public class ContributionMapper {
	// Currently all contributions come from route_revisions; keeping an explicit
	// type field lets the frontend render the right icon and leaves room for
	// future contribution types (e.g. suggestions or reports).
	String CONTRIBUTION_TYPE_ROUTE = "ROUTE";

	private final GestureMapper gestureMapper;

	public ContributionDTO toRequest(RouteRevision revision) {
		return new ContributionDTO(String.valueOf(revision.getId()),
				revision.getAuthorId(), revision.getTitleEn(), revision.getTitleAr(),
				CONTRIBUTION_TYPE_ROUTE, revision.getStatus(),
				rejectionReason(revision), revision.getCreatedAt());
	}

	public ContributionDisplayDTO toDisplay(RouteRevision revision,
			String username) {
		GestureDTO gesture = revision.getGesture() == null ? null
				: gestureMapper.toDto(revision.getGesture(), true);
		return new ContributionDisplayDTO(String.valueOf(revision.getId()),
				username, revision.getTitleEn(), revision.getTitleAr(),
				CONTRIBUTION_TYPE_ROUTE, revision.getStatus(),
				rejectionReason(revision), revision.getCreatedAt(), gesture);
	}

	// Guard against leaking a stale rejection reason if a revision is not
	// currently in the REJECTED state.
	private static String rejectionReason(RouteRevision revision) {
		return revision.getStatus() == RevisionStatus.REJECTED
				? revision.getRejectionReason()
				: null;
	}
}
