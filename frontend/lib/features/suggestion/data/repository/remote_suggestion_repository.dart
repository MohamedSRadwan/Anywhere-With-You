import 'dart:convert';

import 'package:dio/dio.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/errors/dio_failure_mapper.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';

import '../models/suggestion.dart';
import 'suggestion_repository.dart';

class RemoteSuggestionRepository implements SuggestionRepository {
  const RemoteSuggestionRepository(this._apiClient);

  final ApiClient _apiClient;

  @override
  Future<SuggestionPageData> getPendingSuggestions({
    required int page,
    required int pageSize,
  }) async {
    try {
      final response = await _apiClient.get(
        '/suggestions/all',
        queryParameters: {'page': page, 'size': pageSize},
      );
      if (response.data is! Map) {
        throw const SerializationFailure();
      }
      return SuggestionPageData.fromJson(
        Map<String, dynamic>.from(response.data as Map),
        requestedPage: page,
        pageSize: pageSize,
      );
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    } on FormatException catch (error, stackTrace) {
      throw SerializationFailure(cause: error, stackTrace: stackTrace);
    } on TypeError catch (error, stackTrace) {
      throw SerializationFailure(cause: error, stackTrace: stackTrace);
    }
  }

  @override
  Future<void> approveSuggestion(int suggestionId) async {
    try {
      await _apiClient.post('/suggestions/$suggestionId/approve');
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    }
  }

  @override
  Future<void> rejectSuggestion(int suggestionId, String reason) async {
    try {
      await _apiClient.post(
        '/suggestions/$suggestionId/reject',
        data: jsonEncode(reason),
      );
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    }
  }
}
