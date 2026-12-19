import 'dart:developer' as developer;

import 'package:dio/dio.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:anywhere_with_you/features/login/model/auth_response.dart';

/// Exchanges a Google ID token for the app's JWT pair through the shared
/// [ApiClient], keeping auth error handling and base URL handling consistent
/// with the email/password flows.
class GoogleAuthService {
  GoogleAuthService({required this.apiClient});

  final ApiClient apiClient;

  Future<AuthResponse?> exchangeIdToken(String idToken) async {
    try {
      final response = await apiClient.post(
        '/auth/google',
        data: {'idToken': idToken},
      );
      return AuthResponse.fromJson(
        Map<String, dynamic>.from(response.data as Map),
      );
    } on DioException catch (error) {
      final statusCode = error.response?.statusCode;
      final data = error.response?.data;
      if (statusCode == 403 ||
          (data is Map &&
              data['code']?.toString().toUpperCase() ==
                  'ACCOUNT_DEACTIVATED')) {
        throw const AccountDeactivatedFailure();
      }
      developer.log(
        'Backend rejected Google authentication '
        'status=${statusCode ?? 'network'}',
        name: 'auth',
        error: error,
      );
      return null;
    } catch (error) {
      developer.log(
        'Backend response did not match the auth contract',
        name: 'auth',
        error: error,
      );
      return null;
    }
  }
}
