import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';

abstract final class DarkTheme {
  static const primary = Color(0xFF63C4E0);
  static const background = Color(0xFF101A1E);
  static const surface = Color(0xFF18252A);
  static const primaryText = Color(0xFFEAF5F7);
  static const secondaryText = Color(0xFFB4C7CC);
  static const inputBorder = Color(0xFF35484E);
  static const outlinedButtonForeground = Color(0xFFEAF5F7);
  static const outlinedButtonBorder = Color(0xFF4A626A);
  static const mutedText = Color(0xFF91A9B0);

  static ThemeData get theme {
    final colorScheme = ColorScheme.fromSeed(
      seedColor: primary,
      brightness: Brightness.dark,
      surface: background,
    );
    return ThemeData(
      useMaterial3: true,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: background,
      extensions: const [
        AppThemeColors(
          primaryIcon: background,
          primaryText: primaryText,
          secondaryText: secondaryText,
          inputFill: surface,
          inputBorder: inputBorder,
          outlinedButtonForeground: outlinedButtonForeground,
          outlinedButtonBorder: outlinedButtonBorder,
          statusText: primary,
        ),
      ],
      textTheme: const TextTheme(
        headlineSmall: TextStyle(
          color: primaryText,
          fontWeight: FontWeight.w700,
        ),
        headlineMedium: TextStyle(
          color: primaryText,
          fontWeight: FontWeight.w800,
          letterSpacing: -0.5,
        ),
        bodyMedium: TextStyle(color: secondaryText),
        bodySmall: TextStyle(color: mutedText),
        labelLarge: TextStyle(color: primary, fontWeight: FontWeight.w600),
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: surface,
        border: _inputBorder(),
        enabledBorder: _inputBorder(color: inputBorder),
        focusedBorder: _inputBorder(color: primary, width: 1.5),
        errorBorder: _inputBorder(color: Colors.redAccent),
        contentPadding: const EdgeInsets.symmetric(
          horizontal: 18,
          vertical: 17,
        ),
      ),
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          padding: const EdgeInsets.symmetric(vertical: 16),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(14),
          ),
        ),
      ),
      outlinedButtonTheme: OutlinedButtonThemeData(
        style: OutlinedButton.styleFrom(
          padding: const EdgeInsets.symmetric(vertical: 14),
          foregroundColor: outlinedButtonForeground,
          side: const BorderSide(color: outlinedButtonBorder),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(14),
          ),
        ),
      ),
      segmentedButtonTheme: SegmentedButtonThemeData(
        style: ButtonStyle(
          visualDensity: VisualDensity.compact,
          padding: const WidgetStatePropertyAll(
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
