import 'package:shared_preferences/shared_preferences.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

final startupStorageProvider = Provider<StartupStorage>(
  (ref) => StartupStorage(),
);

class StartupStorage {
  static const _onboardingCompletedKey = 'onboarding_completed';
  static const _authDataKey = 'auth_data';
  static const _authTokenKey = 'auth_token';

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
  Future<String?> getAuthToken() async {
    final preferences = await SharedPreferences.getInstance();
    return preferences.getString(_authTokenKey);
  }

  Future<void> saveAuthData({
    required String email,
    required String username,
    required String authToken,
  }) async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.setString(_authDataKey, '$username|$email');
    await preferences.setString(_authTokenKey, authToken);
  }

  Future<void> clearAuthData() async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.remove(_authDataKey);
    await preferences.remove(_authTokenKey);
  }
}
