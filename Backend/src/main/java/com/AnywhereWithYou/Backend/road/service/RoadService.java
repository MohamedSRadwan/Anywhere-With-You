package com.AnywhereWithYou.Backend.road.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.AnywhereWithYou.Backend.road.model.TileCoordinate;
import com.AnywhereWithYou.Backend.road.repository.RoadRepository;

@Service
public class RoadService {
	private final RoadRepository repository;

	public RoadService(RoadRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public String getTile(TileCoordinate tile) {
		final double degreesPerTile = 360.0 / (1L << tile.getZ());
		final double tolerance = degreesPerTile / 512.0;

		return repository.findTileFeatureCollection(tile.getZ(), tile.getX(),
				tile.getY(), tolerance);
	}
}
