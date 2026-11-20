import 'package:shared_preferences/shared_preferences.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/features/login/model/auth_response.dart';

final startupStorageProvider = Provider<StartupStorage>(
  (ref) => StartupStorage(),
);

final storedAuthDataProvider = FutureProvider<StoredAuthData?>((ref) {
  return ref.read(startupStorageProvider).getStoredAuthData();
});

/*
  TODO: store the refresh token using secure platform storage
  such as flutter_secure_storage,
  rather than SharedPreferences.
  The access token can remain memory-only or have a shorter-lived local cache.
*/

class StartupStorage {
  static const _onboardingCompletedKey = 'onboarding_completed';
  static const _authDataKey = 'auth_data';
  static const _authTokenKey = 'auth_token';
  static const _accessTokenKey = 'access_token';
  static const _refreshTokenKey = 'refresh_token';

  Future<bool> hasCompletedOnboarding() async {
    final preferences = await SharedPreferences.getInstance();
    return preferences.getBool(_onboardingCompletedKey) ?? false;
  }

  Future<void> completeOnboarding() async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.setBool(_onboardingCompletedKey, true);
  }

  Future<bool> hasAuthData() async {
    final preferences = await SharedPreferences.getInstance();
    return preferences.getString(_authDataKey)?.isNotEmpty ?? false;
  }

  Future<StoredAuthData?> getStoredAuthData() async {
    final preferences = await SharedPreferences.getInstance();
    final rawAuthData = preferences.getString(_authDataKey);
    if (rawAuthData == null || rawAuthData.isEmpty) return null;

    final parts = rawAuthData.split('|');
    if (parts.length != 3 || parts.any((part) => part.isEmpty)) return null;

    return StoredAuthData(username: parts[0], email: parts[1], role: parts[2]);
  }

  Future<String?> getAuthToken() async {
    final preferences = await SharedPreferences.getInstance();
    return preferences.getString(_authTokenKey);
  }

  Future<String?> getAccessToken() async {
    final preferences = await SharedPreferences.getInstance();
    return preferences.getString(_accessTokenKey);
  }

  Future<String?> getRefreshToken() async {
    final preferences = await SharedPreferences.getInstance();
    return preferences.getString(_refreshTokenKey);
  }

  Future<void> saveAuthData(AuthResponse authResponse) async {
    final preferences = await SharedPreferences.getInstance();

    await preferences.setString(
      _authDataKey,
      '${authResponse.username}|${authResponse.email}|${authResponse.role}',
    );
    await preferences.setString(_accessTokenKey, authResponse.accessToken);
    await preferences.setString(_refreshTokenKey, authResponse.refreshToken);
  }

  Future<void> clearAuthData() async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.remove(_authDataKey);
    await preferences.remove(_accessTokenKey);
    await preferences.remove(_refreshTokenKey);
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
