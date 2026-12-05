package com.sweetpotato.anywherewithyou.user.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.UUID;

import com.sweetpotato.anywherewithyou.user.dto.CreateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.UpdateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.service.FavoritePlaceService;


@RestController
@RequestMapping("/users/favorites")
public class FavoritePlaceController {
    private final FavoritePlaceService favoritePlaceService;
    private static final Logger logger = LoggerFactory.getLogger(FavoritePlaceController.class);

    public FavoritePlaceController(FavoritePlaceService favoritePlaceService) {
        this.favoritePlaceService = favoritePlaceService;
    }

    @GetMapping
    public ResponseEntity<Page<FavoritePlaceDTO>> getFavoritePlaces(
            Authentication authentication, Pageable pageable) {
        this.logger.info("Fetching favorite places");
        return ResponseEntity.ok(favoritePlaceService.getFavoritePlaces(
                getUserIdFromAuthentication(authentication), pageable));
    }

    @PostMapping
    public ResponseEntity<Void> addFavoritePlace(
            Authentication authentication,
            @Valid @RequestBody CreateFavoritePlaceDTO favoritePlaceDTO) {
        this.logger.info("Adding favorite place");
        favoritePlaceService.addFavoritePlace(
                getUserIdFromAuthentication(authentication), favoritePlaceDTO);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{favoritePlaceId}")
    public ResponseEntity<Void> deleteFavoritePlace(
            Authentication authentication,
            @PathVariable UUID favoritePlaceId) {
        this.logger.info("Deleting favorite place with ID: {}", favoritePlaceId);
        favoritePlaceService.deleteFavoritePlace(
                getUserIdFromAuthentication(authentication), favoritePlaceId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping
    public ResponseEntity<Void> updateFavoritePlace(
            Authentication authentication,
            @Valid @RequestBody UpdateFavoritePlaceDTO favoritePlaceDTO) {
        this.logger.info("Updating favorite place with ID: {}", favoritePlaceDTO.id());
        favoritePlaceService.updateFavoritePlace(
                getUserIdFromAuthentication(authentication), favoritePlaceDTO);
        return ResponseEntity.ok().build();
    }

    private UUID getUserIdFromAuthentication(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }

}