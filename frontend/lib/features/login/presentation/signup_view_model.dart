import 'package:flutter/foundation.dart';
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
      debugPrint('[Auth][SignUp] Validation failed: username is empty');
      _fail(AuthError.invalidUsername);
      return false;
    }
    if (normalizedEmail.isEmpty) {
      debugPrint('[Auth][SignUp] Validation failed: email is empty');
      _fail(AuthError.invalidEmail);
      return false;
    }
    if (password.length < 6) {
      debugPrint('[Auth][SignUp] Validation failed: password is too short');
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
      debugPrint('[Auth][SignUp] View-model state changed to success');
      return true;
    } on AuthFailure {
      debugPrint('[Auth][SignUp] View-model state changed to failure');
      _fail(AuthError.requestFailed);
      return false;
    }
  }

  void togglePasswordVisibility() {
    state = state.copyWith(passwordObscured: !state.passwordObscured);
  }

  void _fail(AuthError error) {
    debugPrint('[Auth][SignUp] Failure reason: $error');
    state = AuthState(status: AuthStatus.failure, error: error);
  }
}
