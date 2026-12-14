import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/login/model/auth_response.dart';

void main() {
  setUp(() {
    FlutterSecureStorage.setMockInitialValues({});
  });

  test('saves, reads, updates username, and clears auth data', () async {
    final storage = AuthStorage();

    expect(await storage.hasAuthData(), isFalse);
    expect(await storage.getStoredAuthData(), isNull);

    await storage.saveAuthData(
      const AuthResponse(
        accessToken: 'access-123',
        refreshToken: 'refresh-456',
        username: 'admin',
        email: 'admin@awy.local',
        role: 'ADMIN',
      ),
    );

    expect(await storage.hasAuthData(), isTrue);
    expect(await storage.getAccessToken(), 'access-123');
    expect(await storage.getRefreshToken(), 'refresh-456');

    final stored = await storage.getStoredAuthData();
    expect(stored, isNotNull);
    expect(stored!.username, 'admin');
    expect(stored.email, 'admin@awy.local');
    expect(stored.role, 'ADMIN');

    await storage.updateUsername('super_admin');
    final updated = await storage.getStoredAuthData();
    expect(updated!.username, 'super_admin');
    expect(updated.role, 'ADMIN');

    await storage.clearAuthData();
    expect(await storage.hasAuthData(), isFalse);
    expect(await storage.getAccessToken(), isNull);
    expect(await storage.getRefreshToken(), isNull);
  });

  test('decodes legacy pipe-delimited auth_data format', () async {
    FlutterSecureStorage.setMockInitialValues({
      'auth_data': 'sara|sara@awy.local|MODERATOR',
    });

    final stored = await AuthStorage().getStoredAuthData();

    expect(stored, isNotNull);
    expect(stored!.username, 'sara');
    expect(stored.email, 'sara@awy.local');
    expect(stored.role, 'MODERATOR');
  });
}
