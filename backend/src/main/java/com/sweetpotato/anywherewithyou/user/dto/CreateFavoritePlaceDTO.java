package com.sweetpotato.anywherewithyou.user.dto;

import org.locationtech.jts.geom.Coordinate;

import com.sweetpotato.anywherewithyou.user.dto.validation.ValidCoordinate;
import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateFavoritePlaceDTO(
        @NotBlank @Size(max = 255) String name,
        @NotNull @ValidCoordinate Coordinate location,
        @NotNull FavoritePlaceType type) {
}
