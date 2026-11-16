import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/core/API/api_client.dart';
import 'package:frontend/core/services/startup_storage.dart';

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  return AuthRepository(
    apiClient: ApiClient(Dio()),
    storage: ref.read(startupStorageProvider),
  );
});

class AuthRepository {
  AuthRepository({required this.apiClient, required this.storage});

  final ApiClient apiClient;
  final StartupStorage storage;

  Future<void> signIn({
    required String email,
    required String password,
  }) async {
    try {
      final response = await apiClient.post(
        '/auth/signin',
        data: {'email': email, 'password': password},
      );
      print("token: " + response.data['token']);
      await storage.saveAuthData(email: email, username: '', authToken: response.data['token']); // Save the auth token if needed
    } on DioException {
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
      print("token: " + response.data['token']);
      await storage.saveAuthData(email: email, username: username, authToken: response.data['token']);
    } on DioException {
      throw const AuthFailure();
    }
  }
}

class AuthFailure implements Exception {
  const AuthFailure();
}
