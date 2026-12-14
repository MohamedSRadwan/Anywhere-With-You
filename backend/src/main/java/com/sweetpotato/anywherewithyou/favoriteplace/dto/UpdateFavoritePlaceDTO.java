package com.sweetpotato.anywherewithyou.favoriteplace.dto;

import org.locationtech.jts.geom.Coordinate;
import com.sweetpotato.anywherewithyou.favoriteplace.dto.validation.ValidCoordinate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateFavoritePlaceDTO(@NotNull Long id,
		@Pattern(regexp = ".*\\S.*") @Size(max = 100) String name,
		@ValidCoordinate Coordinate location) {
}
