import 'dart:math' as math;

import 'package:anywhere_with_you/features/home/domain/entities/geo_bounds.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';

abstract final class TileService {
  static const double maximumLatitude = 85.0511287798;

  static List<TileCoordinate> getTilesCovering(GeoBounds bounds, int zoom) {
    final tilesPerAxis = 1 << zoom;

    final minimumX = _tileX(bounds.west, tilesPerAxis);
    final maximumX = _tileX(bounds.east, tilesPerAxis);
    final minimumY = _tileY(bounds.north, tilesPerAxis);
    final maximumY = _tileY(bounds.south, tilesPerAxis);

    return [
      for (var x = minimumX; x <= maximumX; x++)
        for (var y = minimumY; y <= maximumY; y++)
          TileCoordinate(z: zoom, x: x, y: y),
    ];
  }

  static int _tileX(double longitude, int tilesPerAxis) {
    final fraction = (longitude + 180.0) / 360.0;

    return (fraction * tilesPerAxis).floor().clamp(0, tilesPerAxis - 1).toInt();
  }

  static int _tileY(double latitude, int tilesPerAxis) {
    final clamped = latitude
        .clamp(-maximumLatitude, maximumLatitude)
        .toDouble();
    final radians = clamped * math.pi / 180.0;
    final fraction =
        (1 - math.log(math.tan(radians) + 1 / math.cos(radians)) / math.pi) / 2;

    return (fraction * tilesPerAxis).floor().clamp(0, tilesPerAxis - 1).toInt();
  }
}
