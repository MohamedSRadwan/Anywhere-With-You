import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/home/data/models/route_geometry_model.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';

abstract interface class RouteRemoteDataSource {
  Future<List<RouteGeometryModel>> fetchTile(TileCoordinate coordinate);
}

final class RouteRemoteDataSourceImpl implements RouteRemoteDataSource {
  const RouteRemoteDataSourceImpl(this._apiClient);

  final ApiClient _apiClient;

  @override
  Future<List<RouteGeometryModel>> fetchTile(TileCoordinate tile) async {
    final response = await _apiClient.get(
      '/routes/tiles/${tile.z}/${tile.x}/${tile.y}',
    );

    return RouteGeometryModel.listFromGeoJson(response.data);
  }
}
