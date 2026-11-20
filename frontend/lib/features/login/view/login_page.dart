import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/core/themes/app_theme_colors.dart';
import 'package:frontend/features/login/model/auth_state.dart';
import 'package:frontend/features/login/model/auth_response.dart';
import 'package:frontend/features/login/presentation/login_view_model.dart';
import 'package:frontend/features/login/model/google_auth_service.dart';
import 'package:frontend/core/services/startup_storage.dart';
import 'package:frontend/localization/app_localizations.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:frontend/features/login/widgets/google_sign_in_button.dart'
    if (dart.library.js_interop) 'package:frontend/features/login/widgets/google_sign_in_button_web.dart'
    as google_sign_in_button;
import 'package:go_router/go_router.dart';
import 'package:frontend/core/startup/startup_gate.dart';

class LoginPage extends ConsumerStatefulWidget {
  const LoginPage({super.key});

  @override
  ConsumerState<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends ConsumerState<LoginPage> {
  final _formKey = GlobalKey<FormState>();
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();
  final _googleAuthService = GoogleAuthService();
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
      debugPrint(
        '[Frontend] Lightweight Google authentication unavailable: $error',
      );
    }
  }

  @override
  void dispose() {
    _googleAuthSubscription?.cancel();
    _googleAuthService.dispose();
    _emailController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  Future<void> _handleGoogleAuthenticationEvent(
    GoogleSignInAuthenticationEvent event,
  ) async {
    if (event is! GoogleSignInAuthenticationEventSignIn || !mounted) return;
    debugPrint('[Auth][Google] Google authentication event received');

    final idToken = event.user.authentication.idToken;
    if (idToken == null) {
      debugPrint('[Auth][Google] Google did not provide an ID token');
      _handleGoogleAuthenticationError('Google did not return an ID token.');
      return;
    }

    AuthResponse? appAuth;
    try {
      appAuth = await _googleAuthService.exchangeIdToken(idToken);
    } catch (error, stackTrace) {
      debugPrint(
        '[Frontend] Google token exchange failed: $error\n$stackTrace',
      );
      _handleGoogleAuthenticationError(error);
      return;
    }
    if (appAuth == null || !mounted) {
      debugPrint('[Auth][Google] Backend token exchange was rejected');
      _handleGoogleAuthenticationError('Google authentication was rejected.');
      return;
    }
    try {
      await ref.read(startupStorageProvider).saveAuthData(appAuth);
      debugPrint('[Auth][Google] Authentication data saved');
    } catch (error, stackTrace) {
      debugPrint(
        '[Frontend] Google auth persistence failed: $error\n$stackTrace',
      );
      _handleGoogleAuthenticationError(error);
      return;
    }
    if (!mounted) return;

    context.go('/home');
  }

  void _handleGoogleAuthenticationError(Object error) {
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(AppLocalizations.of(context)!.authRequestFailed)),
    );
  }

  Future<void> _signInWithGoogle() async {
    if (_isGoogleSigningIn) return;
    debugPrint('[Auth][Google] Sign-in button clicked');

    setState(() => _isGoogleSigningIn = true);
    try {
      if (!GoogleSignIn.instance.supportsAuthenticate()) {
        debugPrint('[Auth][Google] Google authentication is unsupported');
        return;
      }

      await GoogleSignIn.instance.authenticate();
      debugPrint('[Auth][Google] Google authentication completed');
    } on GoogleSignInException catch (error) {
      debugPrint('[Auth][Google] Google authentication failed: $error');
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
      context.go('/home');
      // This simply returns the StartupDestination
      // It routes us to the correct page
      // But why delicate that to that provider? The idea is that the pages that-
      // we can go to after login/signup have many options(homepage/onboarding/login again)-
      // This provider selects the correct option based on our current state
      ref.invalidate(startupDestinationProvider);
    }
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(loginViewModelProvider);
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 32),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 430),
              child: Form(
                key: _formKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    const _BrandHeader(),
                    const SizedBox(height: 34),
                    Text(
                      l10n.welcomeBack,
                      style: theme.textTheme.headlineSmall,
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 8),
                    Text(
                      l10n.signInSubtitle,
                      style: theme.textTheme.bodyMedium,
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 28),
                    TextFormField(
                      controller: _emailController,
                      keyboardType: TextInputType.emailAddress,
                      textInputAction: TextInputAction.next,
                      decoration: InputDecoration(
                        labelText: l10n.email,
                        prefixIcon: const Icon(Icons.email_outlined),
                      ),
                      validator: (value) =>
                          value == null || value.trim().isEmpty
                          ? l10n.enterEmail
                          : null,
                    ),
                    const SizedBox(height: 14),
                    _PasswordField(
                      controller: _passwordController,
                      passwordObscured: state.passwordObscured,
                      onTogglePasswordVisibility: () => ref
                          .read(loginViewModelProvider.notifier)
                          .togglePasswordVisibility(),
                      onSubmitted: (_) => _submit(),
                    ),
                    Align(
                      alignment: AlignmentDirectional.centerEnd,
                      child: TextButton(
                        onPressed: () {},
                        child: Text(l10n.forgotPassword),
                      ),
                    ),
                    _StatusMessage(error: state.error),
                    FilledButton(
                      onPressed: state.isLoading ? null : _submit,
                      child: state.isLoading
                          ? const _LoadingIndicator()
                          : Text(l10n.signIn),
                    ),
                    const SizedBox(height: 24),
                    const _DividerLabel(),
                    const SizedBox(height: 20),
                    google_sign_in_button.buildGoogleSignInButton(
                      context: context,
                      onPressed: _signInWithGoogle,
                      label: l10n.continueWithGoogle,
                      isLoading: _isGoogleSigningIn,
                    ),
                    const SizedBox(height: 20),
                    TextButton(
                      onPressed: () => context.go('/signup'),
                      child: Text(l10n.createNewAccount),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      l10n.legalNotice,
                      textAlign: TextAlign.center,
                      style: theme.textTheme.bodySmall?.copyWith(height: 1.4),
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

class _BrandHeader extends StatelessWidget {
  const _BrandHeader();

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    return Column(
      children: [
        Container(
          height: 68,
          width: 68,
          decoration: BoxDecoration(
            color: theme.colorScheme.primary,
            borderRadius: BorderRadius.circular(22),
          ),
          child: Icon(
            Icons.alt_route_rounded,
            color: colors.primaryIcon,
            size: 38,
          ),
        ),
        const SizedBox(height: 12),
        Text(l10n.brandName, style: theme.textTheme.headlineMedium),
        Text(l10n.brandTagline),
      ],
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
    return TextFormField(
      controller: controller,
      obscureText: passwordObscured,
      onFieldSubmitted: onSubmitted,
      decoration: InputDecoration(
        labelText: l10n.password,
        prefixIcon: const Icon(Icons.lock_outline),
        suffixIcon: IconButton(
          tooltip: passwordObscured ? l10n.showPassword : l10n.hidePassword,
          onPressed: onTogglePasswordVisibility,
          icon: Icon(
            passwordObscured
                ? Icons.visibility_outlined
                : Icons.visibility_off_outlined,
          ),
        ),
      ),
      validator: (value) =>
          value == null || value.length < 6 ? l10n.passwordTooShort : null,
    );
  }
}

class _StatusMessage extends StatelessWidget {
  const _StatusMessage({required this.error});

  final AuthError? error;

  @override
  Widget build(BuildContext context) {
    if (error == null) return const SizedBox.shrink();
    final l10n = AppLocalizations.of(context)!;
    final message = switch (error!) {
      AuthError.invalidUsername => l10n.enterUsername,
      AuthError.invalidEmail => l10n.enterEmail,
      AuthError.passwordTooShort => l10n.passwordTooShort,
      AuthError.requestFailed => l10n.authRequestFailed,
    };
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Text(
        message,
        textAlign: TextAlign.center,
        style: Theme.of(context).textTheme.labelLarge,
      ),
    );
  }
}

class _LoadingIndicator extends StatelessWidget {
  const _LoadingIndicator();

  @override
  Widget build(BuildContext context) {
    return const SizedBox(
      height: 22,
      width: 22,
      child: CircularProgressIndicator(strokeWidth: 2),
    );
  }
}

class _DividerLabel extends StatelessWidget {
  const _DividerLabel();

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        const Expanded(child: Divider()),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12),
          child: Text(
            AppLocalizations.of(context)!.or,
            style: Theme.of(context).textTheme.bodySmall,
          ),
        ),
        const Expanded(child: Divider()),
      ],
    );
  }
}
