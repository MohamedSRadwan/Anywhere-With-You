package com.sweetpotato.anywherewithyou.favoriteplace.dto;

import org.locationtech.jts.geom.Coordinate;
import com.sweetpotato.anywherewithyou.favoriteplace.dto.validation.ValidCoordinate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateFavoritePlaceDTO(@NotBlank @Size(max = 100) String name,
		@NotNull @ValidCoordinate Coordinate location) {
}
