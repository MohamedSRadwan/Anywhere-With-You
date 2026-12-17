import 'dart:convert';
import 'dart:typed_data';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:anywhere_with_you/features/login/model/auth_response.dart';
import 'package:anywhere_with_you/features/login/model/google_auth_service.dart';

class _MockAdapter implements HttpClientAdapter {
  _MockAdapter(this.handler);

  final Future<ResponseBody> Function(RequestOptions options) handler;

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<Uint8List>? requestStream,
    Future<void>? cancelFuture,
  ) {
    return handler(options);
  }

  @override
  void close({bool force = false}) {}
}

ApiClient _apiClientReturning(Map<String, dynamic> body, int statusCode) {
  final dio = Dio();
  dio.httpClientAdapter = _MockAdapter((options) async {
    expect(options.uri.toString(), 'http://localhost:8080/auth/google');
    expect(options.data, {'idToken': 'google-id-token'});
    return ResponseBody.fromString(
      jsonEncode(body),
      statusCode,
      headers: {
        Headers.contentTypeHeader: [Headers.jsonContentType],
      },
    );
  });
  return ApiClient(
    dio,
    storage: AuthStorage(),
    baseUrl: 'http://localhost:8080',
  );
}

void main() {
  test('exchangeIdToken accepts a 201 Created response', () async {
    final service = GoogleAuthService(
      apiClient: _apiClientReturning({
        'accessToken': 'app-access-token',
        'refreshToken': 'app-refresh-token',
        'username': 'testuser',
        'email': 'test@example.com',
        'role': 'USER',
      }, 201),
    );

    final result = await service.exchangeIdToken('google-id-token');

    expect(result, isA<AuthResponse>());
    expect(result?.accessToken, 'app-access-token');
    expect(result?.refreshToken, 'app-refresh-token');
    expect(result?.username, 'testuser');
    expect(result?.email, 'test@example.com');
    expect(result?.role, 'USER');
  });

  test('exchangeIdToken rejects a non-2xx response', () async {
    final service = GoogleAuthService(
      apiClient: _apiClientReturning({'error': 'bad'}, 401),
    );

    expect(await service.exchangeIdToken('google-id-token'), isNull);
  });

  test(
    'exchangeIdToken throws AccountDeactivatedFailure on 403 response',
    () async {
      final service = GoogleAuthService(
        apiClient: _apiClientReturning({
          'error': 'Account deactivated',
          'code': 'ACCOUNT_DEACTIVATED',
        }, 403),
      );

      await expectLater(
        service.exchangeIdToken('google-id-token'),
        throwsA(isA<AccountDeactivatedFailure>()),
      );
    },
  );
}
