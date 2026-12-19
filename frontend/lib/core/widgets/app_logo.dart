import 'package:flutter_svg/flutter_svg.dart';
import 'package:material_ui/material_ui.dart';

/// Layout variant for the theme-aware [AppLogo].
enum AppLogoVariant {
  circular,
  horizontal,
}

/// Renders the Anywhere With You brand SVG logo, automatically switching
/// between light and dark assets based on the active theme brightness.
class AppLogo extends StatelessWidget {
  const AppLogo({
    super.key,
    this.variant = AppLogoVariant.circular,
    this.width,
    this.height,
    this.fit = BoxFit.contain,
    this.semanticsLabel = 'Anywhere With You',
  });

  final AppLogoVariant variant;
  final double? width;
  final double? height;
  final BoxFit fit;
  final String? semanticsLabel;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final assetPath = switch ((variant, isDark)) {
      (AppLogoVariant.circular, false) =>
        'assets/icon/anywhere-with-you-circular-light.svg',
      (AppLogoVariant.circular, true) =>
        'assets/icon/anywhere-with-you-circular-dark.svg',
      (AppLogoVariant.horizontal, false) =>
        'assets/icon/anywhere-with-you-horizontal-light.svg',
      (AppLogoVariant.horizontal, true) =>
        'assets/icon/anywhere-with-you-horizontal-dark.svg',
    };

    return SvgPicture.asset(
      assetPath,
      width: width,
      height: height,
      fit: fit,
      semanticsLabel: semanticsLabel,
    );
  }
}
