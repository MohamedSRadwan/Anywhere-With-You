import 'package:dio/dio.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';

class ApiClient {
  final Dio _dio;
  final String baseUrl;

  ApiClient(Dio dio) : _dio = dio, baseUrl = _readBaseUrl();

  static String _readBaseUrl() {
    final configuredBaseUrl = dotenv.env['BACKEND_API']?.trim();
    if (configuredBaseUrl == null || configuredBaseUrl.isEmpty) {
      throw StateError(
        'BACKEND_API is missing from the loaded environment configuration.',
      );
    }
    return configuredBaseUrl;
  }

  Future<Response> get(
    String url, {
    Map<String, dynamic>? queryParameters,
  }) async {
    try {
      final response = await _dio.get(
        baseUrl + url,
        queryParameters: queryParameters,
      );
      return response;
    } catch (e) {
      rethrow;
    }
  }

  Future<Response> post(String url, {dynamic data}) async {
    try {
      final response = await _dio.post(baseUrl + url, data: data);
      return response;
    } catch (e) {
      rethrow;
    }
  }

  // Add other HTTP methods (put, delete, etc.) as needed
}
