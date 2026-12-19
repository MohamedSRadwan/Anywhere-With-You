package com.sweetpotato.anywherewithyou.road.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sweetpotato.anywherewithyou.road.service.RoadService;
import com.sweetpotato.anywherewithyou.shared.spatial.TileCoordinate;

@RestController
@RequestMapping("/roads")
public class RoadController {
	private final RoadService service;

	public RoadController(RoadService service) {
		this.service = service;
	}

	@GetMapping(value = "/tiles/{z}/{x}/{y}",
			produces = {"application/geo+json", "application/json"})
	public ResponseEntity<String> getTile(@PathVariable int z,
			@PathVariable int x, @PathVariable int y) {
		String tile = service.getTile(new TileCoordinate(z, x, y));

		return ResponseEntity.ok(tile);
	}
}
