import 'dart:math' as math;

import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/failure_messages.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/admin/data/models/route_contribution.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/route_contribution_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/screens/route_contribution_map_screen.dart';
import 'package:anywhere_with_you/features/admin/presentation/widgets/route_contribution_review_card.dart';
import 'package:anywhere_with_you/features/suggestion/data/models/suggestion.dart';
import 'package:anywhere_with_you/features/suggestion/presentation/suggestion_view_model.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';

/// Mixed review queue for field suggestions and route contributions.
class SuggestionPage extends ConsumerStatefulWidget {
  const SuggestionPage({super.key});

  @override
  ConsumerState<SuggestionPage> createState() => _SuggestionPageState();
}

class _SuggestionPageState extends ConsumerState<SuggestionPage> {
  RouteContributionSort _sort = RouteContributionSort.newest;

  Future<void> _approveSuggestion(Suggestion suggestion) async {
    try {
      await ref
          .read(suggestionViewModelProvider.notifier)
          .approveSuggestion(suggestion.id);
      if (!mounted) return;
      _showMessage(AppLocalizations.of(context)!.suggestionApprovedMessage);
    } catch (error) {
      if (!mounted) return;
      _showError(error);
    }
  }

  Future<void> _rejectSuggestion(Suggestion suggestion) async {
    try {
      final reason = await showDialog<String>(
        context: context,
        builder: (_) => const _RejectionReasonDialog(),
      );
      if (reason == null) return;

      await ref
          .read(suggestionViewModelProvider.notifier)
          .rejectSuggestion(suggestion.id, reason);
      if (!mounted) return;
      _showMessage(AppLocalizations.of(context)!.suggestionRejectedMessage);
    } catch (error) {
      if (!mounted) return;
      _showError(error);
    }
  }

  Future<void> _applyContribution(RouteContribution contribution) async {
    try {
      await ref
          .read(routeContributionReviewProvider.notifier)
          .applyContribution(contribution.id);
      if (!mounted) return;
      _showMessage(
        AppLocalizations.of(context)!.routeContributionAppliedMessage,
      );
    } catch (error) {
      if (!mounted) return;
      _showError(error);
    }
  }

  Future<void> _rejectContribution(RouteContribution contribution) async {
    try {
      final reason = await showContributionRejectionDialog(context);
      if (reason == null) return;

      await ref
          .read(routeContributionReviewProvider.notifier)
          .rejectContribution(contribution.id, reason);
      if (!mounted) return;
      _showMessage(
        AppLocalizations.of(context)!.routeContributionRejectedMessage,
      );
    } catch (error) {
      if (!mounted) return;
      _showError(error);
    }
  }

