package com.sweetpotato.anywherewithyou.shared.spatial;

public final class TileService {
	private TileService() {}

	public static double simplificationTolerance(int zoom) {
		return 360.0 / (1L << zoom) / 512.0;
	}
}
