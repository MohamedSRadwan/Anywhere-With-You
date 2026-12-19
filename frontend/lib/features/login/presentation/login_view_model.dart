import 'dart:developer' as developer;

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:anywhere_with_you/features/login/model/auth_state.dart';
import 'package:anywhere_with_you/features/profilepage/presentation/user_profile_provider.dart';

final loginViewModelProvider = NotifierProvider<LoginViewModel, AuthState>(
  LoginViewModel.new,
);

class LoginViewModel extends Notifier<AuthState> {
  @override
  AuthState build() => const AuthState();

  Future<bool> signIn({required String email, required String password}) async {
    final normalizedEmail = email.trim();
    if (normalizedEmail.isEmpty) {
      _fail(AuthError.invalidEmail);
      return false;
    }
    if (!isValidEmail(normalizedEmail)) {
      _fail(AuthError.invalidEmailFormat);
      return false;
    }
    if (password.isEmpty) {
      _fail(AuthError.passwordRequired);
      return false;
    }

    state = const AuthState(status: AuthStatus.loading);
    try {
      await ref
          .read(authRepositoryProvider)
          .signIn(email: normalizedEmail, password: password);
      ref.invalidate(storedAuthDataProvider);
      ref.invalidate(userProfileProvider);
      state = const AuthState(status: AuthStatus.success);
      return true;
    } on AccountDeactivatedFailure {
      _fail(AuthError.accountDeactivated);
      return false;
    } on AuthFailure {
      _fail(AuthError.requestFailed);
      return false;
    }
  }

  void togglePasswordVisibility() {
    state = state.copyWith(passwordObscured: !state.passwordObscured);
  }

  void _fail(AuthError error) {
    developer.log('Sign-in failed', name: 'auth', error: error);
    state = AuthState(status: AuthStatus.failure, error: error);
  }
}
