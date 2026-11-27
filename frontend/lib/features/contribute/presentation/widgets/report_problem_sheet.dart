import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/contribute/data/models/problem_report_draft.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/contribute_providers.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

/// Modal bottom sheet for reporting a route, fare, or terminal problem.
class ReportProblemSheet extends ConsumerStatefulWidget {
  const ReportProblemSheet({super.key});

  static Future<bool?> show(BuildContext context) {
    return showModalBottomSheet<bool>(
      context: context,
      isScrollControlled: true,
      useSafeArea: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (_) => const ReportProblemSheet(),
    );
  }

  @override
  ConsumerState<ReportProblemSheet> createState() => _ReportProblemSheetState();
}

class _ReportProblemSheetState extends ConsumerState<ReportProblemSheet> {
  final _detailsController = TextEditingController();
  ProblemReason _selectedReason = ProblemReason.wrongRoute;
  String? _errorText;
  bool _submitting = false;

  @override
  void dispose() {
    _detailsController.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    final l10n = AppLocalizations.of(context)!;
    final details = _detailsController.text.trim();
    if (details.length < 5) {
      setState(() => _errorText = l10n.validationMinProblemDetails);
      return;
    }

    setState(() {
      _submitting = true;
      _errorText = null;
    });

    await ref
        .read(myContributionsProvider.notifier)
        .submitProblemReport(
          ProblemReportDraft(reason: _selectedReason, details: details),
        );

    if (mounted) {
      Navigator.of(context).pop(true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final bottomInset = MediaQuery.viewInsetsOf(context).bottom;

    final reasons = [
      (ProblemReason.wrongRoute, l10n.reasonWrongRoute),
      (ProblemReason.wrongFare, l10n.reasonWrongFare),
      (ProblemReason.closedTerminal, l10n.reasonClosedTerminal),
      (ProblemReason.other, l10n.reasonOther),
    ];

    return Container(
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: const BorderRadius.vertical(top: Radius.circular(24)),
      ),
      padding: EdgeInsets.fromLTRB(20, 12, 20, 24 + bottomInset),
      child: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Center(
              child: Container(
                width: 40,
                height: 4,
                decoration: BoxDecoration(
                  color: colors.inputBorder,
                  borderRadius: BorderRadius.circular(999),
                ),
              ),
            ),
            const SizedBox(height: 18),
            Text(
              l10n.reportProblemTitle,
              textAlign: TextAlign.start,
              style: theme.textTheme.headlineSmall?.copyWith(
                fontSize: 20,
                fontWeight: FontWeight.w700,
                color: colors.primaryText,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              l10n.chooseReasonLabel,
              textAlign: TextAlign.start,
              style: theme.textTheme.bodySmall?.copyWith(
                fontSize: 13,
                color: colors.secondaryText,
              ),
            ),
            const SizedBox(height: 12),
            Wrap(
              spacing: 10,
              runSpacing: 10,
              children: [
                for (final (reason, label) in reasons)
                  _ReasonChip(
                    label: label,
                    selected: _selectedReason == reason,
                    onTap: () => setState(() => _selectedReason = reason),
                  ),
              ],
            ),
            const SizedBox(height: 18),
            Text(
              l10n.noteLabel,
              textAlign: TextAlign.start,
              style: TextStyle(
                fontSize: 14,
                fontWeight: FontWeight.w600,
                color: colors.primaryText,
              ),
            ),
            const SizedBox(height: 8),
            TextField(
              controller: _detailsController,
              minLines: 4,
              maxLines: 5,
              onChanged: (_) {
                if (_errorText != null) setState(() => _errorText = null);
              },
              decoration: InputDecoration(
                hintText: l10n.problemDetailsHint,
                errorText: _errorText,
              ),
            ),
            const SizedBox(height: 20),
            SizedBox(
              height: 54,
              child: FilledButton(
                onPressed: _submitting ? null : _submit,
                style: FilledButton.styleFrom(
                  backgroundColor: colors.accent,
                  foregroundColor: colors.onAccent,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
                child: _submitting
                    ? SizedBox(
                        width: 22,
                        height: 22,
                        child: CircularProgressIndicator(
                          strokeWidth: 2.2,
                          color: colors.onAccent,
                        ),
                      )
                    : Text(l10n.submitReportButton),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _ReasonChip extends StatelessWidget {
  const _ReasonChip({
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final isDark = theme.brightness == Brightness.dark;

    return Material(
      color: selected ? theme.colorScheme.primary : colors.surface,
      borderRadius: BorderRadius.circular(999),
      child: InkWell(
        borderRadius: BorderRadius.circular(999),
        onTap: onTap,
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(999),
            border: selected ? null : Border.all(color: colors.inputBorder),
            boxShadow: selected || isDark
                ? null
                : const [
                    BoxShadow(
                      color: Color(0x0A000000),
                      blurRadius: 6,
                      offset: Offset(0, 2),
                    ),
                  ],
          ),
          child: Text(
            label,
            style: TextStyle(
              fontSize: 13,
              fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
              color: selected
                  ? theme.colorScheme.onPrimary
                  : colors.primaryText,
            ),
          ),
        ),
      ),
    );
  }
}
