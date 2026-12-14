import 'package:material_ui/material_ui.dart';

@immutable
class AppThemeColors extends ThemeExtension<AppThemeColors> {
  const AppThemeColors({
    required this.primaryIcon,
    required this.primaryText,
    required this.secondaryText,
    required this.inputFill,
    required this.inputBorder,
    required this.outlinedButtonForeground,
    required this.outlinedButtonBorder,
    required this.statusText,
    required this.accent,
    required this.onAccent,
    required this.secondary,
    required this.surface,
    required this.surfaceVariant,
    required this.textHint,
    required this.success,
    required this.successContainer,
    required this.warning,
    required this.warningContainer,
    required this.info,
    required this.infoContainer,
    required this.errorContainer,
    required this.tuktuk,
    required this.tuktukContainer,
  });

  final Color primaryIcon;
  final Color primaryText;
  final Color secondaryText;
  final Color inputFill;
  final Color inputBorder;
  final Color outlinedButtonForeground;
  final Color outlinedButtonBorder;
  final Color statusText;
  final Color accent;
  final Color onAccent;
  final Color secondary;
  final Color surface;
  final Color surfaceVariant;
  final Color textHint;
  final Color success;
  final Color successContainer;
  final Color warning;
  final Color warningContainer;
  final Color info;
  final Color infoContainer;
  final Color errorContainer;
  final Color tuktuk;
  final Color tuktukContainer;

  @override
  AppThemeColors copyWith({
    Color? primaryIcon,
    Color? primaryText,
    Color? secondaryText,
    Color? inputFill,
    Color? inputBorder,
    Color? outlinedButtonForeground,
    Color? outlinedButtonBorder,
    Color? statusText,
    Color? accent,
    Color? onAccent,
    Color? secondary,
    Color? surface,
    Color? surfaceVariant,
    Color? textHint,
    Color? success,
    Color? successContainer,
    Color? warning,
    Color? warningContainer,
    Color? info,
    Color? infoContainer,
    Color? errorContainer,
    Color? tuktuk,
    Color? tuktukContainer,
  }) {
    return AppThemeColors(
      primaryIcon: primaryIcon ?? this.primaryIcon,
      primaryText: primaryText ?? this.primaryText,
      secondaryText: secondaryText ?? this.secondaryText,
      inputFill: inputFill ?? this.inputFill,
      inputBorder: inputBorder ?? this.inputBorder,
      outlinedButtonForeground:
          outlinedButtonForeground ?? this.outlinedButtonForeground,
      outlinedButtonBorder: outlinedButtonBorder ?? this.outlinedButtonBorder,
      statusText: statusText ?? this.statusText,
      accent: accent ?? this.accent,
      onAccent: onAccent ?? this.onAccent,
      secondary: secondary ?? this.secondary,
      surface: surface ?? this.surface,
      surfaceVariant: surfaceVariant ?? this.surfaceVariant,
      textHint: textHint ?? this.textHint,
      success: success ?? this.success,
      successContainer: successContainer ?? this.successContainer,
      warning: warning ?? this.warning,
      warningContainer: warningContainer ?? this.warningContainer,
      info: info ?? this.info,
      infoContainer: infoContainer ?? this.infoContainer,
      errorContainer: errorContainer ?? this.errorContainer,
      tuktuk: tuktuk ?? this.tuktuk,
      tuktukContainer: tuktukContainer ?? this.tuktukContainer,
    );
  }

  @override
  AppThemeColors lerp(
    covariant ThemeExtension<AppThemeColors>? other,
    double t,
  ) {
    if (other is! AppThemeColors) return this;
    return AppThemeColors(
      primaryIcon: Color.lerp(primaryIcon, other.primaryIcon, t)!,
      primaryText: Color.lerp(primaryText, other.primaryText, t)!,
      secondaryText: Color.lerp(secondaryText, other.secondaryText, t)!,
      inputFill: Color.lerp(inputFill, other.inputFill, t)!,
      inputBorder: Color.lerp(inputBorder, other.inputBorder, t)!,
      outlinedButtonForeground: Color.lerp(
        outlinedButtonForeground,
        other.outlinedButtonForeground,
        t,
      )!,
      outlinedButtonBorder: Color.lerp(
        outlinedButtonBorder,
        other.outlinedButtonBorder,
        t,
      )!,
      statusText: Color.lerp(statusText, other.statusText, t)!,
      accent: Color.lerp(accent, other.accent, t)!,
      onAccent: Color.lerp(onAccent, other.onAccent, t)!,
      secondary: Color.lerp(secondary, other.secondary, t)!,
      surface: Color.lerp(surface, other.surface, t)!,
      surfaceVariant: Color.lerp(surfaceVariant, other.surfaceVariant, t)!,
      textHint: Color.lerp(textHint, other.textHint, t)!,
      success: Color.lerp(success, other.success, t)!,
      successContainer: Color.lerp(
        successContainer,
        other.successContainer,
        t,
      )!,
      warning: Color.lerp(warning, other.warning, t)!,
      warningContainer: Color.lerp(
        warningContainer,
        other.warningContainer,
        t,
      )!,
      info: Color.lerp(info, other.info, t)!,
      infoContainer: Color.lerp(infoContainer, other.infoContainer, t)!,
      errorContainer: Color.lerp(errorContainer, other.errorContainer, t)!,
      tuktuk: Color.lerp(tuktuk, other.tuktuk, t)!,
      tuktukContainer: Color.lerp(tuktukContainer, other.tuktukContainer, t)!,
    );
  }
}
