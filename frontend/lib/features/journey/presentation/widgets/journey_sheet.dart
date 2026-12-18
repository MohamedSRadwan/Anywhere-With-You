import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/features/journey/presentation/states/tracking_state.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/journey_leg_tile.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/live_status_card.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

/// Sort mode for the "Best options" sheet.
enum JourneySortMode { fastest, cheapest }

/// The draggable panel under the map supporting two views:
/// 1. "Best options" list with Fastest / Cheapest toggle and option cards.
/// 2. "Journey steps" timeline for the selected option with a sticky footer.
class JourneySheet extends StatefulWidget {
  const JourneySheet({
    super.key,
    required this.journeys,
    required this.selected,
    required this.showingSteps,
    required this.tracking,
    required this.onSelected,
    required this.onOpenSteps,
    required this.onFollow,
    required this.onStop,
    required this.onDone,
  });

  static const initialSize = 0.52;

  final List<Journey> journeys;
  final int selected;
  final bool showingSteps;
  final TrackingState tracking;
  final ValueChanged<int> onSelected;
  final ValueChanged<int> onOpenSteps;
  final VoidCallback onFollow;
  final VoidCallback onStop;
  final VoidCallback onDone;

  @override
  State<JourneySheet> createState() => _JourneySheetState();
}

class _JourneySheetState extends State<JourneySheet> {
  JourneySortMode _sortMode = JourneySortMode.fastest;

  List<int> _sortedIndices() {
    final indices = List<int>.generate(widget.journeys.length, (i) => i);
    indices.sort((a, b) {
      final ja = widget.journeys[a];
      final jb = widget.journeys[b];
      if (_sortMode == JourneySortMode.cheapest) {
        final fa = ja.totalFare ?? double.infinity;
        final fb = jb.totalFare ?? double.infinity;
        final cmp = fa.compareTo(fb);
        if (cmp != 0) return cmp;
      }
      return ja.totalMinutes.compareTo(jb.totalMinutes);
    });
    return indices;
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return DraggableScrollableSheet(
      initialChildSize: JourneySheet.initialSize,
      minChildSize: 0.25,
      maxChildSize: 0.92,
      snap: true,
      builder: (context, scrollController) {
        return Material(
          elevation: 8,
          color: theme.colorScheme.surface,
          borderRadius: const BorderRadius.vertical(top: Radius.circular(24)),
          clipBehavior: Clip.antiAlias,
          child: Column(
            children: [
              Expanded(
                child: ListView(
                  controller: scrollController,
                  padding: EdgeInsets.only(
                    bottom: widget.showingSteps
                        ? 16
                        : MediaQuery.paddingOf(context).bottom + 20,
                  ),
                  children: widget.showingSteps
                      ? _buildStepsChildren(context)
                      : _buildOptionsChildren(context),
                ),
              ),
              if (widget.showingSteps) _buildStepsFooter(context),
            ],
          ),
        );
      },
    );
  }

  Widget _buildDragHandle(ThemeData theme) {
    return Center(
      child: Container(
        width: 40,
        height: 4,
        margin: const EdgeInsets.symmetric(vertical: 10),
        decoration: BoxDecoration(
          color: theme.colorScheme.outlineVariant,
          borderRadius: BorderRadius.circular(2),
        ),
      ),
    );
  }

