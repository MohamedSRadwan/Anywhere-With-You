import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

enum JourneyFeedback { positive, negative }

/// Modal bottom sheet shown when the user completes a journey.
class JourneyCompletedSheet extends StatefulWidget {
  const JourneyCompletedSheet({
    super.key,
    required this.journey,
    this.destinationLabel,
    this.onReport,
    required this.onConfirm,
  });

  final Journey journey;
  final String? destinationLabel;
  final VoidCallback? onReport;
  final ValueChanged<JourneyFeedback?> onConfirm;

  @override
  State<JourneyCompletedSheet> createState() => _JourneyCompletedSheetState();
}

class _JourneyCompletedSheetState extends State<JourneyCompletedSheet> {
  JourneyFeedback? _feedback;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;

    final durationText = formatMinutes(widget.journey.totalMinutes, l10n);
    final subtitle =
        widget.destinationLabel != null &&
            widget.destinationLabel!.trim().isNotEmpty
        ? '${widget.destinationLabel!.trim()} · $durationText'
        : durationText;

    return SafeArea(
      top: false,
      child: Padding(
        padding: const EdgeInsets.fromLTRB(20, 12, 20, 20),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            // Drag handle
            Container(
              width: 40,
              height: 4,
              decoration: BoxDecoration(
                color: theme.colorScheme.outlineVariant,
                borderRadius: BorderRadius.circular(2),
              ),
            ),
            const SizedBox(height: 20),
            // Celebration icon badge
            Container(
              width: 72,
              height: 72,
              decoration: BoxDecoration(
                color: theme.colorScheme.primaryContainer.withValues(
                  alpha: 0.45,
                ),
                shape: BoxShape.circle,
              ),
              child: Icon(
                Icons.celebration_outlined,
                size: 34,
                color: theme.colorScheme.primary,
              ),
            ),
            const SizedBox(height: 16),
            Text(
              l10n.arrivedSafelyTitle,
              style: theme.textTheme.headlineSmall?.copyWith(
                fontWeight: FontWeight.w700,
              ),
              textAlign: TextAlign.center,
            ),
            const SizedBox(height: 6),
            Text(
              subtitle,
              style: theme.textTheme.bodyMedium?.copyWith(
                color: theme.colorScheme.onSurfaceVariant,
              ),
              textAlign: TextAlign.center,
            ),
            const SizedBox(height: 24),
            Text(
              l10n.howWasJourneyQuestion,
              style: theme.textTheme.titleMedium?.copyWith(
                fontWeight: FontWeight.w700,
              ),
              textAlign: TextAlign.center,
            ),
            const SizedBox(height: 14),
            Row(
              children: [
                Expanded(
                  child: _FeedbackOptionCard(
                    key: const Key('journey-feedback-positive'),
                    icon: _feedback == JourneyFeedback.positive
                        ? Icons.thumb_up
                        : Icons.thumb_up_outlined,
                    label: l10n.feedbackGreat,
                    selected: _feedback == JourneyFeedback.positive,
                    accentColor: theme.colorScheme.primary,
                    onTap: () =>
                        setState(() => _feedback = JourneyFeedback.positive),
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: _FeedbackOptionCard(
                    key: const Key('journey-feedback-negative'),
                    icon: _feedback == JourneyFeedback.negative
                        ? Icons.thumb_down
                        : Icons.thumb_down_outlined,
                    label: l10n.feedbackBad,
                    selected: _feedback == JourneyFeedback.negative,
                    accentColor: theme.colorScheme.error,
                    onTap: () =>
                        setState(() => _feedback = JourneyFeedback.negative),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 14),
            TextButton.icon(
              key: const Key('journey-report-button'),
              onPressed: widget.onReport,
              icon: const Icon(Icons.flag_outlined, size: 18),
              label: Text(l10n.reportDifferentRoute),
            ),
            const SizedBox(height: 12),
            SizedBox(
              width: double.infinity,
              child: FilledButton(
                key: const Key('journey-completed-confirm-button'),
                onPressed: () => widget.onConfirm(_feedback),
                style: FilledButton.styleFrom(
                  minimumSize: const Size(double.infinity, 52),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
                child: Text(
                  l10n.journeyDone,
                  style: theme.textTheme.titleMedium?.copyWith(
                    color: theme.colorScheme.onPrimary,
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _FeedbackOptionCard extends StatelessWidget {
  const _FeedbackOptionCard({
    super.key,
    required this.icon,
    required this.label,
    required this.selected,
    required this.accentColor,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final bool selected;
  final Color accentColor;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Material(
      color: selected
          ? accentColor.withValues(alpha: 0.1)
          : theme.colorScheme.surfaceContainerLowest,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(14),
        side: BorderSide(
          color: selected
              ? accentColor
              : theme.colorScheme.outlineVariant.withValues(alpha: 0.7),
          width: selected ? 1.5 : 1,
        ),
      ),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(14),
        child: Padding(
          padding: const EdgeInsets.symmetric(vertical: 16, horizontal: 12),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(
                icon,
                size: 24,
                color: selected
                    ? accentColor
                    : theme.colorScheme.onSurfaceVariant,
              ),
              const SizedBox(height: 8),
              Text(
                label,
                style: theme.textTheme.bodyMedium?.copyWith(
                  fontWeight: FontWeight.w600,
                  color: selected
                      ? accentColor
                      : theme.colorScheme.onSurfaceVariant,
                ),
                textAlign: TextAlign.center,
              ),
            ],
          ),
        ),
      ),
    );
  }
}
