import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/errors/dio_failure_mapper.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/features/home/domain/entities/district.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/district_repository.dart';
import 'package:dio/dio.dart';

/// Fetches districts from the backend `GET /districts` endpoint and maps
/// network/parsing errors to app [Failure] types.
class RemoteDistrictRepository implements DistrictRepository {
  const RemoteDistrictRepository(this._apiClient);

  final ApiClient _apiClient;

  @override
  Future<List<District>> getDistricts() async {
    try {
      final response = await _apiClient.get('/districts');
      final data = response.data;
      if (data is! List) {
        throw const SerializationFailure();
      }
      return data.map((item) {
        if (item is! Map) {
          throw const FormatException('District item must be a JSON object.');
        }
        return District.fromJson(Map<String, dynamic>.from(item));
      }).toList(growable: false);
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    } on FormatException catch (error, stackTrace) {
      throw SerializationFailure(cause: error, stackTrace: stackTrace);
    } on TypeError catch (error, stackTrace) {
      throw SerializationFailure(cause: error, stackTrace: stackTrace);
    }
  }
}
