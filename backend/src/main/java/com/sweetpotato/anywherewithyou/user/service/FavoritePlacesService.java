package com.sweetpotato.anywherewithyou.user.service;

import java.util.List;
import java.util.UUID;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.repository.FavoritePlaceRepository;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;

@Service
public class FavoritePlacesService {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    private final FavoritePlaceRepository favoritePlaceRepository;
    private final UserRepository userRepository;

    public FavoritePlacesService(
            FavoritePlaceRepository favoritePlaceRepository,
            UserRepository userRepository) {
        this.favoritePlaceRepository = favoritePlaceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void addFavoritePlace(UUID userId, FavoritePlaceDTO favoritePlaceDTO) {
        if (favoritePlaceDTO.getName() == null || favoritePlaceDTO.getName().isBlank()
                || favoritePlaceDTO.getType() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Name and favorite place type are required");
        }

        User user = findUser(userId);
        FavoritePlace favoritePlace = FavoritePlace.builder()
                .user(user)
                .name(favoritePlaceDTO.getName())
                .location(toPoint(favoritePlaceDTO.getLocation()))
                .type(favoritePlaceDTO.getType())
                .build();

        favoritePlaceRepository.save(favoritePlace);
    }

    @Transactional
    public void deleteFavoritePlace(UUID userId, String favoritePlaceId) {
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
    public void updateFavoritePlace(UUID userId, FavoritePlaceDTO favoritePlaceDTO) {
        FavoritePlace favoritePlace = findFavoritePlace(userId, favoritePlaceDTO.getId());

        if (favoritePlaceDTO.getName() != null) {
            favoritePlace.setName(favoritePlaceDTO.getName());
        }
        if (favoritePlaceDTO.getLocation() != null) {
            favoritePlace.setLocation(toPoint(favoritePlaceDTO.getLocation()));
        }
        if (favoritePlaceDTO.getType() != null) {
            favoritePlace.setType(favoritePlaceDTO.getType());
        }
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private FavoritePlace findFavoritePlace(UUID userId, String favoritePlaceId) {
        if (favoritePlaceId == null || favoritePlaceId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A favorite place ID is required");
        }

        UUID id;
        try {
            id = UUID.fromString(favoritePlaceId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Favorite place ID must be a UUID");
        }

        return favoritePlaceRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Favorite place not found: " + favoritePlaceId));
    }

    private static Point toPoint(Coordinate coordinate) {
        if (coordinate == null || !Double.isFinite(coordinate.x) || !Double.isFinite(coordinate.y)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A valid favorite place location is required");
        }

        Point point = GEOMETRY_FACTORY.createPoint(
                new Coordinate(coordinate.x, coordinate.y));
        point.setSRID(4326);
        return point;
    }

}