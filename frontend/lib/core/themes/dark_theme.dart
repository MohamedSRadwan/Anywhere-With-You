import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';

abstract final class DarkTheme {
  static const primary = Color(0xFF5B9BFF);
  static const onPrimary = Color(0xFF081322);
  static const accent = Color(0xFFFF8547);
  static const onAccent = Color(0xFF1A0C04);
  static const secondary = Color(0xFF2DD4BF);

  static const error = Color(0xFFF87171);
  static const errorContainer = Color(0xFF33171B);
  static const success = Color(0xFF34D399);
  static const successContainer = Color(0xFF102B22);
  static const warning = Color(0xFFFBBF24);
  static const warningContainer = Color(0xFF2E230F);
  static const info = Color(0xFF60A5FA);
  static const infoContainer = Color(0xFF14263E);
  static const tuktuk = Color(0xFFC084FC);
  static const tuktukContainer = Color(0xFF271A38);

  static const background = Color(0xFF0B0F14);
  static const surface = Color(0xFF141B23);
  static const surfaceVariant = Color(0xFF1C2530);
  static const inputBorder = Color(0xFF283444);
  static const primaryText = Color(0xFFF1F5F9);
  static const secondaryText = Color(0xFF9AA7B8);
  static const textHint = Color(0xFF64748B);

  static const outlinedButtonForeground = primaryText;
  static const outlinedButtonBorder = inputBorder;

  static ThemeData get theme {
    const colorScheme = ColorScheme.dark(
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
        titleMedium: TextStyle(color: primaryText, fontWeight: FontWeight.w600),
        bodyLarge: TextStyle(color: primaryText, fontWeight: FontWeight.w400),
        bodyMedium: TextStyle(
          color: secondaryText,
          fontWeight: FontWeight.w400,
        ),
        bodySmall: TextStyle(color: secondaryText, fontWeight: FontWeight.w400),
        labelLarge: TextStyle(color: primary, fontWeight: FontWeight.w600),
      ),
      cardTheme: CardThemeData(
        color: surface,
        elevation: 0,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(16),
          side: BorderSide(color: inputBorder.withValues(alpha: 0.6)),
        ),
      ),
      dividerTheme: const DividerThemeData(color: inputBorder, thickness: 1),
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
          textStyle: const TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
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
          textStyle: const TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
        ),
      ),
      segmentedButtonTheme: const SegmentedButtonThemeData(
        style: ButtonStyle(
          visualDensity: VisualDensity.compact,
          padding: WidgetStatePropertyAll(EdgeInsets.symmetric(vertical: 13)),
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
