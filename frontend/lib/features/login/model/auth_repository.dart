import 'package:dio/dio.dart';

import 'dart:developer' as developer;

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';

import 'auth_response.dart';

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  return AuthRepository(
    apiClient: ref.watch(apiClientProvider),
    storage: ref.read(authStorageProvider),
  );
});

class AuthRepository {
  AuthRepository({required this.apiClient, required this.storage});

  final ApiClient apiClient;
  final AuthStorage storage;

  Future<void> signIn({required String email, required String password}) async {
    try {
      final response = await apiClient.post(
        '/auth/signin',
        data: {'email': email, 'password': password},
      );
      await _saveAuthResponse(response);
    } on DioException catch (error) {
      _logRequestFailure('SignIn', error);
      if (_isDeactivatedError(
        error.response?.statusCode,
        error.response?.data,
      )) {
        throw const AccountDeactivatedFailure();
      }
      throw const AuthFailure();
    }
  }

  Future<void> signUp({
    required String username,
    required String email,
    required String password,
  }) async {
    try {
      final response = await apiClient.post(
        '/auth/signup',
        data: {'email': email, 'username': username, 'password': password},
      );
      await _saveAuthResponse(response);
    } on DioException catch (error) {
      _logRequestFailure('SignUp', error);
      if (error.response?.statusCode == 409) {
        throw const EmailAlreadyInUseFailure();
      }
      throw const AuthFailure();
    }
  }

  Future<bool> refresh() => apiClient.refreshAccessToken();

  Future<void> logout() async {
    final refreshToken = await storage.getRefreshToken();

    if (refreshToken != null && refreshToken.isNotEmpty) {
      try {
        await apiClient.post(
          '/auth/logout',
          data: {'refreshToken': refreshToken},
        );
      } on DioException catch (error) {
        _logRequestFailure('Logout', error);
      }
    }

    await storage.clearAuthData();
  }

  Future<void> _saveAuthResponse(Response response) async {
    try {
      final authResponse = AuthResponse.fromJson(
        Map<String, dynamic>.from(response.data as Map),
      );
      await storage.saveAuthData(authResponse);
    } catch (error) {
      developer.log(
        'Authentication response parsing failed',
        name: 'auth',
        error: error,
      );
      throw const AuthFailure();
    }
  }

  void _logRequestFailure(String operation, DioException error) {
    final serverError = error.response?.data is Map
        ? (error.response!.data as Map)['error']
        : null;
    developer.log(
      '$operation request failed: '
      'status=${error.response?.statusCode ?? 'network'} '
      'type=${error.type} '
      'reason=${serverError ?? error.message ?? 'unknown'}',
      name: 'auth',
      error: error,
    );
  }

  bool _isDeactivatedError(int? statusCode, dynamic data) {
    if (statusCode == 403) return true;
    if (data is Map) {
      final code = data['code']?.toString().toUpperCase();
      if (code == 'ACCOUNT_DEACTIVATED') return true;
    }
    return false;
  }
}

class AuthFailure implements Exception {
  const AuthFailure();
}

class AccountDeactivatedFailure extends AuthFailure {
  const AccountDeactivatedFailure();
}

class EmailAlreadyInUseFailure extends AuthFailure {
  const EmailAlreadyInUseFailure();
}
