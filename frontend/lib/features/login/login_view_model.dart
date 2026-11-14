import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:dio/dio.dart';
import 'package:frontend/core/API/api_client.dart';
import 'package:frontend/core/services/startup_storage.dart';
import 'package:frontend/features/login/login_service.dart';
import 'package:frontend/localization/app_localizations.dart';

final loginServiceProvider = Provider<LoginService>((ref) {
  return LoginService(apiClient: ApiClient(Dio()));
});

final loginViewModelProvider =
    ChangeNotifierProvider.autoDispose<LoginViewModel>(
      (ref) => LoginViewModel(
        ref.read(startupStorageProvider),
        ref.read(loginServiceProvider),
      ),
    );

class LoginViewModel extends ChangeNotifier {
  LoginViewModel(this._storage, this._loginService);

  final StartupStorage _storage;
  final LoginService _loginService;
  bool isLoading = false;
  bool obscurePassword = true;
  String? message;

  void togglePasswordVisibility() {
    obscurePassword = !obscurePassword;
    notifyListeners();
  }

  Future<bool> signIn({
    required String email,
    required String password,
    required AppLocalizations l10n,
  }) async {
    if (email.trim().isEmpty) return _fail(l10n.enterEmail);
    if (password.length < 6) return _fail(l10n.passwordTooShort);

    isLoading = true;
    message = null;
    notifyListeners();
    try {
      await _loginService.signIn(email.trim(), password);
      await _storage.saveAuthData(email: email.trim(), username: '');
      isLoading = false;
      message = l10n.signInRequestReceived;
      notifyListeners();
      return true;
    } on DioException {
      return _fail(l10n.authRequestFailed);
    }
  }

  Future<bool> signUp({
    required String username,
    required String email,
    required String password,
    required AppLocalizations l10n,
  }) async {
    if (username.trim().isEmpty) return _fail(l10n.enterUsername);
    if (email.trim().isEmpty) return _fail(l10n.enterEmail);
    if (password.length < 6) return _fail(l10n.passwordTooShort);

    isLoading = true;
    message = null;
    notifyListeners();
    try {
      await _loginService.signUp(email.trim(), username.trim(), password);
      await _storage.saveAuthData(
        email: email.trim(),
        username: username.trim(),
      );
      isLoading = false;
      message = l10n.signUpRequestReceived;
      notifyListeners();
      return true;
    } on DioException {
      return _fail(l10n.authRequestFailed);
    }
  }

  bool _fail(String error) {
    isLoading = false;
    message = error;
    notifyListeners();
    return false;
  }
}
