import 'dart:async';

import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/features/journey/presentation/states/tracking_state.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/journey_leg_tile.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/live_status_card.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';

/// Sort mode for the "Best options" sheet.
enum JourneySortMode { fastest, cheapest }

/// The draggable panel under the map supporting two views:
/// 1. "Best options" list with filter panel, Fastest / Cheapest toggle, and option cards.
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
    this.availableVehicles = const [],
    this.selectedVehicleTypes = const {},
    this.maxFare,
    this.totalCount,
    this.isFilteringLoading = false,
    this.onToggleVehicleType,
    this.onMaxFareChanged,
    this.onClearFilters,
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
  final List<Vehicle> availableVehicles;
  final Set<String> selectedVehicleTypes;
  final double? maxFare;
  final int? totalCount;
  final bool isFilteringLoading;
  final ValueChanged<String>? onToggleVehicleType;
  final ValueChanged<double?>? onMaxFareChanged;
  final VoidCallback? onClearFilters;

  @override
  State<JourneySheet> createState() => _JourneySheetState();
}

class _JourneySheetState extends State<JourneySheet> {
  JourneySortMode _sortMode = JourneySortMode.fastest;
  bool _filtersExpanded = false;
  late final TextEditingController _maxFareController;
  Timer? _fareDebounce;

  bool get _hasActiveFilters =>
      widget.selectedVehicleTypes.isNotEmpty || widget.maxFare != null;

  @override
  void initState() {
    super.initState();
    _maxFareController = TextEditingController(
      text: _formatFareInput(widget.maxFare),
    );
  }

  @override
  void didUpdateWidget(covariant JourneySheet oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.maxFare != widget.maxFare) {
      final currentParsed = double.tryParse(_maxFareController.text.trim());
      if (currentParsed != widget.maxFare) {
        _maxFareController.text = _formatFareInput(widget.maxFare);
      }
    }
  }

  @override
  void dispose() {
    _fareDebounce?.cancel();
    _maxFareController.dispose();
    super.dispose();
  }

  String _formatFareInput(double? fare) {
    if (fare == null) return '';
    return fare == fare.roundToDouble()
        ? fare.toStringAsFixed(0)
        : fare.toString();
  }

  /// Debounces max-fare typing so each keystroke does not fire a separate request;
  /// clearing the field applies immediately.
  void _handleFareTextChanged(String raw) {
    _fareDebounce?.cancel();
    setState(() {});
    final trimmed = raw.trim();
    if (trimmed.isEmpty) {
      widget.onMaxFareChanged?.call(null);
      return;
    }
    _fareDebounce = Timer(const Duration(milliseconds: 350), () {
      final parsed = double.tryParse(trimmed);
      if (parsed != null && parsed >= 0) {
        widget.onMaxFareChanged?.call(parsed);
      }
    });
  }

  void _handleFareSubmitted(String raw) {
    _fareDebounce?.cancel();
    final trimmed = raw.trim();
    if (trimmed.isEmpty) {
      widget.onMaxFareChanged?.call(null);
      return;
    }
    final parsed = double.tryParse(trimmed);
    if (parsed != null && parsed >= 0) {
      widget.onMaxFareChanged?.call(parsed);
    }
  }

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
    final total = widget.totalCount ?? widget.journeys.length;
    final canFilter =
        widget.onToggleVehicleType != null || widget.onMaxFareChanged != null;

    return [
      _buildDragHandle(theme),
      Padding(
        padding: const EdgeInsets.fromLTRB(16, 4, 16, 12),
        child: Row(
          children: [
            Expanded(
              child: Text(
                l10n.bestOptionsTitle,
                style: theme.textTheme.headlineSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
            ),
            if (canFilter) ...[
              const SizedBox(width: 8),
              _FilterToggleButton(
                key: const Key('filter-results-button'),
                label: l10n.filterResults,
                active: _filtersExpanded || _hasActiveFilters,
                onTap: () =>
                    setState(() => _filtersExpanded = !_filtersExpanded),
              ),
            ],
          ],
        ),
      ),
      if (canFilter && _filtersExpanded) _buildFilterPanel(context),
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
      if (widget.isFilteringLoading)
        const Padding(
          padding: EdgeInsets.fromLTRB(16, 10, 16, 0),
          child: LinearProgressIndicator(minHeight: 2),
        ),
      Padding(
        padding: const EdgeInsets.fromLTRB(16, 12, 16, 12),
        child: Text(
          l10n.filterResultsCount(widget.journeys.length, total),
          style: theme.textTheme.bodySmall?.copyWith(
            color: theme.colorScheme.onSurfaceVariant,
          ),
        ),
      ),
      if (sortedIndices.isEmpty)
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 20),
          child: Column(
            children: [
              Text(
                l10n.filterNoMatchingJourneys,
                style: theme.textTheme.titleMedium?.copyWith(
                  fontWeight: FontWeight.w600,
                ),
                textAlign: TextAlign.center,
              ),
              const SizedBox(height: 6),
              Text(
                l10n.filterNoMatchingJourneysHint,
                style: theme.textTheme.bodySmall?.copyWith(
                  color: theme.colorScheme.onSurfaceVariant,
                ),
                textAlign: TextAlign.center,
              ),
              if (_hasActiveFilters && widget.onClearFilters != null) ...[
                const SizedBox(height: 14),
                FilledButton.tonal(
                  key: const Key('empty-clear-filters-button'),
                  onPressed: () {
                    _maxFareController.clear();
                    widget.onClearFilters!();
                  },
                  child: Text(l10n.filterClearAll),
                ),
              ],
            ],
          ),
        )
      else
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

  /// Collapsible inline filter panel for multi-select vehicle types and max fare.
  Widget _buildFilterPanel(BuildContext context) {
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;
    final locale = Localizations.localeOf(context);

    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 0, 16, 14),
      child: Container(
        key: const Key('journey-filter-panel'),
        padding: const EdgeInsets.all(14),
        decoration: BoxDecoration(
          color: theme.colorScheme.surfaceContainerLowest,
          borderRadius: BorderRadius.circular(18),
          border: Border.all(
            color: theme.colorScheme.outlineVariant.withValues(alpha: 0.7),
          ),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (widget.availableVehicles.isNotEmpty) ...[
              Text(
                l10n.filterVehicleTypesTitle,
                style: theme.textTheme.titleSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 4),
              Text(
                l10n.filterVehicleTypesSubtitle,
                style: theme.textTheme.bodySmall?.copyWith(
                  color: theme.colorScheme.onSurfaceVariant,
                ),
              ),
              const SizedBox(height: 12),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final vehicle in widget.availableVehicles)
                    _VehicleFilterChip(
                      key: Key('vehicle-filter-chip-${vehicle.code}'),
                      vehicle: vehicle,
                      label: vehicleName(vehicle, locale),
                      selected: widget.selectedVehicleTypes.contains(
                        vehicle.code,
                      ),
                      onTap: () =>
                          widget.onToggleVehicleType?.call(vehicle.code),
                    ),
                ],
              ),
              const SizedBox(height: 16),
            ],
            Text(
              l10n.filterMaxFareLabel,
              style: theme.textTheme.titleSmall?.copyWith(
                fontWeight: FontWeight.w700,
              ),
            ),
            const SizedBox(height: 8),
            TextField(
              key: const Key('max-fare-input'),
              controller: _maxFareController,
              keyboardType: const TextInputType.numberWithOptions(
                decimal: true,
              ),
              inputFormatters: [
                FilteringTextInputFormatter.allow(RegExp(r'^\d*\.?\d{0,2}')),
              ],
              onChanged: _handleFareTextChanged,
              onSubmitted: _handleFareSubmitted,
              decoration: InputDecoration(
                hintText: l10n.filterMaxFareHint,
                isDense: true,
                filled: true,
                fillColor: theme.colorScheme.surface,
                contentPadding: const EdgeInsets.symmetric(
                  horizontal: 14,
                  vertical: 12,
                ),
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(14),
                  borderSide: BorderSide(
                    color: theme.colorScheme.outlineVariant,
                  ),
                ),
                enabledBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(14),
                  borderSide: BorderSide(
                    color: theme.colorScheme.outlineVariant,
                  ),
                ),
                suffixIcon: _maxFareController.text.isNotEmpty
                    ? IconButton(
                        key: const Key('clear-max-fare-button'),
                        icon: const Icon(Icons.close, size: 18),
                        onPressed: () {
                          _fareDebounce?.cancel();
                          _maxFareController.clear();
                          setState(() {});
                          widget.onMaxFareChanged?.call(null);
                        },
                      )
                    : null,
              ),
            ),
            if (_hasActiveFilters && widget.onClearFilters != null) ...[
              const SizedBox(height: 8),
              Align(
                alignment: AlignmentDirectional.centerEnd,
                child: TextButton(
                  key: const Key('clear-filters-button'),
                  onPressed: () {
                    _fareDebounce?.cancel();
                    _maxFareController.clear();
                    widget.onClearFilters!();
                  },
                  child: Text(l10n.filterClearAll),
                ),
              ),
            ],
          ],
        ),
      ),
    );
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

