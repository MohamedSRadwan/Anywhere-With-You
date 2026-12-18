import 'dart:convert';

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:anywhere_with_you/features/login/model/auth_response.dart';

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
    if (authData == null || authData.isEmpty) return false;
    final accessToken = await _storage.read(key: _accessTokenKey);
    final refreshToken = await _storage.read(key: _refreshTokenKey);
    return (accessToken?.isNotEmpty ?? false) &&
        (refreshToken?.isNotEmpty ?? false);
  }

  /// Whether the stored access token is expired or missing. Tokens are JWTs
  /// whose `exp` claim is a Unix timestamp in seconds. A token that cannot be
  /// parsed is treated as expired so the app attempts a refresh.
  Future<bool> isAccessTokenExpired({
    Duration leeway = const Duration(seconds: 30),
  }) async {
    final token = await getAccessToken();
    if (token == null || token.isEmpty) return true;
    final expiry = _decodeJwtExpiry(token);
    if (expiry == null) return true;
    return DateTime.now().toUtc().add(leeway).isAfter(expiry);
  }

  static DateTime? _decodeJwtExpiry(String token) {
    final parts = token.split('.');
    if (parts.length != 3) return null;
    try {
      final payload = utf8.decode(base64Url.decode(base64Url.normalize(parts[1])));
      final decoded = jsonDecode(payload);
      if (decoded is Map<String, dynamic>) {
        final exp = decoded['exp'];
        if (exp is num) {
          return DateTime.fromMillisecondsSinceEpoch(
            exp.toInt() * 1000,
            isUtc: true,
          );
        }
      }
    } catch (_) {
      return null;
    }
    return null;
  }

  Future<StoredAuthData?> getStoredAuthData() async {
    final rawAuthData = await _storage.read(key: _authDataKey);
    if (rawAuthData == null || rawAuthData.isEmpty) return null;
    return _decode(rawAuthData);
  }

  Future<String?> getAccessToken() => _storage.read(key: _accessTokenKey);

  Future<String?> getRefreshToken() => _storage.read(key: _refreshTokenKey);

  Future<void> saveAuthData(AuthResponse authResponse) async {
    await _writeAuthData(
      StoredAuthData(
        username: authResponse.username,
        email: authResponse.email,
        role: authResponse.role,
      ),
    );
    await _storage.write(key: _accessTokenKey, value: authResponse.accessToken);
    await _storage.write(
      key: _refreshTokenKey,
      value: authResponse.refreshToken,
    );
  }

  /// Rewrites only the stored username (after a successful profile edit).
  Future<void> updateUsername(String username) async {
    final current = await getStoredAuthData();
    if (current == null) return;
    await _writeAuthData(
      StoredAuthData(
        username: username,
        email: current.email,
        role: current.role,
      ),
    );
  }

  Future<void> clearAuthData() async {
    await _storage.delete(key: _authDataKey);
    await _storage.delete(key: _accessTokenKey);
    await _storage.delete(key: _refreshTokenKey);
  }

  Future<void> _writeAuthData(StoredAuthData data) {
    return _storage.write(
      key: _authDataKey,
      value: jsonEncode({
        'username': data.username,
        'email': data.email,
        'role': data.role,
      }),
    );
  }

  /// New format is JSON. Falls back to the legacy `username|email|role`
  /// format so users who are already logged in stay logged in; their entry
  /// is rewritten as JSON the next time auth data is saved or updated.
  StoredAuthData? _decode(String raw) {
    try {
      final json = jsonDecode(raw);
      if (json is Map<String, dynamic>) {
        final username = json['username'];
        final email = json['email'];
        final role = json['role'];
        if (username is String &&
            email is String &&
            role is String &&
            username.isNotEmpty &&
            email.isNotEmpty &&
            role.isNotEmpty) {
          return StoredAuthData(username: username, email: email, role: role);
        }
        return null;
      }
    } on FormatException {
      // Not JSON: try the legacy format below.
    }

    final parts = raw.split('|');
    if (parts.length != 3 || parts.any((part) => part.isEmpty)) return null;
    return StoredAuthData(username: parts[0], email: parts[1], role: parts[2]);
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
