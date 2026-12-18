import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';

/// User row card for the Manage Users paginated list.
class ManagedUserTile extends StatelessWidget {
  const ManagedUserTile({super.key, required this.user, required this.onTap});

  final ManagedUser user;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final isDark = theme.brightness == Brightness.dark;

    final avatarBg = user.isAdmin
        ? theme.colorScheme.primary
        : user.isModerator
        ? colors.secondary
        : (isDark ? colors.surfaceVariant : const Color(0xFFE8EDF5));
    final avatarFg = user.isAdmin
        ? theme.colorScheme.onPrimary
        : user.isModerator
        ? Colors.white
        : theme.colorScheme.primary;
    final statusDotColor = user.isActive
        ? colors.success
        : theme.colorScheme.error;
    final highReports = user.reports >= 5;

    return Container(
      margin: const EdgeInsets.only(bottom: 12),
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(
          color: colors.inputBorder.withValues(alpha: isDark ? 0.8 : 0.6),
        ),
        boxShadow: isDark
            ? null
            : const [
                BoxShadow(
                  color: Color(0x0A000000),
                  blurRadius: 12,
                  offset: Offset(0, 3),
                ),
              ],
      ),
      child: Material(
        color: Colors.transparent,
        borderRadius: BorderRadius.circular(18),
        child: InkWell(
          borderRadius: BorderRadius.circular(18),
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.all(14),
            child: Row(
              children: [
                Stack(
                  clipBehavior: Clip.none,
                  children: [
                    Container(
                      width: 46,
                      height: 46,
                      decoration: BoxDecoration(
                        color: avatarBg,
                        shape: BoxShape.circle,
                      ),
                      child: Center(
                        child: Text(
                          user.initial,
                          style: TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.w700,
                            color: avatarFg,
                          ),
                        ),
                      ),
                    ),
                    PositionedDirectional(
                      bottom: -1,
                      end: -1,
                      child: Container(
                        width: 12,
                        height: 12,
                        decoration: BoxDecoration(
                          color: statusDotColor,
                          shape: BoxShape.circle,
                          border: Border.all(color: colors.surface, width: 2),
                        ),
                      ),
                    ),
                  ],
                ),
                const SizedBox(width: 14),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Row(
                        children: [
                          Flexible(
                            child: Text(
                              user.name,
                              textAlign: TextAlign.start,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: theme.textTheme.titleSmall?.copyWith(
                                fontSize: 15,
                                fontWeight: FontWeight.w700,
                                color: user.isActive
                                    ? colors.primaryText
                                    : colors.secondaryText,
                              ),
                            ),
                          ),
                          if (user.isAdmin || user.isModerator) ...[
                            const SizedBox(width: 6),
                            Icon(
                              Icons.verified_user_outlined,
                              size: 16,
                              color: user.isAdmin
                                  ? theme.colorScheme.primary
                                  : colors.secondary,
                            ),
                          ],
                        ],
                      ),
                      const SizedBox(height: 2),
                      Directionality(
                        textDirection: TextDirection.ltr,
                        child: Text(
                          user.email,
                          textAlign: TextAlign.start,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            fontSize: 12,
                            color: colors.secondaryText,
                          ),
                        ),
                      ),
                      const SizedBox(height: 4),
                      Row(
                        children: [
                          Icon(
                            Icons.description_outlined,
                            size: 14,
                            color: colors.secondaryText,
                          ),
                          const SizedBox(width: 4),
                          Text(
                            '${user.contributions}',
                            style: TextStyle(
                              fontSize: 12,
                              color: colors.secondaryText,
                            ),
                          ),
                          const SizedBox(width: 14),
                          Icon(
                            Icons.outlined_flag_rounded,
                            size: 14,
                            color: highReports
                                ? theme.colorScheme.error
                                : colors.secondaryText,
                          ),
                          const SizedBox(width: 4),
                          Text(
                            '${user.reports}',
                            style: TextStyle(
                              fontSize: 12,
                              fontWeight: highReports
                                  ? FontWeight.w700
                                  : FontWeight.w400,
                              color: highReports
                                  ? theme.colorScheme.error
                                  : colors.secondaryText,
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
                const SizedBox(width: 8),
                Icon(Icons.chevron_right, color: colors.secondaryText),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
