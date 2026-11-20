import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/features/login/model/auth_repository.dart';
import 'package:frontend/features/login/model/auth_state.dart';

final loginViewModelProvider =
    NotifierProvider.autoDispose<LoginViewModel, AuthState>(LoginViewModel.new);

class LoginViewModel extends AutoDisposeNotifier<AuthState> {
  @override
  AuthState build() => const AuthState();

  Future<bool> signIn({required String email, required String password}) async {
    final normalizedEmail = email.trim();
    if (normalizedEmail.isEmpty) {
      debugPrint('[Auth][SignIn] Validation failed: email is empty');
      _fail(AuthError.invalidEmail);
      return false;
    }
    if (password.length < 6) {
      debugPrint('[Auth][SignIn] Validation failed: password is too short');
      _fail(AuthError.passwordTooShort);
      return false;
    }

    state = const AuthState(status: AuthStatus.loading);
    try {
      await ref
          .read(authRepositoryProvider)
          .signIn(email: normalizedEmail, password: password);
      state = const AuthState(status: AuthStatus.success);
      debugPrint('[Auth][SignIn] View-model state changed to success');
      return true;
    } on AuthFailure {
      debugPrint('[Auth][SignIn] View-model state changed to failure');
      _fail(AuthError.requestFailed);
      return false;
    }
  }

  void togglePasswordVisibility() {
    state = state.copyWith(passwordObscured: !state.passwordObscured);
  }

  void _fail(AuthError error) {
    debugPrint('[Auth][SignIn] Failure reason: $error');
    state = AuthState(status: AuthStatus.failure, error: error);
  }
}
