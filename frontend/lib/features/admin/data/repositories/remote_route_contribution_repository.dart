import 'package:dio/dio.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/errors/dio_failure_mapper.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/features/admin/data/models/route_contribution.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/route_contribution_repository.dart';

/// Production repository backed by `/admin/contributions`.
class RemoteRouteContributionRepository implements RouteContributionRepository {
  const RemoteRouteContributionRepository(this._apiClient);

  final ApiClient _apiClient;

  @override
  Future<RouteContributionPageData> getPendingContributions({
    required int page,
    required int pageSize,
  }) async {
    try {
      final response = await _apiClient.get(
        '/admin/contributions',
        queryParameters: {
          'status': 'UNDER_REVIEW',
          'page': page,
          'size': pageSize,
        },
      );
      if (response.data is! Map) {
        throw const SerializationFailure();
      }
      return RouteContributionPageData.fromResponse(
        Map<String, dynamic>.from(response.data as Map),
        requestedPage: page,
        pageSize: pageSize,
      );
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    } on FormatException catch (error, stackTrace) {
      throw SerializationFailure(cause: error, stackTrace: stackTrace);
    } on CheckedFromJsonException catch (error, stackTrace) {
      throw SerializationFailure(cause: error, stackTrace: stackTrace);
    } on TypeError catch (error, stackTrace) {
      throw SerializationFailure(cause: error, stackTrace: stackTrace);
    }
  }

  @override
  Future<void> applyContribution(String contributionId) async {
    try {
      await _apiClient.post('/admin/contributions/$contributionId/apply');
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    }
  }

  @override
  Future<void> rejectContribution(String contributionId, String reason) async {
    try {
      await _apiClient.post(
        '/admin/contributions/$contributionId/reject',
        data: {'reason': reason},
      );
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    }
  }
}
