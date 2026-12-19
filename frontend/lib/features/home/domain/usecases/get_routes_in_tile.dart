import 'package:anywhere_with_you/features/home/domain/entities/route_geometry.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/route_repository.dart';

final class GetRoutesInTile {
  const GetRoutesInTile(this._repository);

  final RouteRepository _repository;

  Future<List<RouteGeometry>> call(TileCoordinate tile) =>
      _repository.getRoutesInTile(tile);
}
