import 'dart:developer' as developer;
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/features/login/model/auth_repository.dart';
import 'package:frontend/features/login/model/auth_state.dart';

final signupViewModelProvider =
    NotifierProvider.autoDispose<SignupViewModel, AuthState>(
      SignupViewModel.new,
    );

class SignupViewModel extends AutoDisposeNotifier<AuthState> {
  @override
  AuthState build() => const AuthState();

  Future<bool> signUp({
    required String username,
    required String email,
    required String password,
  }) async {
    final normalizedUsername = username.trim();
    final normalizedEmail = email.trim();
    if (normalizedUsername.isEmpty) {
      _fail(AuthError.invalidUsername);
      return false;
    }
    if (normalizedEmail.isEmpty) {
      _fail(AuthError.invalidEmail);
      return false;
    }
    if (password.length < 6) {
      _fail(AuthError.passwordTooShort);
      return false;
    }

    state = const AuthState(status: AuthStatus.loading);
    try {
      await ref
          .read(authRepositoryProvider)
          .signUp(
            username: normalizedUsername,
            email: normalizedEmail,
            password: password,
          );
      state = const AuthState(status: AuthStatus.success);
      return true;
    } on AuthFailure {
      _fail(AuthError.requestFailed);
      return false;
    }
  }

  void togglePasswordVisibility() {
    state = state.copyWith(passwordObscured: !state.passwordObscured);
  }

  void _fail(AuthError error) {
    developer.log('Sign-up failed', name: 'auth', error: error);
    state = AuthState(status: AuthStatus.failure, error: error);
  }
}
