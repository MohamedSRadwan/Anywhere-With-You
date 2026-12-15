package com.sweetpotato.anywherewithyou.contribution.dto;

import java.time.Instant;
import java.util.UUID;

import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;

/**
 * Payload for a route contribution as it moves between the client and the
 * contribution module.
 *
 * <ul>
 *   <li>{@code id} is serialized as a String so the client can treat IDs
 *       uniformly even if other contribution types are added later.</li>
 *   <li>{@code contributorId} identifies the user that submitted the
 *       contribution.</li>
 *   <li>Both {@code titleEn} and {@code titleAr} are returned so the mobile
 *       app can pick the right title for the user's current locale.</li>
 *   <li>{@code rejectionReason} is only populated when {@code status} is
 *       {@link RevisionStatus#REJECTED}.</li>
 * </ul>
 */
public record ContributionRequestDTO(
		String id,
		UUID contributorId,
		String titleEn,
		String titleAr,
		String type,
		RevisionStatus status,
		String rejectionReason,
		Instant createdAt) {
}
