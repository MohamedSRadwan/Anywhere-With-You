import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:frontend/core/services/startup_storage.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'dio_provider.g.dart';

@Riverpod(keepAlive: true)
Dio dio(Ref ref) {
  final baseUrl = dotenv.env['BACKEND_API']?.trim();
  if (baseUrl == null || baseUrl.isEmpty) {
    throw StateError(
      'BACKEND_API is missing from the loaded environment configuration.',
    );
  }

  final storage = ref.read(startupStorageProvider);

  final dio = Dio(
    BaseOptions(
      baseUrl: baseUrl,
      connectTimeout: const Duration(seconds: 10),
      receiveTimeout: const Duration(seconds: 20),
      headers: {'Accept': 'application/geo+json, application/json'},
    ),
  );

  dio.interceptors.add(_AuthInterceptor(storage: storage));

  if (kDebugMode) {
    dio.interceptors.add(_DebugInterceptor());
  }

  ref.onDispose(dio.close);

  return dio;
}

class _AuthInterceptor extends Interceptor {
  final StartupStorage _storage;

  _AuthInterceptor({required this._storage});

  @override
  void onRequest(
    RequestOptions options,
    RequestInterceptorHandler handler,
  ) async {
    final token = await _storage.getAuthToken();
    if (token != null && token.isNotEmpty) {
      options.headers['Authorization'] = 'Bearer $token';
    }

    handler.next(options);
  }
}

class _DebugInterceptor extends Interceptor {
  _DebugInterceptor();

  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    debugPrint('Request: ${options.method} ${options.uri}');
    debugPrint('Headers: ${options.headers}');
    debugPrint('Data: ${options.data}');

    handler.next(options);
  }

  @override
  void onResponse(Response response, ResponseInterceptorHandler handler) {
    debugPrint(
      'Response: ${response.statusCode} ${response.requestOptions.uri}',
    );
    debugPrint('Data: ${response.data}');

    handler.next(response);
  }

  @override
  void onError(DioException err, ErrorInterceptorHandler handler) {
    debugPrint('Error: ${err.response?.statusCode} ${err.requestOptions.uri}');
    debugPrint('Message: ${err.message}');

    handler.next(err);
  }
}
