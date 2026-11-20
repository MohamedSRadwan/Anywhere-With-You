import 'package:dio/dio.dart';
import 'package:frontend/features/home/data/models/road_model.dart';
import 'package:frontend/features/home/domain/entities/tile_coordinate.dart';

abstract interface class RoadRemoteDataSource {
  Future<List<RoadModel>> fetchTile(TileCoordinate coordinate);
}

final class RoadRemoteDataSourceImpl implements RoadRemoteDataSource {
  const RoadRemoteDataSourceImpl(this._dio);

  final Dio _dio;

  @override
  Future<List<RoadModel>> fetchTile(TileCoordinate tile) async {
    final response = await _dio.get<String>(
      '/roads/tiles/${tile.z}/${tile.x}/${tile.y}',
    );

    return RoadModel.listFromGeoJson(response.data ?? '');
  }
}