  List<Widget> _buildOptionsChildren(BuildContext context) {
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;
    final sortedIndices = _sortedIndices();

    return [
      _buildDragHandle(theme),
      Padding(
        padding: const EdgeInsets.fromLTRB(16, 4, 16, 12),
        child: Text(
          l10n.bestOptionsTitle,
          style: theme.textTheme.headlineSmall?.copyWith(
            fontWeight: FontWeight.w700,
          ),
        ),
      ),
      // Fastest / Cheapest segmented bar
      Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16),
        child: Container(
          padding: const EdgeInsets.all(4),
          decoration: BoxDecoration(
            color: theme.colorScheme.surfaceContainerHighest.withValues(
              alpha: 0.55,
            ),
            borderRadius: BorderRadius.circular(14),
          ),
          child: Row(
            children: [
              Expanded(
                child: _SortTab(
                  key: const Key('sort-fastest-tab'),
                  label: l10n.sortFastest,
                  selected: _sortMode == JourneySortMode.fastest,
                  onTap: () =>
                      setState(() => _sortMode = JourneySortMode.fastest),
                ),
              ),
              Expanded(
                child: _SortTab(
                  key: const Key('sort-cheapest-tab'),
                  label: l10n.sortCheapest,
                  selected: _sortMode == JourneySortMode.cheapest,
                  onTap: () =>
                      setState(() => _sortMode = JourneySortMode.cheapest),
                ),
              ),
            ],
          ),
        ),
      ),
      const SizedBox(height: 16),
      for (var rank = 0; rank < sortedIndices.length; rank++)
        _JourneyOptionCard(
          key: Key('journey-option-card-${sortedIndices[rank]}'),
          journey: widget.journeys[sortedIndices[rank]],
          isBest: rank == 0,
          isSelected: sortedIndices[rank] == widget.selected,
          l10n: l10n,
          onTap: () => widget.onOpenSteps(sortedIndices[rank]),
        ),
    ];
  }

  List<Widget> _buildStepsChildren(BuildContext context) {
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;
    final journey = widget.journeys[widget.selected];
    final currentLeg = widget.tracking.progress?.legIndex;

    return [
      _buildDragHandle(theme),
      Padding(
        padding: const EdgeInsets.fromLTRB(16, 4, 16, 12),
        child: Text(
          l10n.journeyStepsTitle,
          style: theme.textTheme.headlineSmall?.copyWith(
            fontWeight: FontWeight.w700,
          ),
        ),
      ),
      // Start banner
      Padding(
        padding: const EdgeInsets.fromLTRB(16, 0, 16, 12),
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
          decoration: BoxDecoration(
            color: theme.colorScheme.primaryContainer.withValues(alpha: 0.45),
            borderRadius: BorderRadius.circular(14),
          ),
          child: Row(
            children: [
              Icon(
                Icons.my_location,
                size: 20,
                color: theme.colorScheme.primary,
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Text(
                  l10n.startFromOrigin,
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: theme.colorScheme.primary,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
      LiveStatusCard(
        journey: journey,
        tracking: widget.tracking,
        onFollow: widget.onFollow,
        onStop: widget.onStop,
      ),
      for (var i = 0; i < journey.legs.length; i++)
        JourneyLegTile(
          leg: journey.legs[i],
          isLast: i == journey.legs.length - 1,
          status: currentLeg == null
              ? LegStatus.upcoming
              : i < currentLeg
              ? LegStatus.done
              : i == currentLeg
              ? LegStatus.current
              : LegStatus.upcoming,
        ),
      // Arrival banner
      Padding(
        padding: const EdgeInsets.fromLTRB(16, 8, 16, 8),
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
          decoration: BoxDecoration(
            color: theme.colorScheme.secondaryContainer.withValues(alpha: 0.5),
            borderRadius: BorderRadius.circular(14),
          ),
          child: Row(
            children: [
              Icon(
                Icons.place_outlined,
                size: 20,
                color: theme.colorScheme.secondary,
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Text(
                  l10n.arrivedAtDestination,
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: theme.colorScheme.secondary,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    ];
  }

  Widget _buildStepsFooter(BuildContext context) {
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;
    final journey = widget.journeys[widget.selected];

    return Container(
      padding: EdgeInsets.fromLTRB(
        16,
        12,
        16,
        MediaQuery.paddingOf(context).bottom + 12,
      ),
      decoration: BoxDecoration(
        color: theme.colorScheme.surface,
        border: Border(
          top: BorderSide(
            color: theme.colorScheme.outlineVariant.withValues(alpha: 0.5),
          ),
        ),
      ),
      child: Row(
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  l10n.totalTimeAndFare,
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: theme.colorScheme.onSurfaceVariant,
                  ),
                ),
                const SizedBox(height: 2),
                Row(
                  children: [
                    Text(
                      formatMinutes(journey.totalMinutes, l10n),
                      style: theme.textTheme.titleLarge?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(width: 12),
                    Text(
                      journey.totalFare == null
                          ? l10n.fareUnknown
                          : formatFare(journey.totalFare!, l10n),
                      style: theme.textTheme.titleMedium?.copyWith(
                        color: theme.colorScheme.primary,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
          FilledButton(
            key: const Key('journey-done-button'),
            onPressed: widget.onDone,
            style: FilledButton.styleFrom(
              minimumSize: const Size(0, 48),
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 14),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(14),
              ),
            ),
            child: Text(l10n.journeyDone),
          ),
        ],
      ),
    );
  }
}

class _SortTab extends StatelessWidget {
  const _SortTab({
    super.key,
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

    return GestureDetector(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        padding: const EdgeInsets.symmetric(vertical: 10),
        decoration: BoxDecoration(
          color: selected ? theme.colorScheme.surface : Colors.transparent,
          borderRadius: BorderRadius.circular(11),
          boxShadow: selected
              ? const [
                  BoxShadow(
                    color: Colors.black12,
                    blurRadius: 4,
                    offset: Offset(0, 1),
                  ),
                ]
              : null,
        ),
        alignment: Alignment.center,
        child: Text(
          label,
          style: theme.textTheme.titleSmall?.copyWith(
            fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
            color: selected
                ? theme.colorScheme.onSurface
                : theme.colorScheme.onSurfaceVariant,
          ),
        ),
      ),
    );
  }
}

class _JourneyOptionCard extends StatelessWidget {
  const _JourneyOptionCard({
    super.key,
    required this.journey,
    required this.isBest,
    required this.isSelected,
    required this.l10n,
    required this.onTap,
  });

  final Journey journey;
  final bool isBest;
  final bool isSelected;
  final AppLocalizations l10n;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final rideLegs = journey.legs.whereType<RideLeg>().toList(growable: false);
    final transfers = rideLegs.length > 1 ? rideLegs.length - 1 : 0;
    final transferLabel = transfers == 0
        ? l10n.directJourney
        : l10n.transfersCount(transfers);

    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 0, 16, 12),
      child: Stack(
        clipBehavior: Clip.none,
        children: [
          Material(
            elevation: isBest ? 2 : 1,
            color: theme.colorScheme.surface,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(18),
              side: BorderSide(
                color: isBest || isSelected
                    ? theme.colorScheme.primary
                    : theme.colorScheme.outlineVariant.withValues(alpha: 0.6),
                width: isBest || isSelected ? 1.5 : 1,
              ),
            ),
            child: InkWell(
              onTap: onTap,
              borderRadius: BorderRadius.circular(18),
              child: Padding(
                padding: EdgeInsets.fromLTRB(16, isBest ? 20 : 16, 16, 16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Row(
                      children: [
                        // Vehicle icons chain
                        Expanded(
                          child: Wrap(
                            crossAxisAlignment: WrapCrossAlignment.center,
                            spacing: 6,
                            runSpacing: 6,
                            children: [
                              if (rideLegs.isEmpty)
                                CircleAvatar(
                                  radius: 18,
                                  backgroundColor:
                                      theme.colorScheme.surfaceContainerHighest,
                                  child: Icon(
                                    Icons.directions_walk,
                                    size: 18,
                                    color: theme.colorScheme.onSurfaceVariant,
                                  ),
                                )
                              else
                                for (var i = 0; i < rideLegs.length; i++) ...[
                                  if (i > 0)
                                    Icon(
                                      Icons.chevron_right,
                                      size: 18,
                                      color: theme.colorScheme.onSurfaceVariant,
                                    ),
                                  _VehicleBadge(leg: rideLegs[i]),
                                ],
                            ],
                          ),
                        ),
                        const SizedBox(width: 8),
                        // Transfer count pill
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 10,
                            vertical: 5,
                          ),
                          decoration: BoxDecoration(
                            color: theme.colorScheme.surfaceContainerHighest
                                .withValues(alpha: 0.7),
                            borderRadius: BorderRadius.circular(12),
                          ),
                          child: Text(
                            transferLabel,
                            style: theme.textTheme.labelSmall?.copyWith(
                              color: theme.colorScheme.onSurfaceVariant,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 14),
                    Row(
                      children: [
                        Icon(
                          Icons.schedule,
                          size: 18,
                          color: theme.colorScheme.primary,
                        ),
                        const SizedBox(width: 6),
                        Text(
                          formatMinutes(journey.totalMinutes, l10n),
                          style: theme.textTheme.titleMedium?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        const SizedBox(width: 18),
                        Icon(
                          Icons.account_balance_wallet_outlined,
                          size: 18,
                          color: theme.colorScheme.secondary,
                        ),
                        const SizedBox(width: 6),
                        Text(
                          journey.totalFare == null
                              ? l10n.fareUnknown
                              : formatFare(journey.totalFare!, l10n),
                          style: theme.textTheme.titleMedium?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ),
          if (isBest)
            PositionedDirectional(
              top: -11,
              start: 16,
              child: Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 12,
                  vertical: 4,
                ),
                decoration: BoxDecoration(
                  color: theme.colorScheme.primary,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Text(
                  l10n.bestBadge,
                  style: theme.textTheme.labelSmall?.copyWith(
                    color: theme.colorScheme.onPrimary,
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }
}

class _VehicleBadge extends StatelessWidget {
  const _VehicleBadge({required this.leg});

  final RideLeg leg;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final color = parseHexColor(leg.vehicle.color, theme.colorScheme.primary);

    return CircleAvatar(
      radius: 18,
      backgroundColor: color.withValues(alpha: 0.16),
      child: Icon(vehicleIconFor(leg.vehicle), size: 18, color: color),
    );
  }
}
