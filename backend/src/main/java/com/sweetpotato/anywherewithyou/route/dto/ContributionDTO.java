package com.sweetpotato.anywherewithyou.route.dto;

import java.time.Instant;
import com.sweetpotato.anywherewithyou.route.model.RouteRevisionStatus;

/**
 * Response payload for a single item on the contributor's "My Contributions"
 * page.
 *
 * <ul>
 *   <li>{@code id} is serialized as a String so the client can treat IDs
 *       uniformly even if other contribution types are added later.</li>
 *   <li>Both {@code titleEn} and {@code titleAr} are returned so the mobile
 *       app can pick the right title for the user's current locale.</li>
 *   <li>{@code rejectionReason} is only populated when {@code status} is
 *       {@link RouteRevisionStatus#REJECTED}.</li>
 * </ul>
 */
public record ContributionDTO(
		String id,
		String titleEn,
		String titleAr,
		String type,
		RouteRevisionStatus status,
		String rejectionReason,
		Instant createdAt) {
}
