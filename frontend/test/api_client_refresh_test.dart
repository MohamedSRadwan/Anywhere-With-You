import 'dart:async';
import 'dart:convert';
import 'dart:typed_data';

import 'package:dio/dio.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/services/session_events.dart';
import 'package:anywhere_with_you/features/login/model/auth_response.dart';

class _MockAdapter implements HttpClientAdapter {
  _MockAdapter(this.handler);

  final Future<ResponseBody> Function(RequestOptions options) handler;

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<Uint8List>? requestStream,
    Future<void>? cancelFuture,
  ) => handler(options);

  @override
  void close({bool force = false}) {}
}

ResponseBody _json(Map<String, dynamic> body, int statusCode) {
  return ResponseBody.fromString(
    jsonEncode(body),
    statusCode,
    headers: {
      Headers.contentTypeHeader: [Headers.jsonContentType],
    },
  );
}

Future<void> _seedSession(AuthStorage storage) {
  return storage.saveAuthData(
    const AuthResponse(
      accessToken: 'old-access',
      refreshToken: 'old-refresh',
      username: 'user',
      email: 'user@example.com',
      role: 'USER',
    ),
  );
}

void main() {
  setUp(() {
    FlutterSecureStorage.setMockInitialValues({});
  });

  test('concurrent 401s share one refresh request and retry', () async {
    final storage = AuthStorage();
    await _seedSession(storage);
    var refreshCalls = 0;

    final dio = Dio();
    dio.httpClientAdapter = _MockAdapter((options) async {
      if (options.uri.path == '/auth/refresh') {
        refreshCalls += 1;
        expect(options.data, {'refreshToken': 'old-refresh'});
        await Future<void>.delayed(const Duration(milliseconds: 10));
        return _json({
          'accessToken': 'new-access',
          'refreshToken': 'new-refresh',
          'username': 'user',
          'email': 'user@example.com',
          'role': 'USER',
        }, 200);
      }
      if (options.headers['Authorization'] == 'Bearer new-access') {
        return _json({'ok': true}, 200);
      }
      return _json({'error': 'expired'}, 401);
    });
    final client = ApiClient(
      dio,
      storage: storage,
      baseUrl: 'http://localhost:8080',
    );
    client.onRefreshAccessToken = client.refreshAccessToken;

    final responses = await Future.wait([
      client.get('/profile'),
      client.get('/favorites'),
    ]);

    expect(responses.every((response) => response.statusCode == 200), isTrue);
    expect(refreshCalls, 1);
    expect(await storage.getAccessToken(), 'new-access');
    expect(await storage.getRefreshToken(), 'new-refresh');
  });

  test('failed refresh clears auth data and notifies listeners', () async {
    final storage = AuthStorage();
    await _seedSession(storage);
    final previous = sessionExpiredNotifier.value;

    final dio = Dio();
    dio.httpClientAdapter = _MockAdapter((options) async {
      return _json({'error': 'invalid'}, 401);
    });
    final client = ApiClient(
      dio,
      storage: storage,
      baseUrl: 'http://localhost:8080',
    );

    expect(await client.refreshAccessToken(), isFalse);
    expect(await storage.hasAuthData(), isFalse);
    expect(sessionExpiredNotifier.value, previous + 1);
  });
}
