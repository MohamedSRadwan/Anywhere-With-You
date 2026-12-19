package com.sweetpotato.anywherewithyou.road.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.road.model.RoadType;
import com.sweetpotato.anywherewithyou.road.repository.RoadRepository;
import com.sweetpotato.anywherewithyou.shared.spatial.TileCoordinate;
import com.sweetpotato.anywherewithyou.shared.spatial.TileService;

@Service
public class RoadService {
	private final RoadRepository repository;

	public RoadService(RoadRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public String getTile(TileCoordinate tile) {
		final double tolerance = TileService.simplificationTolerance(tile.getZ());

		final List<String> types = typesAtZoom(tile.getZ());

		return repository.findTileFeatureCollection(tile.getZ(), tile.getX(),
				tile.getY(), tolerance, types);
	}

	private List<String> typesAtZoom(int zoom) {
		final int maximumImportance = switch (zoom) {
			case 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 -> 2;
			case 10, 11 -> 3;
			case 12, 13 -> 4;
			case 14 -> 5;
			case 15 -> 7;
			default -> 10;
		};

		return java.util.Arrays.stream(RoadType.values())
				.filter(type -> type.importance() <= maximumImportance).map(Enum::name)
				.toList();
	}
}
