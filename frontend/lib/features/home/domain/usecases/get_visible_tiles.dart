import 'dart:math';

import 'package:anywhere_with_you/features/home/domain/entities/geo_bounds.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';
import 'package:anywhere_with_you/features/home/domain/services/tile_service.dart';

final class GetVisibleTiles {
  const GetVisibleTiles({
    this.minimumZoom = 8,
    this.maximumZoom = 16,
    this.maximumTiles = 36,
  });

  final int minimumZoom;
  final int maximumZoom;
  final int maximumTiles;

  List<TileCoordinate> call({required GeoBounds bounds, required double zoom}) {
    var zoom_ = min(zoom.floor(), maximumZoom);
    if (zoom_ < minimumZoom) {
      return const [];
    }

    List<TileCoordinate> tiles;
    while ((tiles = TileService.getTilesCovering(bounds, zoom_)).length >
            maximumTiles &&
        zoom_ > minimumZoom) {
      zoom_--;
    }

    if (tiles.length > maximumTiles) {
      return const [];
    }

    return tiles;
  }
}
