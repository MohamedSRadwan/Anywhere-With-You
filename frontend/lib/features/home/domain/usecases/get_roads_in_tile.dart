import 'package:frontend/features/home/domain/entities/road.dart';
import 'package:frontend/features/home/domain/entities/tile_coordinate.dart';
import 'package:frontend/features/home/domain/repositories/road_repository.dart';

final class GetRoadsInTile {
  const GetRoadsInTile(this._repository);

  final RoadRepository _repository;

  Future<List<Road>> call(TileCoordinate tile) =>
      _repository.getRoadsInTile(tile);
}
