import 'package:dio/dio.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/dio_failure_mapper.dart';
import 'package:anywhere_with_you/features/home/data/datasources/road_remote_data_source.dart';
import 'package:anywhere_with_you/features/home/domain/entities/road.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/road_repository.dart';

final class RoadRepositoryImpl implements RoadRepository {
  const RoadRepositoryImpl(this._remote);

  final RoadRemoteDataSource _remote;

  @override
  Future<List<Road>> getRoadsInTile(TileCoordinate tile) async {
    try {
      final models = await _remote.fetchTile(tile);

      return models.map((model) => model.toEntity()).toList(growable: false);
    } on DioException catch (e, s) {
      throw mapDioExceptionToFailure(e, s);
    } on FormatException catch (e, s) {
      throw SerializationFailure(cause: e, stackTrace: s);
    }
  }
}
