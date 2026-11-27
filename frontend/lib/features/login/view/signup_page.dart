import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/features/login/model/auth_state.dart';
import 'package:anywhere_with_you/features/login/presentation/signup_view_model.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';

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
    final state = ref.watch(signupViewModelProvider);
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;

    return Scaffold(
      appBar: AppBar(
        leading: IconButton(
          tooltip: MaterialLocalizations.of(context).backButtonTooltip,
          onPressed: () => context.go('/login'),
          icon: const Icon(Icons.arrow_back),
        ),
      ),
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(24, 8, 24, 32),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 430),
              child: Form(
                key: _formKey,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Text(
                      l10n.createYourAccount,
                      style: theme.textTheme.headlineSmall,
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 8),
                    Text(
                      l10n.signUpSubtitle,
                      style: theme.textTheme.bodyMedium,
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 28),
                    TextFormField(
                      controller: _usernameController,
                      textInputAction: TextInputAction.next,
                      decoration: InputDecoration(
                        labelText: l10n.username,
                        prefixIcon: const Icon(Icons.person_outline),
                      ),
                      validator: (value) =>
                          value == null || value.trim().isEmpty
                          ? l10n.enterUsername
                          : null,
                    ),
                    const SizedBox(height: 14),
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
                          .read(signupViewModelProvider.notifier)
                          .togglePasswordVisibility(),
                      onSubmitted: (_) => _submit(),
                    ),
                    const SizedBox(height: 8),
                    _StatusMessage(error: state.error),
                    FilledButton(
                      onPressed: state.isLoading ? null : _submit,
                      child: state.isLoading
                          ? const _LoadingIndicator()
                          : Text(l10n.createAccount),
                    ),
                    const SizedBox(height: 16),
                    TextButton(
                      onPressed: () => context.go('/login'),
                      child: Text(l10n.alreadyHaveAccount),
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
