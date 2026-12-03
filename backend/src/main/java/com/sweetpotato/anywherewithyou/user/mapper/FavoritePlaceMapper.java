package com.sweetpotato.anywherewithyou.user.mapper;

import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoritePlaceMapper {

    public FavoritePlaceDTO toResponse(FavoritePlace favoritePlace);
    public FavoritePlace toEntity(FavoritePlaceDTO favoritePlaceDTO);
}