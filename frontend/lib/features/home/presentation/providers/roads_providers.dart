import 'package:frontend/core/network/dio_provider.dart';
import 'package:frontend/features/home/data/datasources/road_remote_data_source.dart';
import 'package:frontend/features/home/data/repositories/road_repository_impl.dart';
import 'package:frontend/features/home/domain/entities/road.dart';
import 'package:frontend/features/home/domain/entities/tile_coordinate.dart';
import 'package:frontend/features/home/domain/repositories/road_repository.dart';
import 'package:frontend/features/home/domain/usecases/get_roads_in_tile.dart';
import 'package:frontend/features/home/domain/usecases/get_visible_tiles.dart';
import 'package:frontend/features/home/presentation/states/map_viewport.dart';
import 'package:frontend/features/home/presentation/states/visible_roads.dart';
import 'package:frontend/features/home/presentation/states/visible_tiles.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'roads_providers.g.dart';

@riverpod
RoadRemoteDataSource roadRemoteDataSource(Ref ref) =>
    RoadRemoteDataSourceImpl(ref.watch(dioProvider));

@riverpod
RoadRepository roadRepository(Ref ref) =>
    RoadRepositoryImpl(ref.watch(roadRemoteDataSourceProvider));

@riverpod
GetRoadsInTile getRoadsInTile(Ref ref) =>
    GetRoadsInTile(ref.watch(roadRepositoryProvider));

@riverpod
GetVisibleTiles getVisibleTiles(Ref ref) => const GetVisibleTiles();

@riverpod
class MapViewportNotifier extends _$MapViewportNotifier {
  @override
  MapViewport? build() => null;

  void update(MapViewport viewport) {
    if (state != viewport) {
      state = viewport;
    }
  }
}

@riverpod
VisibleTiles visibleTiles(Ref ref) {
  final viewport = ref.watch(mapViewportProvider);
  if (viewport == null) {
    return const VisibleTiles(tiles: []);
  }

  final tiles = ref.watch(getVisibleTilesProvider)(
    bounds: viewport.bounds,
    zoom: viewport.zoom,
  );

  return VisibleTiles(tiles: tiles);
}

@riverpod
Future<List<Road>> roadTile(Ref ref, TileCoordinate tile) =>
    ref.watch(getRoadsInTileProvider)(tile);

@riverpod
VisibleRoads visibleRoads(Ref ref) {
  final tiles = ref.watch(visibleTilesProvider).tiles;

  final roadsById = <int, Road>{};

  for (final tile in tiles) {
    final tileState = ref.watch(roadTileProvider(tile));

    final roads = tileState.value;
    if (roads != null) {
      for (final road in roads) {
        roadsById[road.id] = road;
      }
    }
  }

  return VisibleRoads(roads: roadsById.values.toList(growable: false));
}
