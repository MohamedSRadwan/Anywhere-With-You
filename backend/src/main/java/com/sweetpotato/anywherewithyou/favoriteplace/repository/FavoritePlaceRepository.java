package com.sweetpotato.anywherewithyou.favoriteplace.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sweetpotato.anywherewithyou.favoriteplace.model.FavoritePlace;

public interface FavoritePlaceRepository
		extends JpaRepository<FavoritePlace, Long> {
	Page<FavoritePlace> findAllByUser_IdOrderByNameAsc(UUID userId,
			Pageable pageable);

	Optional<FavoritePlace> findByIdAndUser_Id(Long id, UUID userId);
}
