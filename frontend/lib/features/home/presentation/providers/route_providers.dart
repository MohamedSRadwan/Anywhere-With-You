import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/home/data/datasources/route_remote_data_source.dart';
import 'package:anywhere_with_you/features/home/data/repositories/route_repository_impl.dart';
import 'package:anywhere_with_you/features/home/domain/entities/route_geometry.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/route_repository.dart';
import 'package:anywhere_with_you/features/home/domain/usecases/get_routes_in_tile.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/roads_providers.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'route_providers.g.dart';

@riverpod
RouteRemoteDataSource routeRemoteDataSource(Ref ref) =>
    RouteRemoteDataSourceImpl(ref.watch(apiClientProvider));

@riverpod
RouteRepository routeRepository(Ref ref) =>
    RouteRepositoryImpl(ref.watch(routeRemoteDataSourceProvider));

@riverpod
GetRoutesInTile getRoutesInTile(Ref ref) =>
    GetRoutesInTile(ref.watch(routeRepositoryProvider));

@riverpod
Future<List<RouteGeometry>> routeTile(Ref ref, TileCoordinate tile) =>
    ref.watch(getRoutesInTileProvider)(tile);

@riverpod
Future<List<RouteGeometry>> allRoutes(Ref ref) =>
    ref.watch(routeRepositoryProvider).getAllRoutes();

@riverpod
List<RouteGeometry> visibleRoutes(Ref ref) {
  final tiles = ref.watch(visibleTilesProvider).tiles;
  final routesById = <int, RouteGeometry>{};

  for (final tile in tiles) {
    final routes = ref.watch(routeTileProvider(tile)).value;
    if (routes != null) {
      for (final route in routes) {
        routesById[route.id] = route;
      }
    }
  }

  return routesById.values.toList(growable: false);
}
