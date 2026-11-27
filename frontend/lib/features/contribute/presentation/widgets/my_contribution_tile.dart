import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/contribute/data/models/contribution_item.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

/// Row card displaying a single user contribution and its review status.
class MyContributionTile extends StatelessWidget {
  const MyContributionTile({super.key, required this.item});

  final ContributionItem item;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;

    final (icon, iconColor, iconBg) = switch (item.type) {
      ContributionType.route => (
        Icons.alt_route_rounded,
        colors.success,
        colors.successContainer,
      ),
      ContributionType.fareChange => (
        Icons.payments_outlined,
        colors.warning,
        colors.warningContainer,
      ),
      ContributionType.terminal => (
        Icons.location_on_outlined,
        colors.info,
        colors.infoContainer,
      ),
      ContributionType.handGesture => (
        Icons.camera_alt_outlined,
        colors.info,
        colors.infoContainer,
      ),
      ContributionType.problemReport => (
        Icons.outlined_flag_rounded,
        theme.colorScheme.error,
        colors.errorContainer,
      ),
    };

    final (statusText, statusColor, statusBg) = switch (item.status) {
      ContributionStatus.pending => (
        l10n.statusUnderReview,
        colors.warning,
        colors.warningContainer,
      ),
      ContributionStatus.approved => (
        l10n.statusApproved,
        colors.success,
        colors.successContainer,
      ),
      ContributionStatus.rejected => (
        l10n.statusRejected,
        theme.colorScheme.error,
        colors.errorContainer,
      ),
    };

    final days = DateTime.now().difference(item.createdAt).inDays;
    final relativeTime = days <= 0 ? l10n.justNow : l10n.daysAgo(days);

    return Container(
      margin: const EdgeInsets.only(bottom: 12),
      padding: const EdgeInsets.all(14),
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
      child: Row(
        children: [
          Container(
            width: 44,
            height: 44,
            decoration: BoxDecoration(
              color: iconBg,
              borderRadius: BorderRadius.circular(12),
            ),
            child: Icon(icon, color: iconColor, size: 22),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  item.title,
                  textAlign: TextAlign.start,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: theme.textTheme.titleSmall?.copyWith(
                    fontSize: 15,
                    fontWeight: FontWeight.w700,
                    color: colors.primaryText,
                  ),
                ),
                const SizedBox(height: 3),
                Text(
                  relativeTime,
                  textAlign: TextAlign.start,
                  style: theme.textTheme.bodySmall?.copyWith(
                    fontSize: 12,
                    color: colors.secondaryText,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(width: 8),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
            decoration: BoxDecoration(
              color: statusBg,
              borderRadius: BorderRadius.circular(999),
            ),
            child: Text(
              statusText,
              style: TextStyle(
                fontSize: 12,
                fontWeight: FontWeight.w600,
                color: statusColor,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
