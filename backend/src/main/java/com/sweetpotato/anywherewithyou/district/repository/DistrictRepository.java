package com.sweetpotato.anywherewithyou.district.repository;

import com.sweetpotato.anywherewithyou.district.model.District;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistrictRepository extends JpaRepository<District, Long> {
    /** Returns all districts sorted alphabetically by English name for consistent picker ordering. */
    List<District> findAllByOrderByNameEnAsc();
}
