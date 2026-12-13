import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/features/journey/presentation/states/tracking_state.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

/// The switch between the static view and the live follow-along. When live
/// cannot run, the state is [TrackingFailed] and this shows the start button
/// again, so the rider can retry.
class LiveStatusCard extends StatelessWidget {
  const LiveStatusCard({
    super.key,
    required this.journey,
    required this.tracking,
    required this.onFollow,
    required this.onStop,
  });

  final Journey journey;
  final TrackingState tracking;
  final VoidCallback onFollow;
  final VoidCallback onStop;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);

    final Widget content = switch (tracking) {
      TrackingIdle() || TrackingFailed() => SizedBox(
        width: double.infinity,
        child: FilledButton.icon(
          onPressed: onFollow,
          icon: const Icon(Icons.navigation),
          label: Text(l10n.journeyFollow),
        ),
      ),
      TrackingLocating() => Row(
        children: [
          const SizedBox.square(
            dimension: 20,
            child: CircularProgressIndicator(strokeWidth: 2),
          ),
          const SizedBox(width: 12),
          Expanded(child: Text(l10n.journeyLocating)),
          TextButton(onPressed: onStop, child: Text(l10n.journeyStopFollowing)),
        ],
      ),
      TrackingActive(:final progress) => Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            l10n.journeyStepOf(progress.legIndex + 1, journey.legs.length),
            style: theme.textTheme.labelLarge,
          ),
          const SizedBox(height: 4),
          Text(
            l10n.journeyRemaining(formatMinutes(progress.remainingMinutes, l10n)),
            style: theme.textTheme.headlineSmall,
          ),
          Text(
            l10n.journeyToEndOfStep(
              formatDistance(progress.remainingInLegMeters, l10n),
            ),
            style: theme.textTheme.bodyMedium,
          ),
          if (progress.isOffRoute) ...[
            const SizedBox(height: 8),
            Row(
              children: [
                Icon(
                  Icons.warning_amber_rounded,
                  color: theme.colorScheme.error,
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Text(
                    l10n.journeyOffRoute,
                    style: TextStyle(color: theme.colorScheme.error),
                  ),
                ),
              ],
            ),
          ],
          Align(
            alignment: AlignmentDirectional.centerEnd,
            child: TextButton(
              onPressed: onStop,
              child: Text(l10n.journeyStopFollowing),
            ),
          ),
        ],
      ),
      TrackingArrived() => Row(
        children: [
          Icon(Icons.check_circle, color: theme.colorScheme.primary),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              l10n.journeyArrived,
              style: theme.textTheme.titleMedium,
            ),
          ),
          TextButton(onPressed: onStop, child: Text(l10n.journeyDone)),
        ],
      ),
    };

    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
      child: Padding(padding: const EdgeInsets.all(16), child: content),
    );
  }
}
