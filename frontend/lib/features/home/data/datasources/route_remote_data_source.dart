import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/home/data/models/route_geometry_model.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';

abstract interface class RouteRemoteDataSource {
  Future<List<RouteGeometryModel>> fetchTile(TileCoordinate coordinate);

  Future<List<RouteGeometryModel>> fetchAllRoutes();
}

final class RouteRemoteDataSourceImpl implements RouteRemoteDataSource {
  const RouteRemoteDataSourceImpl(this._apiClient);

  final ApiClient _apiClient;

  @override
  Future<List<RouteGeometryModel>> fetchTile(TileCoordinate tile) async {
    final response = await _apiClient.get(
      '/routes/tiles/${tile.z}/${tile.x}/${tile.y}',
    );

    return _parseGeoJson(response.data);
  }

  @override
  Future<List<RouteGeometryModel>> fetchAllRoutes() async {
    final response = await _apiClient.get('/routes');

    return _parseGeoJson(response.data);
  }

  List<RouteGeometryModel> _parseGeoJson(Object? data) {
    if (data is! Map) {
      throw const FormatException('Object must be a GeoJSON FeatureCollection');
    }
    return RouteGeometryModel.listFromGeoJson(Map<String, dynamic>.from(data));
  }
}
