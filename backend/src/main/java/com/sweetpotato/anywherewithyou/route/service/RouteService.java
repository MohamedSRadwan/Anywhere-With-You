package com.sweetpotato.anywherewithyou.route.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.road.model.TileCoordinate;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;

@Service
public class RouteService {
	private final RouteRepository repository;

	public RouteService(RouteRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public String getTile(TileCoordinate tile) {
		double tolerance = 360.0 / (1L << tile.getZ()) / 512.0;
		return repository.findApprovedRouteTile(tile.getZ(), tile.getX(),
				tile.getY(), tolerance);
	}
}
