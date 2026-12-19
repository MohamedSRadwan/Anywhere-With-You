package com.sweetpotato.anywherewithyou.favoriteplace.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;
import com.sweetpotato.anywherewithyou.favoriteplace.dto.CreateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.favoriteplace.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.favoriteplace.dto.UpdateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.favoriteplace.service.FavoritePlaceService;

@Slf4j
@RestController
@RequestMapping("/users/favorites")
public class FavoritePlaceController {
	private final FavoritePlaceService favoritePlaceService;

	public FavoritePlaceController(FavoritePlaceService favoritePlaceService) {
		this.favoritePlaceService = favoritePlaceService;
	}

	@GetMapping
	public ResponseEntity<Page<FavoritePlaceDTO>> getFavoritePlaces(
			Authentication authentication, Pageable pageable) {
		log.info("Fetching favorite places");
		return ResponseEntity.ok(favoritePlaceService.getFavoritePlaces(
				getUserIdFromAuthentication(authentication), pageable));
	}

	@PostMapping
	public ResponseEntity<Void> addFavoritePlace(Authentication authentication,
			@Valid @RequestBody CreateFavoritePlaceDTO favoritePlaceDTO) {
		log.info("Adding favorite place");
		favoritePlaceService.addFavoritePlace(
				getUserIdFromAuthentication(authentication), favoritePlaceDTO);
		return ResponseEntity.ok().build();
	}

	@DeleteMapping("/{favoritePlaceId}")
	public ResponseEntity<Void> deleteFavoritePlace(Authentication authentication,
			@PathVariable Long favoritePlaceId) {
		log.info("Deleting favorite place with ID: {}", favoritePlaceId);
		favoritePlaceService.deleteFavoritePlace(
				getUserIdFromAuthentication(authentication), favoritePlaceId);
		return ResponseEntity.ok().build();
	}

	@PatchMapping
	public ResponseEntity<Void> updateFavoritePlace(Authentication authentication,
			@Valid @RequestBody UpdateFavoritePlaceDTO favoritePlaceDTO) {
		log.info("Updating favorite place with ID: {}", favoritePlaceDTO.id());
		favoritePlaceService.updateFavoritePlace(
				getUserIdFromAuthentication(authentication), favoritePlaceDTO);
		return ResponseEntity.ok().build();
	}

	private UUID getUserIdFromAuthentication(Authentication authentication) {
		return UUID.fromString(authentication.getName());
	}

}
