package com.sweetpotato.anywherewithyou.shared.spatial;

import com.sweetpotato.anywherewithyou.shared.exception.InvalidTileCoordinateException;
import lombok.Data;

@Data
public class TileCoordinate {
	static final int MAXIMUM_ZOOM = 22;

	final int z;
	final int x;
	final int y;

	public TileCoordinate(int z, int x, int y) {
		if (z < 0 || z > MAXIMUM_ZOOM) {
			throw new InvalidTileCoordinateException(
					"Zoom must be between 0 and " + MAXIMUM_ZOOM + " but was " + z);
		}

		final int tilesPerAxis = 1 << z;

		if (x < 0 || x >= tilesPerAxis) {
			throw new InvalidTileCoordinateException("x must be between 0 and "
					+ (tilesPerAxis - 1) + " at zoom " + z + " but was " + x);
		}

		if (y < 0 || y >= tilesPerAxis) {
			throw new InvalidTileCoordinateException("y must be between 0 and "
					+ (tilesPerAxis - 1) + " at zoom " + z + " but was " + y);
		}

		this.z = z;
		this.x = x;
		this.y = y;
	}
}
