import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/contribute/models/contribution.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/contributions_provider.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/contribution_guide.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/contribution_status_section.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

class ContributeScreen extends ConsumerStatefulWidget {
  const ContributeScreen({super.key});

  @override
  ConsumerState<ContributeScreen> createState() => _ContributeScreenState();
}

class _ContributeScreenState extends ConsumerState<ContributeScreen> {
  static const _approvedPageSize = 3;

  var _showGuide = false;
  var _approvedPage = 0;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final contributionsAsync = ref.watch(myContributionsProvider);

    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 0),
          child: Column(
            children: [
              _buildHeader(context, l10n, colors),
              const SizedBox(height: 16),
              _buildAddContributionButton(l10n, theme),
              const SizedBox(height: 20),
              Expanded(
                child: contributionsAsync.when(
                  loading: () =>
                      const Center(child: CircularProgressIndicator()),
                  error: (error, _) => _buildError(context, l10n),
                  data: (contributions) => RefreshIndicator(
                    onRefresh: () => ref.refresh(myContributionsProvider.future),
                    child: SingleChildScrollView(
                      physics: const AlwaysScrollableScrollPhysics(),
                      padding: const EdgeInsets.fromLTRB(0, 4, 0, 96),
                      child: AnimatedSwitcher(
                        duration: const Duration(milliseconds: 180),
                        child: _showGuide
                            ? const ContributionGuide(key: ValueKey('guide'))
                            : _buildContributions(
                                context,
                                contributions,
                                key: const ValueKey('contributions'),
                              ),
                      ),
                    ),
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildHeader(
    BuildContext context,
    AppLocalizations l10n,
    AppThemeColors colors,
  ) {
    final theme = Theme.of(context);

    return Row(
      children: [
        Expanded(
          child: Text(
            l10n.contributeTitle,
            style: theme.textTheme.headlineSmall?.copyWith(
              color: colors.primaryText,
              fontSize: 21,
              fontWeight: FontWeight.w700,
            ),
          ),
        ),
        Material(
          color: colors.surface,
          shape: const CircleBorder(),
          elevation: theme.brightness == Brightness.dark ? 0 : 1,
          child: IconButton(
            tooltip: _showGuide
                ? l10n.closeContributionGuide
                : l10n.showContributionGuide,
            onPressed: () => setState(() => _showGuide = !_showGuide),
            icon: Icon(
              _showGuide ? Icons.close_rounded : Icons.info_outline_rounded,
              size: 20,
              color: colors.primaryText,
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildAddContributionButton(AppLocalizations l10n, ThemeData theme) {
    return Semantics(
      button: true,
      enabled: false,
      label: l10n.addContributionButton,
      child: Container(
        height: 48,
        width: double.infinity,
        decoration: BoxDecoration(
          color: theme.colorScheme.primary,
          borderRadius: BorderRadius.circular(14),
        ),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            const Icon(Icons.add_rounded, color: Colors.white, size: 20),
            const SizedBox(width: 8),
            Text(
              l10n.addContributionButton,
              style: const TextStyle(
                color: Colors.white,
                fontSize: 14,
                fontWeight: FontWeight.w600,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildError(BuildContext context, AppLocalizations l10n) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;

    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(
              l10n.unexpectedFailure,
              textAlign: TextAlign.center,
              style: TextStyle(color: colors.secondaryText),
            ),
            const SizedBox(height: 12),
            FilledButton(
              onPressed: () => ref.invalidate(myContributionsProvider),
              child: Text(l10n.retry),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildContributions(
    BuildContext context,
    List<Contribution> contributions, {
    required Key key,
  }) {
    final l10n = AppLocalizations.of(context)!;
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final approved = contributions
        .where((item) => item.status == ContributionStatus.approved)
        .toList();
    final underReview = contributions
        .where((item) => item.status == ContributionStatus.underReview)
        .toList();
    final rejected = contributions
        .where((item) => item.status == ContributionStatus.rejected)
        .toList();

    final pageCount = approved.isEmpty
        ? 1
        : (approved.length / _approvedPageSize).ceil();
    final currentPage = _approvedPage.clamp(0, pageCount - 1).toInt();
    final pageStart = currentPage * _approvedPageSize;
    final pageEnd = pageStart + _approvedPageSize < approved.length
        ? pageStart + _approvedPageSize
        : approved.length;
    final approvedPage = approved.sublist(pageStart, pageEnd);

    return Column(
      key: key,
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Expanded(
              child: Text(
                l10n.contributions,
                style: Theme.of(context).textTheme.titleMedium?.copyWith(
                  color: colors.primaryText,
                  fontSize: 16,
                  fontWeight: FontWeight.w700,
                ),
              ),
            ),
            Text(
              l10n.contributionsCount(contributions.length),
              style: TextStyle(
                color: colors.primaryText,
                fontSize: 13,
                fontWeight: FontWeight.w500,
              ),
            ),
          ],
        ),
        const SizedBox(height: 18),
        ContributionStatusSection(
          title: l10n.statusApproved,
          count: approved.length,
          contributions: approvedPage,
          countColor: colors.success,
          countBackground: colors.successContainer,
        ),
        if (pageCount > 1) ...[
          const SizedBox(height: 2),
          _ApprovedPagination(
            currentPage: currentPage,
            pageCount: pageCount,
            onPageChanged: (page) => setState(() => _approvedPage = page),
          ),
        ],
        const SizedBox(height: 20),
        ContributionStatusSection(
          title: l10n.statusUnderReview,
          count: underReview.length,
          contributions: underReview,
          countColor: colors.warning,
          countBackground: colors.warningContainer,
        ),
        const SizedBox(height: 20),
        ContributionStatusSection(
          title: l10n.statusRejected,
          count: rejected.length,
          contributions: rejected,
          countColor: Theme.of(context).colorScheme.error,
          countBackground: colors.errorContainer,
        ),
      ],
    );
  }
}

class _ApprovedPagination extends StatelessWidget {
  const _ApprovedPagination({
    required this.currentPage,
    required this.pageCount,
    required this.onPageChanged,
  });

  final int currentPage;
  final int pageCount;
  final ValueChanged<int> onPageChanged;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isRtl = Directionality.of(context) == TextDirection.rtl;

    return Padding(
      padding: const EdgeInsets.only(top: 4, bottom: 14),
      child: Row(
        children: [
          _PageButton(
            icon: isRtl
                ? Icons.chevron_right_rounded
                : Icons.chevron_left_rounded,
            tooltip: l10n.previousPage,
            enabled: currentPage > 0,
            onPressed: () => onPageChanged(currentPage - 1),
          ),
          Expanded(
            child: Text(
              l10n.pageOfTotal(currentPage + 1, pageCount),
              textAlign: TextAlign.center,
              style: TextStyle(
                color: colors.primaryText,
                fontSize: 12,
                fontWeight: FontWeight.w500,
              ),
            ),
          ),
          _PageButton(
            icon: isRtl
                ? Icons.chevron_left_rounded
                : Icons.chevron_right_rounded,
            tooltip: l10n.nextPage,
            enabled: currentPage < pageCount - 1,
            onPressed: () => onPageChanged(currentPage + 1),
          ),
        ],
      ),
    );
  }
}

class _PageButton extends StatelessWidget {
  const _PageButton({
    required this.icon,
    required this.tooltip,
    required this.enabled,
    required this.onPressed,
  });

  final IconData icon;
  final String tooltip;
  final bool enabled;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;

    return Material(
      color: colors.surface,
      shape: const CircleBorder(),
      child: IconButton(
        tooltip: tooltip,
        onPressed: enabled ? onPressed : null,
        icon: Icon(icon, color: enabled ? colors.primaryText : colors.textHint),
      ),
    );
  }
}
