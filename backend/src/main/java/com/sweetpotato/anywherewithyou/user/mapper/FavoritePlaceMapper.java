package com.sweetpotato.anywherewithyou.user.mapper;

import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoritePlaceMapper {

    FavoritePlaceDTO toResponse(FavoritePlace favoritePlace);
}