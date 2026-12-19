import 'dart:async';
import 'dart:developer' as developer;

import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/widgets/app_logo.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:anywhere_with_you/features/login/model/auth_response.dart';
import 'package:anywhere_with_you/features/login/model/auth_state.dart';
import 'package:anywhere_with_you/features/login/model/google_auth_service.dart';
import 'package:anywhere_with_you/features/login/presentation/login_view_model.dart';
import 'package:anywhere_with_you/features/profilepage/presentation/user_profile_provider.dart';
import 'package:anywhere_with_you/features/login/widgets/google_sign_in_button.dart'
    if (dart.library.js_interop) 'package:anywhere_with_you/features/login/widgets/google_sign_in_button_web.dart'
    as google_sign_in_button;
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';
import 'package:google_sign_in/google_sign_in.dart';

class LoginPage extends ConsumerStatefulWidget {
  const LoginPage({super.key});

  @override
  ConsumerState<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends ConsumerState<LoginPage> {
  final _formKey = GlobalKey<FormState>();
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();
  StreamSubscription<GoogleSignInAuthenticationEvent>? _googleAuthSubscription;
  bool _isGoogleSigningIn = false;

  @override
  void initState() {
    super.initState();
    final googleSignIn = GoogleSignIn.instance;
    _googleAuthSubscription = googleSignIn.authenticationEvents.listen(
      _handleGoogleAuthenticationEvent,
      onError: _handleGoogleAuthenticationError,
    );
    if (!kIsWeb) {
      unawaited(_attemptLightweightAuthentication());
    }
  }

  /// Tries to restore a previous Google session silently.
  ///
  /// This is best-effort: some platforms (and widget tests) do not implement
  /// lightweight authentication, and a failure here must not break the login
  /// page.
  Future<void> _attemptLightweightAuthentication() async {
    try {
      await GoogleSignIn.instance.attemptLightweightAuthentication();
    } catch (error) {
      developer.log(
        'Lightweight Google authentication unavailable',
        name: 'auth',
        error: error,
      );
    }
  }

  @override
  void dispose() {
    _googleAuthSubscription?.cancel();
    _emailController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  Future<void> _handleGoogleAuthenticationEvent(
    GoogleSignInAuthenticationEvent event,
  ) async {
    if (event is! GoogleSignInAuthenticationEventSignIn || !mounted) return;
    final idToken = event.user.authentication.idToken;
    if (idToken == null) {
      _handleGoogleAuthenticationError('Google did not return an ID token.');
      return;
    }

    AuthResponse? appAuth;
    try {
      final googleAuthService = GoogleAuthService(
        apiClient: ref.read(apiClientProvider),
      );
      appAuth = await googleAuthService.exchangeIdToken(idToken);
    } catch (error, stackTrace) {
      developer.log(
        'Google token exchange failed',
        name: 'auth',
        error: error,
        stackTrace: stackTrace,
      );
      _handleGoogleAuthenticationError(error);
      return;
    }
    if (appAuth == null || !mounted) {
      _handleGoogleAuthenticationError('Google authentication was rejected.');
      return;
    }
    try {
      await ref.read(authStorageProvider).saveAuthData(appAuth);
      ref.invalidate(storedAuthDataProvider);
      ref.invalidate(userProfileProvider);
    } catch (error, stackTrace) {
      developer.log(
        'Google auth persistence failed',
        name: 'auth',
        error: error,
        stackTrace: stackTrace,
      );
      _handleGoogleAuthenticationError(error);
      return;
    }
    if (!mounted) return;

    context.go('/home');
  }

  void _handleGoogleAuthenticationError(Object error) {
    if (!mounted) return;
    final l10n = AppLocalizations.of(context)!;
    final message = error is AccountDeactivatedFailure
        ? l10n.accountDeactivatedError
        : l10n.authRequestFailed;
    ScaffoldMessenger.of(context)
        .showSnackBar(SnackBar(content: Text(message)));
  }

  Future<void> _signInWithGoogle() async {
    if (_isGoogleSigningIn) return;
    setState(() => _isGoogleSigningIn = true);
    try {
      if (!GoogleSignIn.instance.supportsAuthenticate()) {
        return;
      }

      await GoogleSignIn.instance.authenticate();
    } on GoogleSignInException catch (error) {
      developer.log('Google authentication failed', name: 'auth', error: error);
      _handleGoogleAuthenticationError(error);
    } finally {
      if (mounted) {
        setState(() => _isGoogleSigningIn = false);
      }
    }
  }

  Future<void> _submit() async {
    if (!(_formKey.currentState?.validate() ?? false)) return;
    final success = await ref
        .read(loginViewModelProvider.notifier)
        .signIn(
          email: _emailController.text,
          password: _passwordController.text,
        );
    if (success && mounted) {
      ref.invalidate(startupDestinationProvider);
      context.go('/home');
    }
  }

  void _onForgotPassword() {
    final l10n = AppLocalizations.of(context)!;
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(l10n.comingSoon)));
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(loginViewModelProvider);
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final backgroundColor = theme.brightness == Brightness.dark
        ? theme.scaffoldBackgroundColor
        : Colors.white;

    return Scaffold(
      backgroundColor: backgroundColor,
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 20),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 430),
              child: Form(
                key: _formKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    const Center(
                      child: AppLogo(
                        variant: AppLogoVariant.horizontal,
                        height: 68,
                      ),
                    ),
                    const SizedBox(height: 28),
                    Text(
                      l10n.welcomeBack,
                      textAlign: TextAlign.start,
                      style: theme.textTheme.headlineSmall?.copyWith(
                        fontSize: 26,
                        fontWeight: FontWeight.w700,
                        color: colors.primaryText,
                      ),
                    ),
                    const SizedBox(height: 6),
                    Text(
                      l10n.signInSubtitle,
                      textAlign: TextAlign.start,
                      style: theme.textTheme.bodyMedium?.copyWith(
                        fontSize: 14,
                        color: colors.secondaryText,
                      ),
                    ),
                    const SizedBox(height: 24),
                    _FieldLabel(label: l10n.email),
                    const SizedBox(height: 8),
                    Directionality(
                      textDirection: TextDirection.ltr,
                      child: TextFormField(
                        controller: _emailController,
                        keyboardType: TextInputType.emailAddress,
                        textInputAction: TextInputAction.next,
                        decoration: InputDecoration(
                          hintText: l10n.emailHint,
                          prefixIcon: Icon(
                            Icons.mail_outline,
                            color: colors.secondaryText,
                          ),
                        ),
                        validator: (value) {
                          final email = value?.trim() ?? '';
                          if (email.isEmpty) return l10n.enterEmail;
                          if (!isValidEmail(email)) {
                            return l10n.invalidEmailFormat;
                          }
                          return null;
                        },
                      ),
                    ),
                    const SizedBox(height: 16),
                    _FieldLabel(label: l10n.password),
                    const SizedBox(height: 8),
                    _PasswordField(
                      controller: _passwordController,
                      passwordObscured: state.passwordObscured,
                      onTogglePasswordVisibility: () => ref
                          .read(loginViewModelProvider.notifier)
                          .togglePasswordVisibility(),
                      onSubmitted: (_) => _submit(),
                    ),
                    const SizedBox(height: 4),
                    Align(
                      alignment: AlignmentDirectional.centerStart,
                      child: TextButton(
                        onPressed: _onForgotPassword,
                        style: TextButton.styleFrom(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 4,
                            vertical: 6,
                          ),
                          minimumSize: Size.zero,
                          tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                          foregroundColor: colors.accent,
                          textStyle: const TextStyle(
                            fontSize: 13,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                        child: Text(l10n.forgotPassword),
                      ),
                    ),
                    const SizedBox(height: 16),
                    _StatusMessage(error: state.error),
                    FilledButton(
                      onPressed: state.isLoading ? null : _submit,
                      child: state.isLoading
                          ? const _LoadingIndicator()
                          : Text(l10n.signIn),
                    ),
                    const Padding(
                      padding: EdgeInsets.symmetric(vertical: 20),
                      child: _DividerLabel(),
                    ),
                    google_sign_in_button.buildGoogleSignInButton(
                      context: context,
                      onPressed: _signInWithGoogle,
                      label: l10n.continueWithGoogle,
                      isLoading: _isGoogleSigningIn,
                    ),
                    const SizedBox(height: 24),
                    Wrap(
                      alignment: WrapAlignment.center,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      children: [
                        Text(
                          '${l10n.dontHaveAccount} ',
                          style: theme.textTheme.bodyMedium?.copyWith(
                            fontSize: 14,
                            color: colors.secondaryText,
                          ),
                        ),
                        GestureDetector(
                          onTap: () => context.go('/signup'),
                          child: Text(
                            l10n.signUp,
                            style: theme.textTheme.bodyMedium?.copyWith(
                              fontSize: 14,
                              fontWeight: FontWeight.w700,
                              color: theme.colorScheme.primary,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _FieldLabel extends StatelessWidget {
  const _FieldLabel({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Text(
      label,
      textAlign: TextAlign.start,
      style: TextStyle(
        fontSize: 14,
        fontWeight: FontWeight.w500,
        color: colors.primaryText,
      ),
    );
  }
}

class _PasswordField extends StatelessWidget {
  const _PasswordField({
    required this.controller,
    required this.passwordObscured,
    required this.onTogglePasswordVisibility,
    required this.onSubmitted,
  });

  final TextEditingController controller;
  final bool passwordObscured;
  final VoidCallback onTogglePasswordVisibility;
  final ValueChanged<String> onSubmitted;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final colors = Theme.of(context).extension<AppThemeColors>()!;

    return TextFormField(
      controller: controller,
      obscureText: passwordObscured,
      onFieldSubmitted: onSubmitted,
      decoration: InputDecoration(
        hintText: l10n.passwordHint,
        prefixIcon: Icon(Icons.lock_outline, color: colors.secondaryText),
        suffixIcon: IconButton(
          tooltip: passwordObscured ? l10n.showPassword : l10n.hidePassword,
          onPressed: onTogglePasswordVisibility,
          icon: Icon(
            passwordObscured
                ? Icons.visibility_outlined
                : Icons.visibility_off_outlined,
            color: colors.secondaryText,
          ),
        ),
      ),
      validator: (value) =>
          value == null || value.isEmpty ? l10n.enterPassword : null,
    );
  }
}

class _StatusMessage extends StatelessWidget {
  const _StatusMessage({required this.error});

  final AuthError? error;

  @override
  Widget build(BuildContext context) {
    if (error == null) return const SizedBox.shrink();
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;
    final message = switch (error!) {
      AuthError.invalidUsername => l10n.enterUsername,
      AuthError.invalidEmail => l10n.enterEmail,
      AuthError.invalidEmailFormat => l10n.invalidEmailFormat,
      AuthError.passwordRequired => l10n.enterPassword,
      AuthError.passwordTooShort => l10n.passwordTooShort,
      AuthError.requestFailed => l10n.authRequestFailed,
      AuthError.accountDeactivated => l10n.accountDeactivatedError,
      AuthError.emailAlreadyInUse => l10n.emailAlreadyInUse,
    };
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Text(
        message,
        textAlign: TextAlign.center,
        style: theme.textTheme.labelLarge?.copyWith(
          color: theme.colorScheme.error,
        ),
      ),
    );
  }
}

class _LoadingIndicator extends StatelessWidget {
  const _LoadingIndicator();

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 22,
      width: 22,
      child: CircularProgressIndicator(
        strokeWidth: 2.2,
        color: Theme.of(context).colorScheme.onPrimary,
      ),
    );
  }
}

class _DividerLabel extends StatelessWidget {
  const _DividerLabel();

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Row(
      children: [
        Expanded(child: Divider(color: colors.inputBorder)),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12),
          child: Text(
            AppLocalizations.of(context)!.or,
            style: Theme.of(context).textTheme.bodySmall
                ?.copyWith(color: colors.secondaryText),
          ),
        ),
        Expanded(child: Divider(color: colors.inputBorder)),
      ],
    );
  }
}
