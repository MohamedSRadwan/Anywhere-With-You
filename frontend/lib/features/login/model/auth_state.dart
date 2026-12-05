enum AuthStatus { idle, loading, success, failure }

enum AuthError {
  invalidUsername,
  invalidEmail,
  passwordTooShort,
  requestFailed,
  accountDeactivated,
}

class AuthState {
  const AuthState({
    this.status = AuthStatus.idle,
    this.error,
    this.passwordObscured = true,
  });

  final AuthStatus status;
  final AuthError? error;
  final bool passwordObscured;

  bool get isLoading => status == AuthStatus.loading;

  AuthState copyWith({
    AuthStatus? status,
    AuthError? error,
    bool clearError = false,
    bool? passwordObscured,
  }) {
    return AuthState(
      status: status ?? this.status,
      error: clearError ? null : error ?? this.error,
      passwordObscured: passwordObscured ?? this.passwordObscured,
    );
  }
}