  void _openContributionMap(RouteContribution contribution) {
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => RouteContributionMapScreen(contribution: contribution),
      ),
    );
  }

  void _showMessage(String message) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(message)));
  }

  void _showError(Object error) {
    final l10n = AppLocalizations.of(context)!;
    final message = error is Failure
        ? failureMessage(error, l10n)
        : l10n.unexpectedFailure;
    _showMessage(message);
  }

  Future<void> _refresh() async {
    await Future.wait([
      ref.read(suggestionViewModelProvider.notifier).refresh(),
      ref.read(routeContributionReviewProvider.notifier).refresh(),
    ]);
  }

  Future<void> _goToPage(int page) async {
    await Future.wait([
      ref.read(suggestionViewModelProvider.notifier).goToPage(page),
      ref.read(routeContributionReviewProvider.notifier).goToPage(page),
    ]);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final suggestionsAsync = ref.watch(suggestionViewModelProvider);
    final contributionsAsync = ref.watch(routeContributionReviewProvider);

    return Scaffold(
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(20, 12, 20, 8),
              child: Row(
                children: [
                  IconButton(
                    onPressed: () {
                      if (context.canPop()) {
                        context.pop();
                      } else {
                        context.go('/admin');
                      }
                    },
                    icon: const Icon(Icons.arrow_back_ios_new, size: 18),
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          l10n.suggestionReviewTitle,
                          style: theme.textTheme.headlineSmall?.copyWith(
                            fontSize: 23,
                            fontWeight: FontWeight.w700,
                            color: colors.primaryText,
                          ),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          l10n.suggestionReviewSubtitle,
                          style: TextStyle(
                            fontSize: 13,
                            color: colors.secondaryText,
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            Expanded(
              child: _buildBody(context, suggestionsAsync, contributionsAsync),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildBody(
    BuildContext context,
    AsyncValue<SuggestionReviewState> suggestionsAsync,
    AsyncValue<RouteContributionReviewState> contributionsAsync,
  ) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final error = suggestionsAsync.error ?? contributionsAsync.error;

    if (error != null) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                error is Failure ? failureMessage(error, l10n) : l10n.unexpectedFailure,
                textAlign: TextAlign.center,
                style: TextStyle(color: colors.secondaryText),
              ),
              const SizedBox(height: 12),
              FilledButton(
                onPressed: () {
                  ref.invalidate(suggestionViewModelProvider);
                  ref.invalidate(routeContributionReviewProvider);
                },
                child: Text(l10n.retry),
              ),
            ],
          ),
        ),
      );
    }

    if (suggestionsAsync.isLoading || contributionsAsync.isLoading) {
      return const Center(child: CircularProgressIndicator());
    }

    return _buildContent(
      context,
      suggestionsAsync.requireValue,
      contributionsAsync.requireValue,
    );
  }

  Widget _buildContent(
    BuildContext context,
    SuggestionReviewState suggestionState,
    RouteContributionReviewState contributionState,
  ) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final entries = _entries(suggestionState, contributionState);
    final totalPages = math.max(
      suggestionState.totalPages,
      contributionState.totalPages,
    );
    final pageIndex = math.max(
      suggestionState.pageIndex,
      contributionState.pageIndex,
    );

    return Column(
      children: [
        Expanded(
          child: RefreshIndicator(
            onRefresh: _refresh,
            child: ListView(
              physics: const AlwaysScrollableScrollPhysics(),
              padding: const EdgeInsets.fromLTRB(20, 8, 20, 16),
              children: [
                _ReviewSortBar(
                  sort: _sort,
                  onChanged: (sort) => setState(() => _sort = sort),
                ),
                const SizedBox(height: 12),
                if (entries.isEmpty)
                  SizedBox(
                    height: 200,
                    child: Center(
                      child: Text(
                        l10n.noPendingReviewItems,
                        textAlign: TextAlign.center,
                        style: TextStyle(color: colors.secondaryText),
                      ),
                    ),
                  )
                else
                  for (final entry in entries)
                    Padding(
                      padding: const EdgeInsets.only(bottom: 14),
                      child: entry.suggestion != null
                          ? _SuggestionCard(
                              suggestion: entry.suggestion!,
                              tag: entry.tag,
                              isProcessing: suggestionState.processingIds
                                  .contains(entry.suggestion!.id),
                              onApprove: () =>
                                  _approveSuggestion(entry.suggestion!),
                              onReject: () =>
                                  _rejectSuggestion(entry.suggestion!),
                            )
                          : RouteContributionReviewCard(
                              contribution: entry.contribution!,
                              isProcessing: contributionState.processingIds
                                  .contains(entry.contribution!.id),
                              onTap: () =>
                                  _openContributionMap(entry.contribution!),
                              onApply: () =>
                                  _applyContribution(entry.contribution!),
                              onReject: () =>
                                  _rejectContribution(entry.contribution!),
                            ),
                    ),
              ],
            ),
          ),
        ),
        if (totalPages > 1)
          Padding(
            padding: const EdgeInsets.fromLTRB(20, 4, 20, 16),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                IconButton(
                  tooltip: l10n.previousPage,
                  onPressed: pageIndex > 0
                      ? () => _goToPage(pageIndex - 1)
                      : null,
                  icon: const Icon(Icons.chevron_left),
                ),
                Text(
                  l10n.pageOfTotal(pageIndex + 1, totalPages),
                  style: TextStyle(color: colors.secondaryText),
                ),
                IconButton(
                  tooltip: l10n.nextPage,
                  onPressed: pageIndex + 1 < totalPages
                      ? () => _goToPage(pageIndex + 1)
                      : null,
                  icon: const Icon(Icons.chevron_right),
                ),
              ],
            ),
          ),
      ],
    );
  }

  List<_ReviewEntry> _entries(
    SuggestionReviewState suggestionState,
    RouteContributionReviewState contributionState,
  ) {
    final entries = <_ReviewEntry>[
      for (final suggestion in suggestionState.suggestions)
        _ReviewEntry.suggestion(suggestion),
      for (final contribution in contributionState.contributions)
        _ReviewEntry.contribution(contribution),
    ];
    entries.sort((a, b) {
      switch (_sort) {
        case RouteContributionSort.newest:
          return b.createdAt.compareTo(a.createdAt);
        case RouteContributionSort.oldest:
          return a.createdAt.compareTo(b.createdAt);
        case RouteContributionSort.type:
          final byTag = a.tag.compareTo(b.tag);
          return byTag != 0 ? byTag : b.createdAt.compareTo(a.createdAt);
      }
    });
    return entries;
  }
}

