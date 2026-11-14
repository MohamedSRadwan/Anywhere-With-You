import 'package:frontend/core/API/api_client.dart';
import 'package:dio/dio.dart';

class LoginService {
  final ApiClient apiClient;

  LoginService({required this.apiClient});

  Future<Response<dynamic>> signUp(
    String email,
    String username,
    String password,
  ) {
    print("the base url is: ${apiClient.baseUrl}");
    print('signUp called with email: $email, username: $username, password: $password');
    return apiClient.post(
      '/auth/signup',
      data: {'email': email, 'username': username, 'password': password},
    );
  }

  Future<Response<dynamic>> signIn(String email, String password) {
    print("the base url is: ${apiClient.baseUrl}");
    print('signIn called with email: $email, password: $password');
    return apiClient.post(
      '/auth/signin',
      data: {'email': email, 'password': password},
    );
  }
}
