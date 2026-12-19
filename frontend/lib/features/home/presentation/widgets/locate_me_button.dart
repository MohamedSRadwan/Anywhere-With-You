import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/widgets/app_svg_icon.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/location_providers.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

class LocateMeButton extends ConsumerWidget {
  const LocateMeButton({super.key, required this.onPressed});

  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final isLocating = ref.watch(
      currentLocationProvider.select((state) => state.isLoading),
    );
    final theme = Theme.of(context);
    final appColors = theme.extension<AppThemeColors>()!;
    final isDark = theme.brightness == Brightness.dark;

    return Tooltip(
      message: AppLocalizations.of(context)!.locateMe,
      child: Material(
        color: theme.colorScheme.surface,
        shape: CircleBorder(
          side: BorderSide(color: appColors.inputBorder, width: 1),
        ),
        elevation: isDark ? 0 : 4,
        shadowColor: Colors.black.withValues(alpha: 0.16),
        child: InkWell(
          customBorder: const CircleBorder(),
          onTap: isLocating ? null : onPressed,
          child: SizedBox(
            width: 48,
            height: 48,
            child: Center(
              child: isLocating
                  ? SizedBox(
                      width: 20,
                      height: 20,
                      child: CircularProgressIndicator(
                        strokeWidth: 2.2,
                        color: theme.colorScheme.primary,
                      ),
                    )
                  : AppSvgIcon(
                      'assets/icons/gps_crosshair.svg',
                      size: 22,
                      color: theme.colorScheme.primary,
                    ),
            ),
          ),
        ),
      ),
    );
  }
}
