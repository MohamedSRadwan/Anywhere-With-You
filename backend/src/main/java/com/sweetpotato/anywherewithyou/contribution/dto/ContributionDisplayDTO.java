package com.sweetpotato.anywherewithyou.contribution.dto;

import java.time.Instant;
import java.util.List;

import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;

/**
 * Contribution payload shown to admins and moderators in the review queue.
 *
 * <p>
 * Unlike {@link ContributionDTO}, this exposes the contributor's username
 * instead of their internal id so reviewers never deal with raw account
 * identifiers.
 * </p>
 */
public record ContributionDisplayDTO(String id, String username, String titleEn,
		String titleAr, String type, RevisionStatus status, String rejectionReason,
		Instant createdAt, GestureDTO gesture, List<GeoPoint> path) {
}
