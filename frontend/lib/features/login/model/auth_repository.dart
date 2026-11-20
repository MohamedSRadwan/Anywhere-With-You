import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/core/API/api_client.dart';
import 'package:frontend/core/services/startup_storage.dart';
import 'auth_response.dart';

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  final storage = ref.read(startupStorageProvider);
  final apiClient = ApiClient(Dio(), storage: storage);
  final repository = AuthRepository(apiClient: apiClient, storage: storage);
  apiClient.onRefreshAccessToken = repository.refresh;
  return repository;
});

class AuthRepository {
  AuthRepository({required this.apiClient, required this.storage});

  final ApiClient apiClient;
  final StartupStorage storage;

  Future<void> signIn({required String email, required String password}) async {
    debugPrint('[Auth][SignIn] Starting password sign-in');
    try {
      final response = await apiClient.post(
        '/auth/signin',
        data: {'email': email, 'password': password},
      );
      await _saveAuthResponse(response);
      debugPrint('[Auth][SignIn] Password sign-in succeeded');
    } on DioException catch (error) {
      _logRequestFailure('SignIn', error);
      throw const AuthFailure();
    }
  }

  Future<void> signUp({
    required String username,
    required String email,
    required String password,
  }) async {
    debugPrint('[Auth][SignUp] Starting account registration');
    try {
      final response = await apiClient.post(
        '/auth/signup',
        data: {'email': email, 'username': username, 'password': password},
      );
      await _saveAuthResponse(response);
      debugPrint('[Auth][SignUp] Account registration succeeded');
    } on DioException catch (error) {
      _logRequestFailure('SignUp', error);
      throw const AuthFailure();
    }
  }

  Future<bool> refresh() async {
    debugPrint('[Auth][Refresh] Starting access-token refresh');
    final refreshToken = await storage.getRefreshToken();
    if (refreshToken == null || refreshToken.isEmpty) {
      debugPrint('[Auth][Refresh] No refresh token is available');
      return false;
    }

    try {
      final response = await apiClient.post(
        '/auth/refresh',
        data: {'refreshToken': refreshToken},
      );
      await _saveAuthResponse(response);
      debugPrint('[Auth][Refresh] Access-token refresh succeeded');
      return true;
    } on DioException catch (error) {
      _logRequestFailure('Refresh', error);
      debugPrint(
        '[Auth][Refresh] Access-token refresh failed; clearing auth data',
      );
      await storage.clearAuthData();
      return false;
    }
  }

  Future<void> logout() async {
    debugPrint('[Auth][Logout] Starting logout');
    final refreshToken = await storage.getRefreshToken();

    if (refreshToken == null || refreshToken.isEmpty) {
      debugPrint(
        '[Auth][Logout] No refresh token available for backend logout',
      );
    } else {
      try {
        await apiClient.post(
          '/auth/logout',
          data: {'refreshToken': refreshToken},
        );
        debugPrint('[Auth][Logout] Backend logout succeeded');
      } on DioException catch (error) {
        _logRequestFailure('Logout', error);
        debugPrint(
          '[Auth][Logout] Backend logout failed; continuing with local logout',
        );
      }
    }

    await storage.clearAuthData();
    debugPrint('[Auth][Logout] Local authentication data cleared');
  }

  Future<void> _saveAuthResponse(Response response) async {
    try {
      final authResponse = AuthResponse.fromJson(
        Map<String, dynamic>.from(response.data as Map),
      );
      await storage.saveAuthData(authResponse);
      debugPrint('[Auth][Storage] Authentication response saved');
    } on TypeError catch (error) {
      debugPrint(
        '[Auth][Storage] Authentication response parsing failed: '
        '${error.runtimeType}',
      );
      rethrow;
    }
  }

  void _logRequestFailure(String operation, DioException error) {
    final serverError = error.response?.data is Map
        ? (error.response!.data as Map)['error']
        : null;
    debugPrint(
      '[Auth][$operation] Backend request failed '
      'status=${error.response?.statusCode ?? 'network'} '
      'type=${error.type} '
      'reason=${serverError ?? error.message ?? 'unknown'}',
    );
  }
}

class AuthFailure implements Exception {
  const AuthFailure();
}
