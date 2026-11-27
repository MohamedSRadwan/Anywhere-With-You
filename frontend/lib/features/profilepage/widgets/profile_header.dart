import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';

class ProfileHeader extends StatelessWidget {
  const ProfileHeader({
    super.key,
    required this.title,
    required this.onSettingsTap,
  });

  final String title;
  final VoidCallback onSettingsTap;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;

    return Row(
      children: [
        Text(
          title,
          style: Theme.of(context).textTheme.headlineSmall?.copyWith(
            fontSize: 26,
            color: colors.primaryText,
          ),
        ),
        const Spacer(),
        Material(
          color: colors.inputFill,
          shape: CircleBorder(side: BorderSide(color: colors.inputBorder)),
          child: InkWell(
            customBorder: const CircleBorder(),
            onTap: onSettingsTap,
            child: Padding(
              padding: const EdgeInsets.all(10),
              child: Icon(
                Icons.settings_outlined,
                size: 22,
                color: colors.primaryText,
              ),
            ),
          ),
        ),
      ],
    );
  }
}
