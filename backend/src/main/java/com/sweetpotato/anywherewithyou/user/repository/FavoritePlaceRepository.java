package com.sweetpotato.anywherewithyou.user.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;

public interface FavoritePlaceRepository extends JpaRepository<FavoritePlace, UUID> {

    Page<FavoritePlace> findAllByUser_IdOrderByNameAsc(UUID userId, Pageable pageable);

    Optional<FavoritePlace> findByIdAndUser_Id(UUID id, UUID userId);
}