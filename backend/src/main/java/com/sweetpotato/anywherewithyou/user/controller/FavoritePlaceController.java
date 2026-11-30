package com.sweetpotato.anywherewithyou.user.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.service.FavoritePlacesService;


@RestController
@RequestMapping("/users/favorites")
public class FavoritePlaceController {
    private final FavoritePlacesService favoritePlacesService;
    private static final Logger logger = LoggerFactory.getLogger(FavoritePlaceController.class);

    public FavoritePlaceController(FavoritePlacesService favoritePlacesService) {
        this.favoritePlacesService = favoritePlacesService;
    }

    @GetMapping
    public ResponseEntity<?> getFavoritePlaces() {
        this.logger.info("Fetching favorite places");
        return ResponseEntity.ok(favoritePlacesService.getFavoritePlaces());
    }

    @PostMapping
    public ResponseEntity<?> addFavoritePlace(@RequestBody FavoritePlaceDTO favoritePlaceDTO) {
        this.logger.info("Adding favorite place");
        favoritePlacesService.addFavoritePlace(favoritePlaceDTO);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{favoritePlaceId}")
    public ResponseEntity<?> deleteFavoritePlace(@PathVariable String favoritePlaceId) {
        this.logger.info("Deleting favorite place with ID: {}", favoritePlaceId);
        favoritePlacesService.deleteFavoritePlace(favoritePlaceId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping
    public ResponseEntity<?> updateFavoritePlace(@RequestBody FavoritePlaceDTO favoritePlaceDTO) {
        this.logger.info("Updating favorite place with ID: {}", favoritePlaceDTO.getId());
        favoritePlacesService.updateFavoritePlace(favoritePlaceDTO);
        return ResponseEntity.ok().build();
    }

}