import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';

class SettingsHeader extends StatelessWidget {
  const SettingsHeader({super.key, required this.title, required this.onBack});

  final String title;
  final VoidCallback onBack;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;

    return Row(
      children: [
        Material(
          color: colors.inputFill,
          shape: CircleBorder(side: BorderSide(color: colors.inputBorder)),
          child: InkWell(
            customBorder: const CircleBorder(),
            onTap: onBack,
            child: Padding(
              padding: const EdgeInsets.all(10),
              // arrow_back_ios_new auto-mirrors in RTL.
              child: Icon(
                Icons.arrow_back_ios_new,
                size: 20,
                color: colors.primaryText,
              ),
            ),
          ),
        ),
        const SizedBox(width: 12),
        Text(
          title,
          style: theme.textTheme.headlineSmall?.copyWith(
            fontSize: 22,
            color: colors.primaryText,
          ),
        ),
      ],
    );
  }
}
