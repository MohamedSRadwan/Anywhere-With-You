package com.sweetpotato.anywherewithyou.routing.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

public interface VehicleTypeRepository extends JpaRepository<VehicleType, Short> {
	Optional<VehicleType> findByCode(String code);
}
