import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:frontend/core/services/startup_storage.dart';

typedef RefreshAccessToken = Future<bool> Function();

class ApiClient {
  final Dio _dio;
  final String baseUrl;
  final StartupStorage storage;
  Future<bool>? _refreshFuture;
  RefreshAccessToken? onRefreshAccessToken;

  ApiClient(Dio dio, {required this.storage, this.onRefreshAccessToken})
    : _dio = dio,
      baseUrl = _readBaseUrl();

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
    return _request(url, method: 'GET', queryParameters: queryParameters);
  }

  Future<Response> post(String url, {dynamic data}) async {
    return _request(url, method: 'POST', data: data);
  }

  Future<Response> _request(
    String url, {
    required String method,
    dynamic data,
    Map<String, dynamic>? queryParameters,
    bool isRetry = false,
  }) async {
    final requiresAuthentication = !_isAuthEndpoint(url);
    final accessToken = requiresAuthentication
        ? await storage.getAccessToken()
        : null;
    debugPrint(
      '[Auth][HTTP] ${method.toUpperCase()} $url '
      'authenticated=$requiresAuthentication retry=$isRetry',
    );

    final headers = <String, dynamic>{};
    if (accessToken != null && accessToken.isNotEmpty) {
      headers['Authorization'] = 'Bearer $accessToken';
    }

    try {
      final response = await _dio.request(
        baseUrl + url,
        data: data,
        queryParameters: queryParameters,
        options: Options(method: method, headers: headers),
      );
      debugPrint(
        '[Auth][HTTP] ${method.toUpperCase()} $url succeeded '
        'status=${response.statusCode}',
      );
      return response;
    } on DioException catch (error) {
      debugPrint(
        '[Auth][HTTP] ${method.toUpperCase()} $url failed '
        'status=${error.response?.statusCode ?? 'network'} '
        'type=${error.type}',
      );
      final isUnauthorized = error.response?.statusCode == 401;
      if (!requiresAuthentication ||
          !isUnauthorized ||
          isRetry ||
          onRefreshAccessToken == null) {
        rethrow;
      }

      debugPrint('[Auth][HTTP] Refreshing access token before retrying $url');
      final refreshFuture = _refreshFuture ??= onRefreshAccessToken!();
      late final bool refreshed;
      try {
        refreshed = await refreshFuture;
      } finally {
        if (identical(_refreshFuture, refreshFuture)) {
          _refreshFuture = null;
        }
      }
      if (!refreshed) {
        debugPrint(
          '[Auth][HTTP] Access-token refresh failed; not retrying $url',
        );
        rethrow;
      }

      debugPrint('[Auth][HTTP] Access-token refresh succeeded; retrying $url');
      return _request(
        url,
        method: method,
        data: data,
        queryParameters: queryParameters,
        isRetry: true,
      );
    }
  }

  bool _isAuthEndpoint(String url) {
    final path = Uri.tryParse(url)?.path ?? url;
    return path == '/auth' || path.startsWith('/auth/');
  }
}
