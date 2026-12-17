import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/features/journey/presentation/states/tracking_state.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/journey_leg_tile.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/live_status_card.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

/// The draggable panel under the map: totals, the option picker, the live card
/// and the ordered legs.
class JourneySheet extends StatelessWidget {
  const JourneySheet({
    super.key,
    required this.journeys,
    required this.selected,
    required this.tracking,
    required this.onSelected,
    required this.onFollow,
    required this.onStop,
  });

  static const initialSize = 0.4;

  final List<Journey> journeys;
  final int selected;
  final TrackingState tracking;
  final ValueChanged<int> onSelected;
  final VoidCallback onFollow;
  final VoidCallback onStop;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final journey = journeys[selected];
    final currentLeg = tracking.progress?.legIndex;

    return DraggableScrollableSheet(
      initialChildSize: initialSize,
      minChildSize: 0.18,
      maxChildSize: 0.9,
      snap: true,
      builder: (context, scrollController) {
        return Material(
          elevation: 8,
          color: theme.colorScheme.surface,
          borderRadius: const BorderRadius.vertical(top: Radius.circular(20)),
          clipBehavior: Clip.antiAlias,
          child: ListView(
            controller: scrollController,
            padding: EdgeInsets.only(
              bottom: MediaQuery.paddingOf(context).bottom + 16,
            ),
            children: [
              Center(
                child: Container(
                  width: 40,
                  height: 4,
                  margin: const EdgeInsets.symmetric(vertical: 10),
                  decoration: BoxDecoration(
                    color: theme.colorScheme.outlineVariant,
                    borderRadius: BorderRadius.circular(2),
                  ),
                ),
              ),
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: Row(
                  children: [
                    Text(
                      formatMinutes(journey.totalMinutes, l10n),
                      style: theme.textTheme.headlineMedium,
                    ),
                    const Spacer(),
                    Text(
                      journey.totalFare == null
                          ? l10n.fareUnknown
                          : formatFare(journey.totalFare!, l10n),
                      style: theme.textTheme.titleMedium,
                    ),
                  ],
                ),
              ),
              if (journeys.length > 1) _optionPicker(l10n),
              LiveStatusCard(
                journey: journey,
                tracking: tracking,
                onFollow: onFollow,
                onStop: onStop,
              ),
              for (var i = 0; i < journey.legs.length; i++)
                JourneyLegTile(
                  leg: journey.legs[i],
                  status: currentLeg == null
                      ? LegStatus.upcoming
                      : i < currentLeg
                      ? LegStatus.done
                      : i == currentLeg
                      ? LegStatus.current
                      : LegStatus.upcoming,
                ),
            ],
          ),
        );
      },
    );
  }

  Widget _optionPicker(AppLocalizations l10n) {
    return SingleChildScrollView(
      scrollDirection: Axis.horizontal,
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
      child: Row(
        children: [
          for (var i = 0; i < journeys.length; i++)
            Padding(
              padding: const EdgeInsetsDirectional.only(end: 8),
              child: ChoiceChip(
                selected: i == selected,
                onSelected: (_) => onSelected(i),
                label: Text(
                  '${l10n.journeyOption(i + 1)} · '
                  '${formatMinutes(journeys[i].totalMinutes, l10n)}',
                ),
              ),
            ),
        ],
      ),
    );
  }
}
