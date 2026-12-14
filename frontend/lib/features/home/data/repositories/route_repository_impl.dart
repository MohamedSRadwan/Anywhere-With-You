import 'package:dio/dio.dart';
import 'package:anywhere_with_you/core/errors/dio_failure_mapper.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/features/home/data/datasources/route_remote_data_source.dart';
import 'package:anywhere_with_you/features/home/domain/entities/route_geometry.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/route_repository.dart';

final class RouteRepositoryImpl implements RouteRepository {
  const RouteRepositoryImpl(this._remote);

  final RouteRemoteDataSource _remote;

  @override
  Future<List<RouteGeometry>> getRoutesInTile(TileCoordinate tile) async {
    try {
      final models = await _remote.fetchTile(tile);
      return models.map((model) => model.toEntity()).toList(growable: false);
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    } on FormatException catch (error, stackTrace) {
      throw SerializationFailure(cause: error, stackTrace: stackTrace);
    }
  }
}
