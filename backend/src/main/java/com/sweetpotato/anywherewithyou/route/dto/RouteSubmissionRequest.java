package com.sweetpotato.anywherewithyou.route.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

public record RouteSubmissionRequest(
		@Size(max = 200) String titleEn,
		@Size(max = 200) String titleAr,
		@Size(max = 10000) String descriptionEn,
		@Size(max = 10000) String descriptionAr,
		@NotNull VehicleType vehicleType,
		@NotNull @DecimalMin("0.00") @Digits(integer = 6, fraction = 2) BigDecimal fare,
		@NotNull @Positive Integer durationMin,
		Long gestureId,
		@NotEmpty @Size(min = 2, max = 10000) List<@Valid LatLngDto> path) {
}
