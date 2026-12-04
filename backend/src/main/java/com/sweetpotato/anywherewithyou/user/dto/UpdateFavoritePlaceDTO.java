package com.sweetpotato.anywherewithyou.user.dto;

import java.util.UUID;

import org.locationtech.jts.geom.Coordinate;

import com.sweetpotato.anywherewithyou.user.dto.validation.ValidCoordinate;
import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateFavoritePlaceDTO(
        @NotNull UUID id,
        @Pattern(regexp = ".*\\S.*") @Size(max = 255) String name,
        @ValidCoordinate Coordinate location,
        FavoritePlaceType type) {
}
