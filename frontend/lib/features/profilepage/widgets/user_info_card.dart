import 'package:material_ui/material_ui.dart';
import 'package:frontend/core/themes/app_theme_colors.dart';
import 'profile_card.dart';

class UserInfoCard extends StatelessWidget {
  const UserInfoCard({super.key, required this.name, required this.email});

  final String name;
  final String email;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final initial = name.isNotEmpty ? name.substring(0, 1) : '?';

    return ProfileCard(
      padding: const EdgeInsets.all(20),
      child: Row(
        children: [
          CircleAvatar(
            radius: 30,
            backgroundColor: theme.colorScheme.primary,
            child: Text(
              initial,
              style: theme.textTheme.titleLarge?.copyWith(
                color: colors.primaryIcon,
                fontWeight: FontWeight.w700,
              ),
            ),
          ),
          const SizedBox(width: 16),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  name,
                  textAlign: TextAlign.right,
                  style: theme.textTheme.titleMedium?.copyWith(
                    color: colors.primaryText,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 4),
                // Emails are LTR even inside an RTL page.
                Directionality(
                  textDirection: TextDirection.ltr,
                  child: Text(
                    email,
                    textAlign: TextAlign.right,
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: colors.secondaryText,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
