import 'package:frontend/features/home/domain/entities/road.dart';
import 'package:frontend/features/home/domain/entities/tile_coordinate.dart';

abstract interface class RoadRepository {
  Future<List<Road>> getRoadsInTile(TileCoordinate tile);
}
