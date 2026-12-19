package com.sweetpotato.anywherewithyou.route.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sweetpotato.anywherewithyou.route.service.RouteService;
import com.sweetpotato.anywherewithyou.shared.spatial.TileCoordinate;

@RestController
@RequestMapping("/routes")
public class RouteController {
	private final RouteService service;

	public RouteController(RouteService service) {
		this.service = service;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> getAllRoutes() {
		return ResponseEntity.ok(service.getAllRoutes());
	}

	@GetMapping(value = "/tiles/{z}/{x}/{y}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> getTile(@PathVariable int z,
			@PathVariable int x, @PathVariable int y) {
		return ResponseEntity.ok(service.getTile(new TileCoordinate(z, x, y)));
	}
}
