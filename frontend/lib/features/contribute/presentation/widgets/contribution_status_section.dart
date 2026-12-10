import 'package:anywhere_with_you/features/contribute/models/contribution.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/contribution_card.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

class ContributionStatusSection extends StatelessWidget {
  const ContributionStatusSection({
    super.key,
    required this.title,
    required this.count,
    required this.contributions,
    required this.countColor,
    required this.countBackground,
  });

  final String title;
  final int count;
  final List<Contribution> contributions;
  final Color countColor;
  final Color countBackground;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.colorScheme;
    final l10n = AppLocalizations.of(context)!;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Expanded(
              child: Text(
                title,
                style: theme.textTheme.titleMedium?.copyWith(
                  color: colors.onSurface,
                  fontSize: 15,
                  fontWeight: FontWeight.w700,
                ),
              ),
            ),
            Container(
              constraints: const BoxConstraints(minWidth: 24),
              padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
              decoration: BoxDecoration(
                color: countBackground,
                borderRadius: BorderRadius.circular(999),
              ),
              child: Text(
                '$count',
                textAlign: TextAlign.center,
                style: TextStyle(
                  color: countColor,
                  fontSize: 12,
                  fontWeight: FontWeight.w700,
                ),
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        for (final contribution in contributions)
          ContributionCard(
            key: ValueKey(contribution.id),
            contribution: contribution,
          ),
        if (contributions.isEmpty)
          Padding(
            padding: const EdgeInsets.symmetric(vertical: 8),
            child: Text(
              l10n.noContributionsForStatus,
              style: theme.textTheme.bodySmall,
            ),
          ),
      ],
    );
  }
}
