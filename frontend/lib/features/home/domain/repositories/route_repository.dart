import 'package:anywhere_with_you/features/home/domain/entities/route_geometry.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';

abstract interface class RouteRepository {
  Future<List<RouteGeometry>> getRoutesInTile(TileCoordinate tile);

  Future<List<RouteGeometry>> getAllRoutes();
}
