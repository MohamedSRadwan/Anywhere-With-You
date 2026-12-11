package com.sweetpotato.anywherewithyou.route.dto;

import java.util.List;

import jakarta.validation.constraints.Size;

public record SnapRequestDto(@Size(min = 2) List<LatLngDto> points) {

}
