package com.sweetpotato.anywherewithyou.routing.controller;

import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

/**
 * Exposes the supported vehicle types used to populate rider journey filter options.
 */
@RestController
@RequestMapping("/vehicle-types")
public class VehicleTypeController {

	/**
	 * Returns all rider-filterable vehicle types.
	 * Legacy MINIVAN entries are excluded from the filter list.
	 */
	@GetMapping
	public List<VehicleType> listVehicleTypes() {
		return Arrays.stream(VehicleType.values())
				.filter(vt -> vt != VehicleType.MINIVAN)
				.toList();
	}
}
