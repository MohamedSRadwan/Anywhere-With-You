import 'package:dio/dio.dart';
import 'package:anywhere_with_you/core/errors/dio_failure_mapper.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/features/journey/data/datasources/journey_remote_data_source.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/journey/domain/repositories/journey_repository.dart';
import 'package:anywhere_with_you/features/vehicle/domain/vehicle_type.dart';

final class JourneyRepositoryImpl implements JourneyRepository {
  const JourneyRepositoryImpl(this._remote);

  final JourneyRemoteDataSource _remote;

  @override
  Future<List<Journey>> getJourneys(JourneyQuery query) async {
    try {
      return await _remote.fetchJourneys(query);
    } on DioException catch (e, s) {
      throw mapDioExceptionToFailure(e, s);
    } on FormatException catch (e, s) {
      throw SerializationFailure(cause: e, stackTrace: s);
    }
  }

  @override
  Future<List<VehicleType>> getVehicleTypes() async {
    try {
      return await _remote.fetchVehicleTypes();
    } on DioException catch (e, s) {
      throw mapDioExceptionToFailure(e, s);
    } on FormatException catch (e, s) {
      throw SerializationFailure(cause: e, stackTrace: s);
    }
  }
}
