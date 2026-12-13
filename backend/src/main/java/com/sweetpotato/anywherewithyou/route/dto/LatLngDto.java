package com.sweetpotato.anywherewithyou.route.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record LatLngDto(@NotNull Double lat, @NotNull Double lng) {
	@AssertTrue(message = "coordinates must be within valid latitude and longitude ranges")
	public boolean isWithinCoordinateBounds() {
		return lat == null || lng == null
				|| (Double.isFinite(lat) && lat >= -90 && lat <= 90
						&& Double.isFinite(lng) && lng >= -180 && lng <= 180);
	}
}
