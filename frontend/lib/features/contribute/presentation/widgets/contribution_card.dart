import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/contribute/models/contribution.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

class ContributionCard extends StatelessWidget {
  const ContributionCard({super.key, required this.contribution});

  final Contribution contribution;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final languageCode = Localizations.localeOf(context).languageCode;
    final title = contribution.localizedTitle(languageCode);
    final ageInDays = DateTime.now().difference(contribution.createdAt).inDays;
    final ageLabel = ageInDays < 1
        ? l10n.justNow
        : l10n.daysAgoShort(ageInDays);
    final visual = _visualFor(contribution.type, colors);
    // Only show the rejection banner when the item is rejected and actually has
    // a non-empty reason from the moderator.
    final showRejectionReason =
        contribution.status == ContributionStatus.rejected &&
        contribution.rejectionReason != null &&
        contribution.rejectionReason!.isNotEmpty;

    return Container(
      margin: const EdgeInsets.only(bottom: 8),
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: colors.inputBorder.withValues(alpha: 0.6)),
        boxShadow: theme.brightness == Brightness.dark
            ? null
            : [
                BoxShadow(
                  color: Colors.black.withValues(alpha: 0.035),
                  blurRadius: 8,
                  offset: const Offset(0, 2),
                ),
              ],
      ),
      child: Row(
        // Align to the top so the icon stays next to the title when a rejection
        // reason expands the card vertically.
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 42,
            height: 42,
            decoration: BoxDecoration(
              color: visual.background,
              borderRadius: BorderRadius.circular(12),
            ),
            child: Icon(visual.icon, size: 20, color: visual.foreground),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  style: theme.textTheme.titleSmall?.copyWith(
                    color: colors.primaryText,
                    fontSize: 14,
                    fontWeight: FontWeight.w600,
                  ),
                ),
                const SizedBox(height: 2),
                Text(
                  ageLabel,
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: colors.secondaryText,
                    fontSize: 12,
                  ),
                ),
                if (showRejectionReason) ...[
                  const SizedBox(height: 8),
                  Container(
                    width: double.infinity,
                    padding: const EdgeInsets.symmetric(
                      horizontal: 10,
                      vertical: 8,
                    ),
                    decoration: BoxDecoration(
                      color: colors.errorContainer,
                      borderRadius: BorderRadius.circular(10),
                    ),
                    child: Text(
                      l10n.rejectionReasonLabel(contribution.rejectionReason!),
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: theme.colorScheme.error,
                        fontSize: 12,
                        fontWeight: FontWeight.w500,
                      ),
                    ),
                  ),
                ],
              ],
            ),
          ),
        ],
      ),
    );
  }

  _ContributionVisual _visualFor(ContributionType type, AppThemeColors colors) {
    return switch (type) {
      ContributionType.photo => _ContributionVisual(
        icon: Icons.camera_alt_outlined,
        foreground: colors.info,
        background: colors.infoContainer,
      ),
      ContributionType.report => _ContributionVisual(
        icon: Icons.flag_outlined,
        foreground: Colors.red.shade600,
        background: colors.errorContainer,
      ),
      ContributionType.route => _ContributionVisual(
        icon: Icons.alt_route_rounded,
        foreground: colors.success,
        background: colors.successContainer,
      ),
      ContributionType.fare => _ContributionVisual(
        icon: Icons.payments_outlined,
        foreground: colors.warning,
        background: colors.warningContainer,
      ),
      ContributionType.terminal => _ContributionVisual(
        icon: Icons.location_on_outlined,
        foreground: colors.info,
        background: colors.infoContainer,
      ),
    };
  }
}

class _ContributionVisual {
  const _ContributionVisual({
    required this.icon,
    required this.foreground,
    required this.background,
  });

  final IconData icon;
  final Color foreground;
  final Color background;
}
