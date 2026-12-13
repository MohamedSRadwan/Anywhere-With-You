import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/failure_messages.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/suggestion/data/models/suggestion.dart';
import 'package:anywhere_with_you/features/suggestion/presentation/suggestion_view_model.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';

class SuggestionPage extends ConsumerWidget {
  const SuggestionPage({super.key});

  Future<void> _approve(
    BuildContext context,
    WidgetRef ref,
    Suggestion suggestion,
  ) async {
    try {
      await ref
          .read(suggestionViewModelProvider.notifier)
          .approveSuggestion(suggestion.id);
      if (!context.mounted) return;
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            content: Text(AppLocalizations.of(context)!.suggestionApprovedMessage),
          ),
        );
    } catch (error) {
      if (!context.mounted) return;
      _showError(context, error);
    }
  }

  Future<void> _reject(
    BuildContext context,
    WidgetRef ref,
    Suggestion suggestion,
  ) async {
    try {
      final reason = await showDialog<String>(
        context: context,
        builder: (_) => const _RejectionReasonDialog(),
      );
      if (reason == null) return;

      await ref
          .read(suggestionViewModelProvider.notifier)
          .rejectSuggestion(suggestion.id, reason);
      if (!context.mounted) return;
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            content: Text(AppLocalizations.of(context)!.suggestionRejectedMessage),
          ),
        );
    } catch (error) {
      if (!context.mounted) return;
      _showError(context, error);
    }
  }

  void _showError(BuildContext context, Object error) {
    final l10n = AppLocalizations.of(context)!;
    final message = error is Failure
        ? failureMessage(error, l10n)
        : l10n.unexpectedFailure;
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(message)));
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final suggestionsAsync = ref.watch(suggestionViewModelProvider);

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
              child: suggestionsAsync.when(
                loading: () => const Center(
                  child: CircularProgressIndicator(),
                ),
                error: (error, _) => Center(
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          error is Failure
                              ? failureMessage(error, l10n)
                              : l10n.unexpectedFailure,
                          textAlign: TextAlign.center,
                          style: TextStyle(color: colors.secondaryText),
                        ),
                        const SizedBox(height: 12),
                        FilledButton(
                          onPressed: () => ref.invalidate(
                            suggestionViewModelProvider,
                          ),
                          child: Text(l10n.retry),
                        ),
                      ],
                    ),
                  ),
                ),
                data: (state) => Column(
                  children: [
                    Expanded(
                      child: RefreshIndicator(
                        onRefresh: () => ref
                            .read(suggestionViewModelProvider.notifier)
                            .refresh(),
                        child: ListView(
                          physics: const AlwaysScrollableScrollPhysics(),
                          padding: const EdgeInsets.fromLTRB(20, 8, 20, 16),
                          children: state.suggestions.isEmpty
                              ? [
                                  SizedBox(
                                    height: 240,
                                    child: Center(
                                      child: Text(
                                        l10n.noPendingSuggestions,
                                        textAlign: TextAlign.center,
                                        style: TextStyle(
                                          color: colors.secondaryText,
                                        ),
                                      ),
                                    ),
                                  ),
                                ]
                              : [
                                  for (final suggestion in state.suggestions)
                                    Padding(
                                      padding:
                                          const EdgeInsets.only(bottom: 14),
                                      child: _SuggestionCard(
                                        suggestion: suggestion,
                                        isProcessing: state.processingIds
                                            .contains(suggestion.id),
                                        onApprove: () => _approve(
                                          context,
                                          ref,
                                          suggestion,
                                        ),
                                        onReject: () => _reject(
                                          context,
                                          ref,
                                          suggestion,
                                        ),
                                      ),
                                    ),
                                ],
                        ),
                      ),
                    ),
                    if (state.totalPages > 1)
                      Padding(
                        padding: const EdgeInsets.fromLTRB(20, 4, 20, 16),
                        child: Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            IconButton(
                              tooltip: l10n.previousPage,
                              onPressed: state.pageIndex > 0
                                  ? () => ref
                                        .read(suggestionViewModelProvider
                                            .notifier)
                                        .previousPage()
                                  : null,
                              icon: const Icon(Icons.chevron_left),
                            ),
                            Text(
                              l10n.pageOfTotal(
                                state.pageIndex + 1,
                                state.totalPages,
                              ),
                              style: TextStyle(color: colors.secondaryText),
                            ),
                            IconButton(
                              tooltip: l10n.nextPage,
                              onPressed:
                                  state.pageIndex + 1 < state.totalPages
                                  ? () => ref
                                        .read(suggestionViewModelProvider
                                            .notifier)
                                        .nextPage()
                                  : null,
                              icon: const Icon(Icons.chevron_right),
                            ),
                          ],
                        ),
                      ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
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
    required this.isProcessing,
    required this.onApprove,
    required this.onReject,
  });

  final Suggestion suggestion;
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
                _PendingBadge(),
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

class _PendingBadge extends StatelessWidget {
  const _PendingBadge();

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
      decoration: BoxDecoration(
        color: colors.warningContainer,
        borderRadius: BorderRadius.circular(999),
      ),
      child: Text(
        AppLocalizations.of(context)!.suggestionPendingLabel,
        style: TextStyle(
          fontSize: 11,
          fontWeight: FontWeight.w700,
          color: colors.warning,
        ),
      ),
    );
  }
}