package com.sweetpotato.anywherewithyou.user.service;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.dto.CreateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.UpdateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.mapper.FavoritePlaceMapper;
import com.sweetpotato.anywherewithyou.user.mapper.PointMapper;
import com.sweetpotato.anywherewithyou.user.repository.FavoritePlaceRepository;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@Service
public class FavoritePlaceService {

    private final FavoritePlaceRepository favoritePlaceRepository;
    private final UserRepository userRepository;
    private final FavoritePlaceMapper favoritePlaceMapper;
    private final PointMapper pointMapper;

    public FavoritePlaceService(
            FavoritePlaceRepository favoritePlaceRepository,
            UserRepository userRepository,
            FavoritePlaceMapper favoritePlaceMapper,
            PointMapper pointMapper) {
        this.favoritePlaceRepository = favoritePlaceRepository;
        this.userRepository = userRepository;
        this.favoritePlaceMapper = favoritePlaceMapper;
        this.pointMapper = pointMapper;
    }

    @Transactional
    public void addFavoritePlace(UUID userId, CreateFavoritePlaceDTO favoritePlaceDTO) {
        User user = findUser(userId);
        FavoritePlace favoritePlace = FavoritePlace.builder()
                .user(user)
                .name(favoritePlaceDTO.name())
                .location(pointMapper.toPoint(favoritePlaceDTO.location()))
                .type(favoritePlaceDTO.type())
                .build();

        favoritePlaceRepository.save(favoritePlace);
    }

    @Transactional
    public void deleteFavoritePlace(UUID userId, UUID favoritePlaceId) {
        FavoritePlace favoritePlace = findFavoritePlace(userId, favoritePlaceId);
        favoritePlaceRepository.delete(favoritePlace);
    }

    @Transactional(readOnly = true)
    public List<FavoritePlaceDTO> getFavoritePlaces(UUID userId) {
        return favoritePlaceRepository.findAllByUser_IdOrderByNameAsc(userId)
                .stream()
                .map(favoritePlace -> favoritePlaceMapper.toResponse(favoritePlace))
                .toList();
    }

    @Transactional
    public void updateFavoritePlace(UUID userId, UpdateFavoritePlaceDTO favoritePlaceDTO) {
        FavoritePlace favoritePlace = findFavoritePlace(userId, favoritePlaceDTO.id());

        if (favoritePlaceDTO.name() != null) {
            favoritePlace.setName(favoritePlaceDTO.name());
        }
        if (favoritePlaceDTO.location() != null) {
            favoritePlace.setLocation(pointMapper.toPoint(favoritePlaceDTO.location()));
        }
        if (favoritePlaceDTO.type() != null) {
            favoritePlace.setType(favoritePlaceDTO.type());
        }
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private FavoritePlace findFavoritePlace(UUID userId, UUID favoritePlaceId) {
        return favoritePlaceRepository.findByIdAndUser_Id(favoritePlaceId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Favorite place not found: " + favoritePlaceId));
    }

}