/// Unified row shown in the mixed review queue.
class _ReviewEntry {
  _ReviewEntry.suggestion(Suggestion suggestion)
    : suggestion = suggestion,
      contribution = null,
      tag = suggestion.fieldName.toUpperCase();

  _ReviewEntry.contribution(RouteContribution contribution)
    : contribution = contribution,
      suggestion = null,
      tag = contribution.type;

  final Suggestion? suggestion;
  final RouteContribution? contribution;
  final String tag;

  DateTime get createdAt =>
      suggestion?.createdAt ??
      contribution?.createdAt ??
      DateTime.fromMillisecondsSinceEpoch(0);
}

class _ReviewSortBar extends StatelessWidget {
  const _ReviewSortBar({required this.sort, required this.onChanged});

  final RouteContributionSort sort;
  final ValueChanged<RouteContributionSort> onChanged;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Row(
      children: [
        Text(
          l10n.sortByLabel,
          style: TextStyle(fontSize: 12, color: colors.secondaryText),
        ),
        const SizedBox(width: 8),
        Expanded(
          child: Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              _SortChip(
                label: l10n.sortNewest,
                selected: sort == RouteContributionSort.newest,
                onSelected: () => onChanged(RouteContributionSort.newest),
              ),
              _SortChip(
                label: l10n.sortOldest,
                selected: sort == RouteContributionSort.oldest,
                onSelected: () => onChanged(RouteContributionSort.oldest),
              ),
              _SortChip(
                label: l10n.sortByType,
                selected: sort == RouteContributionSort.type,
                onSelected: () => onChanged(RouteContributionSort.type),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _SortChip extends StatelessWidget {
  const _SortChip({
    required this.label,
    required this.selected,
    required this.onSelected,
  });

  final String label;
  final bool selected;
  final VoidCallback onSelected;

  @override
  Widget build(BuildContext context) {
    return ChoiceChip(
      label: Text(label),
      selected: selected,
      onSelected: (_) => onSelected(),
      visualDensity: VisualDensity.compact,
    );
  }
}

class _RejectionReasonDialog extends StatefulWidget {
  const _RejectionReasonDialog();

  @override
  State<_RejectionReasonDialog> createState() =>
      _RejectionReasonDialogState();
}

class _RejectionReasonDialogState extends State<_RejectionReasonDialog> {
  final _controller = TextEditingController();

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final trimmedReason = _controller.text.trim();
    final l10n = AppLocalizations.of(context)!;
    return AlertDialog(
      title: Text(l10n.rejectSuggestionDialogTitle),
      content: TextField(
        controller: _controller,
        autofocus: true,
        minLines: 2,
        maxLines: 4,
        onChanged: (_) => setState(() {}),
        decoration: InputDecoration(
          hintText: l10n.rejectionReasonHint,
          helperText: trimmedReason.isEmpty
              ? l10n.rejectionReasonRequired
              : null,
        ),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.pop(context),
          child: Text(l10n.cancel),
        ),
        FilledButton(
          onPressed: trimmedReason.isEmpty
              ? null
              : () => Navigator.pop(context, trimmedReason),
          child: Text(l10n.rejectSuggestionButton),
        ),
      ],
    );
  }
}

class _SuggestionCard extends StatelessWidget {
  const _SuggestionCard({
    required this.suggestion,
    required this.tag,
    required this.isProcessing,
    required this.onApprove,
    required this.onReject,
  });

  final Suggestion suggestion;
  final String tag;
  final bool isProcessing;
  final VoidCallback onApprove;
  final VoidCallback onReject;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;

    return Card(
      color: colors.surface,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(18),
        side: BorderSide(color: colors.inputBorder.withValues(alpha: 0.6)),
      ),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Expanded(
                  child: Text(
                    '${l10n.suggestionIdLabel} #${suggestion.id}',
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: colors.primaryText,
                    ),
                  ),
                ),
                ReviewTag(
                  label: tag,
                  color: colors.warningContainer,
                  foregroundColor: colors.warning,
                ),
              ],
            ),
            const SizedBox(height: 14),
            _SuggestionDetail(
              label: l10n.suggestionSubmitterLabel,
              value: suggestion.suggesterId ?? '—',
            ),
            if (suggestion.routeId != null)
              _SuggestionDetail(
                label: l10n.suggestionRouteLabel,
                value: suggestion.routeId.toString(),
              ),
            if (suggestion.baseRevisionId != null)
              _SuggestionDetail(
                label: l10n.suggestionRevisionLabel,
                value: suggestion.baseRevisionId.toString(),
              ),
            _SuggestionDetail(
              label: l10n.suggestionFieldLabel,
              value: suggestion.fieldName,
            ),
            const SizedBox(height: 8),
            Text(
              l10n.suggestionValueLabel,
              style: TextStyle(
                fontSize: 12,
                fontWeight: FontWeight.w600,
                color: colors.secondaryText,
              ),
            ),
            const SizedBox(height: 5),
            Container(
              width: double.infinity,
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: colors.surfaceVariant,
                borderRadius: BorderRadius.circular(12),
              ),
              child: SelectableText(
                suggestion.proposedValue,
                style: TextStyle(
                  fontSize: 14,
                  color: colors.primaryText,
                  fontFamily: 'monospace',
                ),
              ),
            ),
            const SizedBox(height: 16),
            Row(
              children: [
                Expanded(
                  child: OutlinedButton.icon(
                    onPressed: isProcessing ? null : onReject,
                    icon: const Icon(Icons.close, size: 18),
                    label: Text(l10n.rejectSuggestionButton),
                    style: OutlinedButton.styleFrom(
                      foregroundColor: theme.colorScheme.error,
                    ),
                  ),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: FilledButton.icon(
                    onPressed: isProcessing ? null : onApprove,
                    icon: isProcessing
                        ? const SizedBox.square(
                            dimension: 16,
                            child: CircularProgressIndicator(strokeWidth: 2),
                          )
                        : const Icon(Icons.check, size: 18),
                    label: Text(l10n.approveSuggestionButton),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _SuggestionDetail extends StatelessWidget {
  const _SuggestionDetail({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 130,
            child: Text(
              label,
              style: TextStyle(fontSize: 12, color: colors.secondaryText),
            ),
          ),
          Expanded(
            child: Text(
              value,
              style: TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.w600,
                color: colors.primaryText,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
