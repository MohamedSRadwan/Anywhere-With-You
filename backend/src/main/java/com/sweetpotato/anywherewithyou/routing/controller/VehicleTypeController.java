package com.sweetpotato.anywherewithyou.routing.controller;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.VehicleTypeRepository;

/**
 * Exposes the supported vehicle types used to populate rider journey filter options.
 */
@RestController
@RequestMapping("/vehicle-types")
public class VehicleTypeController {
	private final VehicleTypeRepository repository;

	public VehicleTypeController(VehicleTypeRepository repository) {
		this.repository = repository;
	}

	/**
	 * Returns all rider-filterable vehicle types ordered by ID.
	 * Legacy MINIVAN entries are excluded from the filter list.
	 */
	@GetMapping
	public List<VehicleInfo> listVehicleTypes() {
		return repository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
				.filter(vt -> vt.getCode() != null && !"MINIVAN".equalsIgnoreCase(vt.getCode().trim()))
				.map(VehicleTypeController::toVehicleInfo)
				.toList();
	}

	private static VehicleInfo toVehicleInfo(VehicleType vehicleType) {
		return new VehicleInfo(
				vehicleType.getCode(),
				vehicleType.getNameEn(),
				vehicleType.getNameAr(),
				vehicleType.getColor());
	}
}
