import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/widgets/app_logo.dart';
import 'package:anywhere_with_you/features/login/model/auth_state.dart';
import 'package:anywhere_with_you/features/login/presentation/signup_view_model.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';

class SignupPage extends ConsumerStatefulWidget {
  const SignupPage({super.key});

  @override
  ConsumerState<SignupPage> createState() => _SignupPageState();
}

class _SignupPageState extends ConsumerState<SignupPage> {
  final _formKey = GlobalKey<FormState>();
  final _usernameController = TextEditingController();
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();

  @override
  void dispose() {
    _usernameController.dispose();
    _emailController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (!(_formKey.currentState?.validate() ?? false)) return;
    final success = await ref
        .read(signupViewModelProvider.notifier)
        .signUp(
          username: _usernameController.text,
          email: _emailController.text,
          password: _passwordController.text,
        );
    if (success && mounted) {
      ref.invalidate(startupDestinationProvider);
      context.go('/home');
    }
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(signupViewModelProvider);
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
                        height: 64,
                      ),
                    ),
                    const SizedBox(height: 24),
                    Text(
                      l10n.createYourAccount,
                      textAlign: TextAlign.start,
                      style: theme.textTheme.headlineSmall?.copyWith(
                        fontSize: 26,
                        fontWeight: FontWeight.w700,
                        color: colors.primaryText,
                      ),
                    ),
                    const SizedBox(height: 6),
                    Text(
                      l10n.signUpSubtitle,
                      textAlign: TextAlign.start,
                      style: theme.textTheme.bodyMedium?.copyWith(
                        fontSize: 14,
                        color: colors.secondaryText,
                      ),
                    ),
                    const SizedBox(height: 24),
                    _FieldLabel(label: l10n.username),
                    const SizedBox(height: 8),
                    TextFormField(
                      controller: _usernameController,
                      textInputAction: TextInputAction.next,
                      decoration: InputDecoration(
                        hintText: l10n.usernameHint,
                        prefixIcon: Icon(
                          Icons.person_outline,
                          color: colors.secondaryText,
                        ),
                      ),
                      validator: (value) =>
                          value == null || value.trim().isEmpty
                          ? l10n.enterUsername
                          : null,
                    ),
                    const SizedBox(height: 16),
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
                          .read(signupViewModelProvider.notifier)
                          .togglePasswordVisibility(),
                      onSubmitted: (_) => _submit(),
                    ),
                    const SizedBox(height: 20),
                    _StatusMessage(error: state.error),
                    FilledButton(
                      onPressed: state.isLoading ? null : _submit,
                      child: state.isLoading
                          ? const _LoadingIndicator()
                          : Text(l10n.signUp),
                    ),
                    const SizedBox(height: 24),
                    Wrap(
                      alignment: WrapAlignment.center,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      children: [
                        Text(
                          '${l10n.alreadyHaveAccount} ',
                          style: theme.textTheme.bodyMedium?.copyWith(
                            fontSize: 14,
                            color: colors.secondaryText,
                          ),
                        ),
                        GestureDetector(
                          onTap: () => context.go('/login'),
                          child: Text(
                            l10n.signIn,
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
          value == null || value.length < 8 ? l10n.passwordTooShort : null,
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
