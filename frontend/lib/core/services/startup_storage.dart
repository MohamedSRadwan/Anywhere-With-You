import 'package:shared_preferences/shared_preferences.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

final startupStorageProvider = Provider<StartupStorage>(
  (ref) => StartupStorage(),
);

class StartupStorage {
  static const _onboardingCompletedKey = 'onboarding_completed';
  static const _authDataKey = 'auth_data';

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

  Future<void> saveAuthData({
    required String email,
    required String username,
  }) async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.setString(_authDataKey, '$username|$email');
  }

  Future<void> clearAuthData() async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.remove(_authDataKey);
  }
}
