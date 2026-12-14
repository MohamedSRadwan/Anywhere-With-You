import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';

import 'profile_card.dart';

class UserInfoCard extends StatelessWidget {
  const UserInfoCard({
    super.key,
    required this.name,
    required this.email,
    this.onEdit,
    this.editTooltip,
  });

  final String name;
  final String email;

  /// When null, no edit button is shown (e.g. while loading or on error).
  final VoidCallback? onEdit;
  final String? editTooltip;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    // Use the first code point, not substring(0, 1): usernames are editable
    // now and substring would split an emoji's surrogate pair.
    final initial = name.isNotEmpty
        ? String.fromCharCode(name.runes.first)
        : '?';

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
                  textAlign: TextAlign.start,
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
                    textAlign: TextAlign.start,
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: colors.secondaryText,
                    ),
                  ),
                ),
              ],
            ),
          ),
          if (onEdit != null)
            IconButton(
              onPressed: onEdit,
              tooltip: editTooltip,
              icon: Icon(Icons.edit_outlined, color: colors.secondaryText),
            ),
        ],
      ),
    );
  }
}
