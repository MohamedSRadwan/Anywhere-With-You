import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/home/data/models/road_model.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';

abstract interface class RoadRemoteDataSource {
  Future<List<RoadModel>> fetchTile(TileCoordinate coordinate);
}

final class RoadRemoteDataSourceImpl implements RoadRemoteDataSource {
  const RoadRemoteDataSourceImpl(this._apiClient);

  final ApiClient _apiClient;

  @override
  Future<List<RoadModel>> fetchTile(TileCoordinate tile) async {
    final response = await _apiClient.get(
      '/roads/tiles/${tile.z}/${tile.x}/${tile.y}',
    );

    return RoadModel.listFromGeoJson(response.data);
  }
}
