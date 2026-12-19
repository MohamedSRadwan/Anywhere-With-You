package com.sweetpotato.anywherewithyou.contribution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body for rejecting a contribution. A reason is mandatory so the contributor
 * always knows why their submission was turned down.
 */
public record RejectContributionRequest(
		@NotBlank @Size(max = 1000) String reason) {
}
