import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

class ContributionGuide extends StatelessWidget {
  const ContributionGuide({super.key});

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 2),
          child: Text(
            l10n.contributeSubtitle,
            style: Theme.of(context).textTheme.bodyMedium?.copyWith(
              color: colors.primaryText,
              fontSize: 14,
              height: 1.5,
            ),
          ),
        ),
        const SizedBox(height: 16),
        GridView.count(
          crossAxisCount: 2,
          crossAxisSpacing: 10,
          mainAxisSpacing: 10,
          childAspectRatio: 1.02,
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          children: [
            _GuideTile(
              icon: Icons.alt_route_rounded,
              iconColor: colors.success,
              iconBackground: colors.successContainer,
              title: l10n.suggestRouteTitle,
              description: l10n.suggestRouteDesc,
            ),
            _GuideTile(
              icon: Icons.flag_outlined,
              iconColor: Colors.red.shade600,
              iconBackground: colors.errorContainer,
              title: l10n.reportProblemTitle,
              description: l10n.reportProblemDesc,
            ),
            _GuideTile(
              icon: Icons.payments_outlined,
              iconColor: colors.warning,
              iconBackground: colors.warningContainer,
              title: l10n.suggestFareTitle,
              description: l10n.suggestFareDesc,
            ),
            _GuideTile(
              icon: Icons.location_on_outlined,
              iconColor: colors.info,
              iconBackground: colors.infoContainer,
              title: l10n.suggestTerminalTitle,
              description: l10n.suggestTerminalDesc,
            ),
          ],
        ),
      ],
    );
  }
}

class _GuideTile extends StatelessWidget {
  const _GuideTile({
    required this.icon,
    required this.iconColor,
    required this.iconBackground,
    required this.title,
    required this.description,
  });

  final IconData icon;
  final Color iconColor;
  final Color iconBackground;
  final String title;
  final String description;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;

    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: colors.inputBorder.withValues(alpha: 0.6)),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.035),
            blurRadius: 8,
            offset: const Offset(0, 2),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 42,
            height: 42,
            decoration: BoxDecoration(
              color: iconBackground,
              borderRadius: BorderRadius.circular(12),
            ),
            child: Icon(icon, size: 20, color: iconColor),
          ),
          const SizedBox(height: 8),
          Text(
            title,
            maxLines: 2,
            overflow: TextOverflow.ellipsis,
            style: TextStyle(
              color: colors.primaryText,
              fontSize: 14,
              fontWeight: FontWeight.w700,
              height: 1.25,
            ),
          ),
          const SizedBox(height: 6),
          Expanded(
            child: Text(
              description,
              maxLines: 3,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(
                color: colors.primaryText,
                fontSize: 12,
                height: 1.35,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
