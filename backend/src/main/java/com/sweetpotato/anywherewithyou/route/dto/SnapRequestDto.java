package com.sweetpotato.anywherewithyou.route.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record SnapRequestDto(
		@NotEmpty @Size(min = 2, max = 10000) List<@Valid LatLngDto> points) {

}