class _FilterToggleButton extends StatelessWidget {
  const _FilterToggleButton({
    super.key,
    required this.label,
    required this.active,
    required this.onTap,
  });

  final String label;
  final bool active;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final borderColor = active
        ? theme.colorScheme.primary
        : theme.colorScheme.outlineVariant;
    final backgroundColor = active
        ? theme.colorScheme.primaryContainer.withValues(alpha: 0.45)
        : theme.colorScheme.surface;

    return Material(
      color: backgroundColor,
      shape: StadiumBorder(
        side: BorderSide(color: borderColor, width: active ? 1.4 : 1),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(
                Icons.tune,
                size: 16,
                color: active
                    ? theme.colorScheme.primary
                    : theme.colorScheme.onSurface,
              ),
              const SizedBox(width: 6),
              Text(
                label,
                style: theme.textTheme.labelLarge?.copyWith(
                  fontWeight: FontWeight.w600,
                  color: active
                      ? theme.colorScheme.primary
                      : theme.colorScheme.onSurface,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _VehicleFilterChip extends StatelessWidget {
  const _VehicleFilterChip({
    super.key,
    required this.vehicle,
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final Vehicle vehicle;
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final color = parseHexColor(vehicle.color, theme.colorScheme.primary);
    final borderColor = selected
        ? theme.colorScheme.primary
        : theme.colorScheme.outlineVariant;
    final backgroundColor = selected
        ? theme.colorScheme.primaryContainer.withValues(alpha: 0.4)
        : theme.colorScheme.surface;

    return Material(
      color: backgroundColor,
      shape: StadiumBorder(
        side: BorderSide(color: borderColor, width: selected ? 1.5 : 1),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsetsDirectional.fromSTEB(6, 6, 12, 6),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              CircleAvatar(
                radius: 14,
                backgroundColor: color.withValues(alpha: 0.16),
                child: Icon(vehicleIconFor(vehicle), size: 15, color: color),
              ),
              const SizedBox(width: 8),
              Text(
                label,
                style: theme.textTheme.labelLarge?.copyWith(
                  fontWeight: FontWeight.w600,
                  color: selected
                      ? theme.colorScheme.primary
                      : theme.colorScheme.onSurface,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
