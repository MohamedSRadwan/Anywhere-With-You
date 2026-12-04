package com.sweetpotato.anywherewithyou.user.mapper;

import com.sweetpotato.anywherewithyou.user.dto.CreateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;
import com.sweetpotato.anywherewithyou.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoritePlaceMapper {

    FavoritePlaceDTO toResponse(FavoritePlace favoritePlace);
    default FavoritePlace toEntity(
            CreateFavoritePlaceDTO favoritePlaceDTO, PointMapper pointMapper, User user) {
        FavoritePlace favoritePlace = new FavoritePlace();
        favoritePlace.setUser(user);
        favoritePlace.setName(favoritePlaceDTO.name());
        favoritePlace.setLocation(pointMapper.toPoint(favoritePlaceDTO.location()));
        favoritePlace.setType(favoritePlaceDTO.type());
        return favoritePlace;
    }
}