package com.sweetpotato.anywherewithyou.route.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.shared.spatial.TileCoordinate;
import com.sweetpotato.anywherewithyou.shared.spatial.TileService;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;

@Service
public class RouteService {
	private final RouteRepository repository;

	public RouteService(RouteRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public String getTile(TileCoordinate tile) {
		double tolerance = TileService.simplificationTolerance(tile.getZ());
		return repository.findApprovedRouteTile(tile.getZ(), tile.getX(),
				tile.getY(), tolerance);
	}

	@Transactional(readOnly = true)
	public String getAllRoutes() {
		return repository.findAllApprovedRoutes();
	}
}
