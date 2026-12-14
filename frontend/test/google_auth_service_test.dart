import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:anywhere_with_you/features/login/model/auth_response.dart';
import 'package:anywhere_with_you/features/login/model/google_auth_service.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  test('exchangeIdToken accepts a 201 Created response', () async {
    final client = MockClient((request) async {
      expect(request.url.toString(), 'http://localhost:8080/auth/google');
      expect(jsonDecode(request.body), {'idToken': 'google-id-token'});
      return http.Response(
        jsonEncode({
          'accessToken': 'app-access-token',
          'refreshToken': 'app-refresh-token',
          'username': 'testuser',
          'email': 'test@example.com',
          'role': 'USER',
        }),
        201,
      );
    });
    final service = GoogleAuthService(
      baseUrl: 'http://localhost:8080',
      client: client,
    );

    final result = await service.exchangeIdToken('google-id-token');

    expect(result, isA<AuthResponse>());
    expect(result?.accessToken, 'app-access-token');
    expect(result?.refreshToken, 'app-refresh-token');
    expect(result?.username, 'testuser');
    expect(result?.email, 'test@example.com');
    expect(result?.role, 'USER');

    service.dispose();
  });

  test('exchangeIdToken rejects a non-2xx response', () async {
    final client = MockClient(
      (request) async => http.Response(jsonEncode({'error': 'bad'}), 401),
    );
    final service = GoogleAuthService(
      baseUrl: 'http://localhost:8080',
      client: client,
    );

    expect(await service.exchangeIdToken('google-id-token'), isNull);

    service.dispose();
  });

  test(
    'exchangeIdToken throws AccountDeactivatedFailure on 403 response',
    () async {
      final client = MockClient(
        (request) async => http.Response(
          jsonEncode({
            'error': 'Account deactivated',
            'code': 'ACCOUNT_DEACTIVATED',
          }),
          403,
        ),
      );
      final service = GoogleAuthService(
        baseUrl: 'http://localhost:8080',
        client: client,
      );

      await expectLater(
        service.exchangeIdToken('google-id-token'),
        throwsA(isA<AccountDeactivatedFailure>()),
      );

      service.dispose();
    },
  );
}
