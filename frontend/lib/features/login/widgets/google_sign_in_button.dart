import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';

/// Builds the application-controlled Google button for native platforms.
///
/// Android supports starting authentication directly from the button callback.
/// This file is the default implementation selected by the conditional import
/// when the application is not compiled for Web.
Widget buildGoogleSignInButton({
  required BuildContext context,
  required VoidCallback onPressed,
  required String label,
  bool isLoading = false,
}) {
  final theme = Theme.of(context);
  final colors = theme.extension<AppThemeColors>()!;
  final isDark = theme.brightness == Brightness.dark;
  final foreground = colors.primaryText;
  final border = colors.inputBorder;
  final fill = colors.surface;

  return DecoratedBox(
    decoration: BoxDecoration(
      borderRadius: BorderRadius.circular(14),
      boxShadow: isDark
          ? null
          : const [
              BoxShadow(
                color: Color(0x0A000000),
                blurRadius: 10,
                offset: Offset(0, 2),
              ),
            ],
    ),
    child: SizedBox(
      width: double.infinity,
      height: 54,
      child: OutlinedButton(
        onPressed: isLoading ? null : onPressed,
        style: OutlinedButton.styleFrom(
          foregroundColor: foreground,
          backgroundColor: fill,
          disabledForegroundColor: foreground.withValues(alpha: 0.55),
          side: BorderSide(color: border),
          padding: const EdgeInsets.symmetric(horizontal: 18),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(14),
          ),
          textStyle: theme.textTheme.labelLarge?.copyWith(
            color: foreground,
            fontWeight: FontWeight.w600,
            fontSize: 15,
          ),
        ),
        child: AnimatedSwitcher(
          duration: const Duration(milliseconds: 180),
          child: isLoading
              ? SizedBox(
                  key: const ValueKey('google-loading'),
                  width: 22,
                  height: 22,
                  child: CircularProgressIndicator(
                    strokeWidth: 2.2,
                    color: theme.colorScheme.primary,
                  ),
                )
              : Row(
                  key: const ValueKey('google-label'),
                  mainAxisSize: MainAxisSize.min,
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Image.asset(
                      'assets/images/google_g_logo.png',
                      width: 22,
                      height: 22,
                      filterQuality: FilterQuality.high,
                      excludeFromSemantics: true,
                    ),
                    const SizedBox(width: 12),
                    Flexible(
                      child: Text(
                        label,
                        overflow: TextOverflow.ellipsis,
                        style: TextStyle(
                          color: foreground,
                          fontWeight: FontWeight.w600,
                          fontSize: 15,
                        ),
                      ),
                    ),
                  ],
                ),
        ),
      ),
    ),
  );
}
