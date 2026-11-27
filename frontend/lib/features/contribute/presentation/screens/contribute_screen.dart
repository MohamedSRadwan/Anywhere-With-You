import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/contribute_providers.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/community_thanks_banner.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/contribute_action_card.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/contributions_pagination_bar.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/mode_segmented_switcher.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/my_contribution_tile.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/report_problem_sheet.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/suggest_fare_change_sheet.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';

/// Hub screen for the Contribute tab (2x2 actions, community banner, paginated list).
class ContributeScreen extends ConsumerWidget {
  const ContributeScreen({super.key});

  Future<void> _openReportProblem(BuildContext context) async {
    final submitted = await ReportProblemSheet.show(context);
    if (submitted == true && context.mounted) {
      context.push('/contribute/success');
    }
  }

  Future<void> _openSuggestFare(BuildContext context) async {
    final submitted = await SuggestFareChangeSheet.show(context);
    if (submitted == true && context.mounted) {
      context.push('/contribute/success');
    }
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final bottomPadding = MediaQuery.paddingOf(context).bottom;

    final contributorsAsync = ref.watch(totalContributorsProvider);
    final contributionsAsync = ref.watch(myContributionsProvider);

    return Scaffold(
      body: SafeArea(
        bottom: false,
        child: SingleChildScrollView(
          padding: EdgeInsets.fromLTRB(20, 16, 20, 88 + bottomPadding),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                l10n.contributeTitle,
                textAlign: TextAlign.start,
                style: theme.textTheme.headlineSmall?.copyWith(
                  fontSize: 26,
                  fontWeight: FontWeight.w700,
                  color: colors.primaryText,
                ),
              ),
              const SizedBox(height: 6),
              Text(
                l10n.contributeSubtitle,
                textAlign: TextAlign.start,
                style: theme.textTheme.bodyMedium?.copyWith(
                  fontSize: 14,
                  color: colors.secondaryText,
                ),
              ),
              const SizedBox(height: 20),
              GridView.count(
                shrinkWrap: true,
                physics: const NeverScrollableScrollPhysics(),
                crossAxisCount: 2,
                mainAxisSpacing: 14,
                crossAxisSpacing: 14,
                childAspectRatio: 0.90,
                children: [
                  ContributeActionCard(
                    icon: Icons.alt_route_rounded,
                    iconColor: colors.success,
                    iconBackground: colors.successContainer,
                    title: l10n.suggestRouteTitle,
                    tag: l10n.suggestRouteTag,
                    description: l10n.suggestRouteDesc,
                    onTap: () => context.push(
                      '/contribute/map-form',
                      extra: ContributeMapMode.route,
                    ),
                  ),
                  ContributeActionCard(
                    icon: Icons.outlined_flag_rounded,
                    iconColor: theme.colorScheme.error,
                    iconBackground: colors.errorContainer,
                    title: l10n.reportProblemTitle,
                    tag: l10n.reportProblemTag,
                    description: l10n.reportProblemDesc,
                    onTap: () => _openReportProblem(context),
                  ),
                  ContributeActionCard(
                    icon: Icons.payments_outlined,
                    iconColor: colors.warning,
                    iconBackground: colors.warningContainer,
                    title: l10n.suggestFareTitle,
                    tag: l10n.suggestFareTag,
                    description: l10n.suggestFareDesc,
                    onTap: () => _openSuggestFare(context),
                  ),
                  ContributeActionCard(
                    icon: Icons.location_on_outlined,
                    iconColor: colors.info,
                    iconBackground: colors.infoContainer,
                    title: l10n.suggestTerminalTitle,
                    tag: l10n.suggestTerminalTag,
                    description: l10n.suggestTerminalDesc,
                    onTap: () => context.push(
                      '/contribute/map-form',
                      extra: ContributeMapMode.terminal,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 20),
              CommunityThanksBanner(
                contributorsCount: contributorsAsync.value ?? 1240,
              ),
              const SizedBox(height: 24),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    l10n.myContributionsTitle,
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontSize: 20,
                      fontWeight: FontWeight.w700,
                      color: colors.primaryText,
                    ),
                  ),
                  if (contributionsAsync.hasValue)
                    Text(
                      l10n.contributionsCount(
                        contributionsAsync.value!.totalItems,
                      ),
                      style: theme.textTheme.bodySmall?.copyWith(
                        fontSize: 13,
                        color: colors.secondaryText,
                      ),
                    ),
                ],
              ),
              const SizedBox(height: 14),
              contributionsAsync.when(
                loading: () => const Padding(
                  padding: EdgeInsets.symmetric(vertical: 32),
                  child: Center(child: CircularProgressIndicator()),
                ),
                error: (error, _) => Padding(
                  padding: const EdgeInsets.symmetric(vertical: 20),
                  child: Center(
                    child: FilledButton(
                      onPressed: () =>
                          ref.invalidate(myContributionsProvider),
                      child: Text(l10n.retry),
                    ),
                  ),
                ),
                data: (pageData) => Column(
                  children: [
                    for (final item in pageData.items)
                      MyContributionTile(item: item),
                    ContributionsPaginationBar(
                      currentPage: pageData.page,
                      totalPages: pageData.totalPages,
                      onPrevious: () => ref
                          .read(myContributionsProvider.notifier)
                          .previousPage(),
                      onNext: () => ref
                          .read(myContributionsProvider.notifier)
                          .nextPage(),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
