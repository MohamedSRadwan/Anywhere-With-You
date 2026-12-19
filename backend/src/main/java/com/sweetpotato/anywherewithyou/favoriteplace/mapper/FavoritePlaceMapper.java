package com.sweetpotato.anywherewithyou.favoriteplace.mapper;

import com.sweetpotato.anywherewithyou.favoriteplace.dto.CreateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.favoriteplace.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.favoriteplace.model.FavoritePlace;
import com.sweetpotato.anywherewithyou.user.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoritePlaceMapper {
	FavoritePlaceDTO toResponse(FavoritePlace favoritePlace);

	default FavoritePlace toEntity(CreateFavoritePlaceDTO favoritePlaceDTO,
			PointMapper pointMapper, User user) {
		FavoritePlace favoritePlace =
				FavoritePlace.builder().user(user).name(favoritePlaceDTO.name())
						.location(pointMapper.toPoint(favoritePlaceDTO.location())).build();

		return favoritePlace;
	}
}
