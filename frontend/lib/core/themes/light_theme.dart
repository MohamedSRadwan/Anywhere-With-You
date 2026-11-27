import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';

abstract final class LightTheme {
  static const primary = Color(0xFF1B3664);
  static const onPrimary = Color(0xFFFFFFFF);
  static const accent = Color(0xFFE86A24);
  static const onAccent = Color(0xFFFFFFFF);
  static const secondary = Color(0xFF1E9BA8);

  static const error = Color(0xFFD94343);
  static const errorContainer = Color(0xFFFDECEC);
  static const success = Color(0xFF1D9A57);
  static const successContainer = Color(0xFFE6F6ED);
  static const warning = Color(0xFFE86A24);
  static const warningContainer = Color(0xFFFDF0E7);
  static const info = Color(0xFF2B72D6);
  static const infoContainer = Color(0xFFEAF2FD);
  static const tuktuk = Color(0xFF7C3AED);
  static const tuktukContainer = Color(0xFFF3E8FF);

  static const background = Color(0xFFF8F9FB);
  static const surface = Color(0xFFFFFFFF);
  static const surfaceVariant = Color(0xFFF2F4F7);
  static const inputBorder = Color(0xFFE5E7EB);
  static const primaryText = Color(0xFF0F1E36);
  static const secondaryText = Color(0xFF6B7280);
  static const textHint = Color(0xFF9CA3AF);

  static const outlinedButtonForeground = primaryText;
  static const outlinedButtonBorder = inputBorder;

  static ThemeData get theme {
    const colorScheme = ColorScheme.light(
      primary: primary,
      onPrimary: onPrimary,
      secondary: secondary,
      onSecondary: Colors.white,
      surface: surface,
      onSurface: primaryText,
      surfaceContainerHighest: surfaceVariant,
      outline: inputBorder,
      error: error,
      onError: Colors.white,
      errorContainer: errorContainer,
      onErrorContainer: error,
    );

    return ThemeData(
      useMaterial3: true,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: background,
      extensions: const [
        AppThemeColors(
          primaryIcon: onPrimary,
          primaryText: primaryText,
          secondaryText: secondaryText,
          inputFill: surface,
          inputBorder: inputBorder,
          outlinedButtonForeground: outlinedButtonForeground,
          outlinedButtonBorder: outlinedButtonBorder,
          statusText: primary,
          accent: accent,
          onAccent: onAccent,
          secondary: secondary,
          surface: surface,
          surfaceVariant: surfaceVariant,
          textHint: textHint,
          success: success,
          successContainer: successContainer,
          warning: warning,
          warningContainer: warningContainer,
          info: info,
          infoContainer: infoContainer,
          errorContainer: errorContainer,
          tuktuk: tuktuk,
          tuktukContainer: tuktukContainer,
        ),
      ],
      textTheme: const TextTheme(
        headlineSmall: TextStyle(
          color: primaryText,
          fontWeight: FontWeight.w700,
        ),
        headlineMedium: TextStyle(
          color: primaryText,
          fontWeight: FontWeight.w700,
          letterSpacing: -0.5,
        ),
        titleMedium: TextStyle(
          color: primaryText,
          fontWeight: FontWeight.w600,
        ),
        bodyLarge: TextStyle(
          color: primaryText,
          fontWeight: FontWeight.w400,
        ),
        bodyMedium: TextStyle(
          color: secondaryText,
          fontWeight: FontWeight.w400,
        ),
        bodySmall: TextStyle(
          color: secondaryText,
          fontWeight: FontWeight.w400,
        ),
        labelLarge: TextStyle(
          color: primary,
          fontWeight: FontWeight.w600,
        ),
      ),
      cardTheme: CardThemeData(
        color: surface,
        elevation: 0,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(16),
          side: BorderSide(color: inputBorder.withValues(alpha: 0.6)),
        ),
      ),
      dividerTheme: const DividerThemeData(
        color: inputBorder,
        thickness: 1,
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: surface,
        hintStyle: const TextStyle(color: textHint, fontSize: 14),
        border: _inputBorder(color: inputBorder),
        enabledBorder: _inputBorder(color: inputBorder),
        focusedBorder: _inputBorder(color: primary, width: 1.5),
        errorBorder: _inputBorder(color: error, width: 1.5),
        focusedErrorBorder: _inputBorder(color: error, width: 1.5),
        contentPadding: const EdgeInsets.symmetric(
          horizontal: 16,
          vertical: 16,
        ),
      ),
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          elevation: 0,
          backgroundColor: primary,
          foregroundColor: onPrimary,
          minimumSize: const Size.fromHeight(54),
          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 15),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(14),
          ),
          textStyle: const TextStyle(
            fontSize: 16,
            fontWeight: FontWeight.w600,
          ),
        ),
      ),
      outlinedButtonTheme: OutlinedButtonThemeData(
        style: OutlinedButton.styleFrom(
          minimumSize: const Size.fromHeight(54),
          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 14),
          foregroundColor: outlinedButtonForeground,
          backgroundColor: surface,
          side: const BorderSide(color: outlinedButtonBorder),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(14),
          ),
          textStyle: const TextStyle(
            fontSize: 16,
            fontWeight: FontWeight.w600,
          ),
        ),
      ),
      segmentedButtonTheme: const SegmentedButtonThemeData(
        style: ButtonStyle(
          visualDensity: VisualDensity.compact,
          padding: WidgetStatePropertyAll(
            EdgeInsets.symmetric(vertical: 13),
          ),
        ),
      ),
    );
  }

  static OutlineInputBorder _inputBorder({Color? color, double width = 1}) {
    return OutlineInputBorder(
      borderRadius: BorderRadius.circular(14),
      borderSide: color == null
          ? BorderSide.none
          : BorderSide(color: color, width: width),
    );
  }
}
