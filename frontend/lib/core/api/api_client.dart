import 'package:dio/dio.dart';

import 'dart:developer' as developer;
import 'dart:typed_data';

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/services/session_events.dart';
import 'package:anywhere_with_you/features/login/model/auth_response.dart';

final dioProvider = Provider<Dio>((ref) {
  final dio = Dio(
    BaseOptions(
      connectTimeout: const Duration(seconds: 10),
      receiveTimeout: const Duration(seconds: 15),
    ),
  );
  ref.onDispose(dio.close);
  return dio;
});

final apiClientProvider = Provider<ApiClient>((ref) {
  final client = ApiClient(
    ref.watch(dioProvider),
    storage: ref.watch(authStorageProvider),
  );
  client.onRefreshAccessToken = client.refreshAccessToken;
  return client;
});

typedef RefreshAccessToken = Future<bool> Function();

class ApiClient {
  final Dio _dio;
  final String baseUrl;
  final AuthStorage storage;
  Future<bool>? _refreshFuture;
  RefreshAccessToken? onRefreshAccessToken;

  ApiClient(
    Dio dio, {
    required this.storage,
    this.onRefreshAccessToken,
    String? baseUrl,
  }) : _dio = dio,
       baseUrl = baseUrl ?? _readBaseUrl();

  static String _readBaseUrl() {
    final configuredBaseUrl = dotenv.env['BACKEND_API']?.trim();
    if (configuredBaseUrl == null || configuredBaseUrl.isEmpty) {
      throw StateError(
        'BACKEND_API is missing from the loaded environment configuration.',
      );
    }
    return configuredBaseUrl;
  }

  /// Refreshes the access token using the stored refresh token. Concurrent
  /// callers share one in-flight request so a rotated refresh token is never
  /// submitted twice. Clears the session and notifies listeners on failure.
  Future<bool> refreshAccessToken() {
    final inFlight = _refreshFuture;
    if (inFlight != null) return inFlight;
    final future = _performRefresh();
    _refreshFuture = future;
    future.whenComplete(() {
      if (identical(_refreshFuture, future)) {
        _refreshFuture = null;
      }
    });
    return future;
  }

  Future<bool> _performRefresh() async {
    final refreshToken = await storage.getRefreshToken();
    if (refreshToken == null || refreshToken.isEmpty) {
      await _expireSession();
      return false;
    }

    try {
      final response = await _dio.post(
        '$baseUrl/auth/refresh',
        data: {'refreshToken': refreshToken},
      );
      final authResponse = AuthResponse.fromJson(
        Map<String, dynamic>.from(response.data as Map),
      );
      await storage.saveAuthData(authResponse);
      return true;
    } catch (error) {
      developer.log(
        'Access-token refresh failed; clearing auth data',
        name: 'auth',
        error: error,
      );
      await _expireSession();
      return false;
    }
  }

  Future<void> _expireSession() async {
    await storage.clearAuthData();
    notifySessionExpired();
  }

  Future<Response> get(
    String url, {
    Map<String, dynamic>? queryParameters,
  }) async {
    return _request(url, method: 'GET', queryParameters: queryParameters);
  }

  /// Downloads a binary file (such as an image) as bytes. It sends the same access
  /// token as every other call, and refreshes it the same way when it has expired.
  Future<Uint8List> getBytes(String url) async {
    final response = await _request(
      url,
      method: 'GET',
      responseType: ResponseType.bytes,
    );
    final data = response.data;
    if (data is Uint8List) {
      return data;
    }
    if (data is List<int>) {
      return Uint8List.fromList(data);
    }
    throw FormatException('Expected bytes from $url but got ${data.runtimeType}');
  }

  Future<Response> post(String url, {dynamic data}) async {
    return _request(url, method: 'POST', data: data);
  }

  Future<Response> patch(String url, {dynamic data}) async {
    return _request(url, method: 'PATCH', data: data);
  }

  Future<Response> delete(String url, {dynamic data}) async {
    return _request(url, method: 'DELETE', data: data);
  }

  Future<Response> _request(
    String url, {
    required String method,
    dynamic data,
    Map<String, dynamic>? queryParameters,
    ResponseType? responseType,
    bool isRetry = false,
  }) async {
    final requiresAuthentication = !_isAuthEndpoint(url);
    final accessToken = requiresAuthentication
        ? await storage.getAccessToken()
        : null;
    final headers = <String, dynamic>{};
    if (accessToken != null && accessToken.isNotEmpty) {
      headers['Authorization'] = 'Bearer $accessToken';
    }

    try {
      final response = await _dio.request(
        baseUrl + url,
        data: data,
        queryParameters: queryParameters,
        options: Options(
          method: method,
          headers: headers,
          responseType: responseType,
        ),
      );
      return response;
    } on DioException catch (error) {
      developer.log(
        '${method.toUpperCase()} $url failed: '
        'status=${error.response?.statusCode ?? 'network'} '
        'type=${error.type}',
        name: 'http',
        error: error,
      );
      final isUnauthorized = error.response?.statusCode == 401;
      if (!requiresAuthentication ||
          !isUnauthorized ||
          isRetry ||
          onRefreshAccessToken == null) {
        rethrow;
      }

      final refreshFuture = _refreshFuture ??= onRefreshAccessToken!();
      final refreshed = await refreshFuture;
      if (!refreshed) {
        rethrow;
      }

      return _request(
        url,
        method: method,
        data: data,
        queryParameters: queryParameters,
        responseType: responseType,
        isRetry: true,
      );
    }
  }

  bool _isAuthEndpoint(String url) {
    final path = Uri.tryParse(url)?.path ?? url;
    return path == '/auth' || path.startsWith('/auth/');
  }
}
