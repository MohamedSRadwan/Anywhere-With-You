package com.sweetpotato.anywherewithyou.user.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;

public interface FavoritePlaceRepository extends JpaRepository<FavoritePlace, UUID> {

    List<FavoritePlace> findAllByUser_EmailOrderByNameAsc(String email);

    Optional<FavoritePlace> findByIdAndUser_Email(UUID id, String email);
}