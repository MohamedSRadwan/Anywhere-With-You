import 'package:material_ui/material_ui.dart';
import 'package:google_sign_in_web/web_only.dart' as google_web;

/// Builds Google's official Web Sign-In button.
///
/// The Web implementation does not support calling `authenticate()` from a
/// custom Flutter button. Google Identity Services owns the button interaction
/// and publishes the result through `GoogleSignIn.authenticationEvents`.
///
/// The button theme and width are derived from the application theme so it
/// matches the rest of the form on both light and dark mode.
Widget buildGoogleSignInButton({
  required BuildContext context,
  required VoidCallback onPressed,
  required String label,
  bool isLoading = false,
}) {
  final theme = Theme.of(context);
  final width = (MediaQuery.sizeOf(context).width - 48).clamp(240.0, 400.0);

  return Align(
    alignment: Alignment.center,
    child: SizedBox(
      width: width,
      child: google_web.renderButton(
        configuration: google_web.GSIButtonConfiguration(
          type: google_web.GSIButtonType.standard,
          theme: theme.brightness == Brightness.dark
              ? google_web.GSIButtonTheme.filledBlack
              : google_web.GSIButtonTheme.outline,
          size: google_web.GSIButtonSize.large,
          text: google_web.GSIButtonText.continueWith,
          shape: google_web.GSIButtonShape.rectangular,
          logoAlignment: google_web.GSIButtonLogoAlignment.center,
          minimumWidth: width,
          locale: Localizations.localeOf(context).toLanguageTag(),
        ),
      ),
    ),
  );
}
