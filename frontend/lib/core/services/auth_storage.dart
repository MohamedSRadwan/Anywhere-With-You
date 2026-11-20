import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:frontend/features/login/model/auth_response.dart';

final authStorageProvider = Provider<AuthStorage>((ref) => AuthStorage());

final storedAuthDataProvider = FutureProvider<StoredAuthData?>((ref) {
  return ref.read(authStorageProvider).getStoredAuthData();
});

class AuthStorage {
  AuthStorage({FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();

  static const _authDataKey = 'auth_data';
  static const _accessTokenKey = 'access_token';
  static const _refreshTokenKey = 'refresh_token';

  final FlutterSecureStorage _storage;

  Future<bool> hasAuthData() async {
    final authData = await _storage.read(key: _authDataKey);
    return authData?.isNotEmpty ?? false;
  }

  Future<StoredAuthData?> getStoredAuthData() async {
    final rawAuthData = await _storage.read(key: _authDataKey);
    if (rawAuthData == null || rawAuthData.isEmpty) return null;

    final parts = rawAuthData.split('|');
    if (parts.length != 3 || parts.any((part) => part.isEmpty)) return null;

    return StoredAuthData(username: parts[0], email: parts[1], role: parts[2]);
  }

  Future<String?> getAccessToken() => _storage.read(key: _accessTokenKey);

  Future<String?> getRefreshToken() => _storage.read(key: _refreshTokenKey);

  Future<void> saveAuthData(AuthResponse authResponse) async {
    await _storage.write(
      key: _authDataKey,
      value: '${authResponse.username}|${authResponse.email}|${authResponse.role}',
    );
    await _storage.write(
      key: _accessTokenKey,
      value: authResponse.accessToken,
    );
    await _storage.write(
      key: _refreshTokenKey,
      value: authResponse.refreshToken,
    );
  }

  Future<void> clearAuthData() async {
    await _storage.delete(key: _authDataKey);
    await _storage.delete(key: _accessTokenKey);
    await _storage.delete(key: _refreshTokenKey);
  }
}

class StoredAuthData {
  const StoredAuthData({
    required this.username,
    required this.email,
    required this.role,
  });

  final String username;
  final String email;
  final String role;
}
