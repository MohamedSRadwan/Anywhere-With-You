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
  });

  final Color primaryIcon;
  final Color primaryText;
  final Color secondaryText;
  final Color inputFill;
  final Color inputBorder;
  final Color outlinedButtonForeground;
  final Color outlinedButtonBorder;
  final Color statusText;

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
    );
  }
}
