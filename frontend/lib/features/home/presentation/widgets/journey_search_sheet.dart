import 'package:anywhere_with_you/features/home/domain/entities/district.dart';
import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/district_providers.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

/// Which endpoint field (origin or destination) is currently focused.
enum ActiveEndpointField { origin, destination }

/// Result returned when the rider closes [JourneySearchSheet] with an action.
sealed class JourneySearchSheetResult {
  const JourneySearchSheetResult();
}

/// Rider tapped "Pick from map" on either origin or destination.
class PickFromMapResult extends JourneySearchSheetResult {
  const PickFromMapResult(this.field);

  final ActiveEndpointField field;
}

/// Rider tapped "Search" with both origin and destination chosen.
class SearchJourneyResult extends JourneySearchSheetResult {
  const SearchJourneyResult();
}

/// Modal bottom sheet for choosing origin and destination via GPS (SCRUM-81),
/// map tap (SCRUM-82), or district (SCRUM-83), reviewing both chosen points
/// (SCRUM-85), and starting a journey search.
class JourneySearchSheet extends ConsumerStatefulWidget {
  const JourneySearchSheet({
    super.key,
    required this.origin,
    required this.destination,
    required this.initialActiveField,
    required this.onOriginChanged,
    required this.onDestinationChanged,
    required this.onSwap,
    required this.onRequestGps,
  });

  final JourneyEndpoint? origin;
  final JourneyEndpoint? destination;
  final ActiveEndpointField initialActiveField;
  final ValueChanged<JourneyEndpoint?> onOriginChanged;
  final ValueChanged<JourneyEndpoint?> onDestinationChanged;
  final VoidCallback onSwap;
  final Future<JourneyEndpoint?> Function() onRequestGps;

  static Future<JourneySearchSheetResult?> show(
    BuildContext context, {
    required JourneyEndpoint? origin,
    required JourneyEndpoint? destination,
    required ActiveEndpointField initialActiveField,
    required ValueChanged<JourneyEndpoint?> onOriginChanged,
    required ValueChanged<JourneyEndpoint?> onDestinationChanged,
    required VoidCallback onSwap,
    required Future<JourneyEndpoint?> Function() onRequestGps,
  }) {
    return showModalBottomSheet<JourneySearchSheetResult>(
      context: context,
      useRootNavigator: true,
      isScrollControlled: true,
      useSafeArea: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (_) => JourneySearchSheet(
        origin: origin,
        destination: destination,
        initialActiveField: initialActiveField,
        onOriginChanged: onOriginChanged,
        onDestinationChanged: onDestinationChanged,
        onSwap: onSwap,
        onRequestGps: onRequestGps,
      ),
    );
  }

  @override
  ConsumerState<JourneySearchSheet> createState() => _JourneySearchSheetState();
}

class _JourneySearchSheetState extends ConsumerState<JourneySearchSheet> {
  final _searchController = TextEditingController();
  late JourneyEndpoint? _origin = widget.origin;
  late JourneyEndpoint? _destination = widget.destination;
  late ActiveEndpointField _activeField = widget.initialActiveField;
  String _query = '';
  bool _locatingGps = false;

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  void _setActiveEndpoint(JourneyEndpoint endpoint) {
    setState(() {
      if (_activeField == ActiveEndpointField.origin) {
        _origin = endpoint;
        widget.onOriginChanged(endpoint);
        if (_destination == null) {
          _activeField = ActiveEndpointField.destination;
        }
      } else {
        _destination = endpoint;
        widget.onDestinationChanged(endpoint);
        if (_origin == null) {
          _activeField = ActiveEndpointField.origin;
        }
      }
    });
  }

  void _clearOrigin() {
    setState(() {
      _origin = null;
      _activeField = ActiveEndpointField.origin;
    });
    widget.onOriginChanged(null);
  }

  void _clearDestination() {
    setState(() {
      _destination = null;
      _activeField = ActiveEndpointField.destination;
    });
    widget.onDestinationChanged(null);
  }

  void _handleSwap() {
    setState(() {
      final prev = _origin;
      _origin = _destination;
      _destination = prev;
    });
    widget.onSwap();
  }

  Future<void> _handleUseGps() async {
    if (_locatingGps) return;
    setState(() => _locatingGps = true);
    try {
      final endpoint = await widget.onRequestGps();
      if (endpoint != null && mounted) {
        _setActiveEndpoint(endpoint);
      }
    } finally {
      if (mounted) {
        setState(() => _locatingGps = false);
      }
    }
  }

  void _handleSelectDistrict(District district, String languageCode) {
    _setActiveEndpoint(
      JourneyEndpoint(
        point: district.point,
        label: district.localizedName(languageCode),
        source: EndpointSource.district,
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;
    final languageCode = Localizations.localeOf(context).languageCode;
    final districtsAsync = ref.watch(districtsProvider);
    final canSearch = _origin != null && _destination != null;

    return DraggableScrollableSheet(
      expand: false,
      initialChildSize: 0.78,
      minChildSize: 0.5,
      maxChildSize: 0.94,
      builder: (context, scrollController) {
        return Padding(
          padding: EdgeInsets.only(
            left: 16,
            right: 16,
            top: 10,
            bottom: MediaQuery.viewInsetsOf(context).bottom + 16,
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              // Drag handle
              Center(
                child: Container(
                  width: 40,
                  height: 4,
                  decoration: BoxDecoration(
                    color: theme.colorScheme.outlineVariant,
                    borderRadius: BorderRadius.circular(2),
                  ),
                ),
              ),
              const SizedBox(height: 16),

              // Origin & Destination fields + Swap button
              Row(
                crossAxisAlignment: CrossAxisAlignment.center,
                children: [
                  Expanded(
                    child: Column(
                      children: [
                        _EndpointFieldRow(
                          key: const Key('origin-field-tile'),
                          icon: Icons.my_location,
                          iconColor: theme.colorScheme.primary,
                          placeholder: l10n.chooseOrigin,
                          mapChipLabel: l10n.pickFromMapShort,
                          endpoint: _origin,
                          selected: _activeField == ActiveEndpointField.origin,
                          onTap: () => setState(
                            () => _activeField = ActiveEndpointField.origin,
                          ),
                          onPickFromMap: () => Navigator.of(context).pop(
                            const PickFromMapResult(ActiveEndpointField.origin),
                          ),
                          onClear: _origin == null ? null : _clearOrigin,
                        ),
                        const SizedBox(height: 10),
                        _EndpointFieldRow(
                          key: const Key('destination-field-tile'),
                          icon: Icons.place_outlined,
                          iconColor: theme.colorScheme.secondary,
                          placeholder: l10n.chooseDestination,
                          mapChipLabel: l10n.pickFromMapShort,
                          endpoint: _destination,
                          selected:
                              _activeField == ActiveEndpointField.destination,
                          onTap: () => setState(
                            () =>
                                _activeField = ActiveEndpointField.destination,
                          ),
                          onPickFromMap: () => Navigator.of(context).pop(
                            const PickFromMapResult(
                              ActiveEndpointField.destination,
                            ),
                          ),
                          onClear: _destination == null
                              ? null
                              : _clearDestination,
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(width: 8),
                  IconButton(
                    key: const Key('swap-endpoints-button'),
                    tooltip: l10n.swapEndpointsTooltip,
                    onPressed: (_origin != null || _destination != null)
                        ? _handleSwap
                        : null,
                    icon: const Icon(Icons.swap_vert),
                    style: IconButton.styleFrom(
                      backgroundColor: theme.colorScheme.surfaceContainerHighest
                          .withValues(alpha: 0.6),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 14),

              // GPS quick action for the active field (SCRUM-81)
              ListTile(
                key: const Key('set-via-gps-tile'),
                contentPadding: const EdgeInsets.symmetric(horizontal: 12),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                  side: BorderSide(color: theme.colorScheme.outlineVariant),
                ),
                leading: _locatingGps
                    ? const SizedBox(
                        width: 20,
                        height: 20,
                        child: CircularProgressIndicator(strokeWidth: 2),
                      )
                    : Icon(
                        Icons.my_location,
                        color: theme.colorScheme.primary,
                      ),
                title: Text(l10n.useCurrentLocationGps),
                subtitle: Text(
                  _activeField == ActiveEndpointField.origin
                      ? l10n.setAsOrigin
                      : l10n.setAsDestination,
                ),
                onTap: _locatingGps ? null : _handleUseGps,
              ),
              const SizedBox(height: 14),

              // Districts section (SCRUM-83)
              Text(
                l10n.districtsSectionTitle,
                style: theme.textTheme.titleSmall?.copyWith(
                  color: theme.colorScheme.onSurfaceVariant,
                  fontWeight: FontWeight.w600,
                ),
              ),
              const SizedBox(height: 8),
              TextField(
                key: const Key('district-search-input'),
                controller: _searchController,
                decoration: InputDecoration(
                  prefixIcon: const Icon(Icons.search, size: 20),
                  hintText: l10n.searchDistrictsHint,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                  isDense: true,
                ),
                onChanged: (value) =>
                    setState(() => _query = value.trim().toLowerCase()),
              ),
              const SizedBox(height: 8),
              Expanded(
                child: districtsAsync.when(
                  loading: () =>
                      const Center(child: CircularProgressIndicator()),
                  error: (_, _) => Center(
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(l10n.couldNotLoadDistricts),
                        const SizedBox(height: 8),
                        FilledButton(
                          onPressed: () => ref.invalidate(districtsProvider),
                          child: Text(l10n.retry),
                        ),
                      ],
                    ),
                  ),
                  data: (districts) {
                    final filtered = _query.isEmpty
                        ? districts
                        : districts.where((d) {
                            return d.nameEn.toLowerCase().contains(_query) ||
                                d.nameAr.toLowerCase().contains(_query);
                          }).toList(growable: false);

                    if (filtered.isEmpty) {
                      return Center(
                        child: Text(l10n.noMatchingDistricts),
                      );
                    }

                    return ListView.separated(
                      controller: scrollController,
                      itemCount: filtered.length,
                      separatorBuilder: (_, _) => const Divider(height: 1),
                      itemBuilder: (context, index) {
                        final district = filtered[index];
                        return ListTile(
                          key: Key('district-item-${district.code}'),
                          contentPadding: const EdgeInsets.symmetric(
                            horizontal: 4,
                          ),
                          leading: Icon(
                            Icons.location_city_outlined,
                            color: theme.colorScheme.onSurfaceVariant,
                          ),
                          title: Text(district.localizedName(languageCode)),
                          subtitle: languageCode == 'ar'
                              ? Text(district.nameEn)
                              : Text(district.nameAr),
                          trailing: Icon(
                            Icons.chevron_right,
                            color: theme.colorScheme.onSurfaceVariant,
                          ),
                          onTap: () =>
                              _handleSelectDistrict(district, languageCode),
                        );
                      },
                    );
                  },
                ),
              ),
              const SizedBox(height: 12),

              // Bottom full-width Search button
              FilledButton.icon(
                key: const Key('find-journey-button'),
                onPressed: canSearch
                    ? () => Navigator.of(
                        context,
                      ).pop(const SearchJourneyResult())
                    : null,
                style: FilledButton.styleFrom(
                  padding: const EdgeInsets.symmetric(vertical: 14),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
                icon: const Icon(Icons.search),
                label: Text(l10n.searchButton),
              ),
            ],
          ),
        );
      },
    );
  }
}

class _EndpointFieldRow extends StatelessWidget {
  const _EndpointFieldRow({
    super.key,
    required this.icon,
    required this.iconColor,
    required this.placeholder,
    required this.mapChipLabel,
    required this.endpoint,
    required this.selected,
    required this.onTap,
    required this.onPickFromMap,
    required this.onClear,
  });

  final IconData icon;
  final Color iconColor;
  final String placeholder;
  final String mapChipLabel;
  final JourneyEndpoint? endpoint;
  final bool selected;
  final VoidCallback onTap;
  final VoidCallback onPickFromMap;
  final VoidCallback? onClear;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(14),
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(14),
          color: selected
              ? theme.colorScheme.primaryContainer.withValues(alpha: 0.25)
              : theme.colorScheme.surface,
          border: Border.all(
            color: selected
                ? theme.colorScheme.primary
                : theme.colorScheme.outlineVariant,
            width: selected ? 1.5 : 1,
          ),
        ),
        child: Row(
          children: [
            Icon(icon, size: 20, color: iconColor),
            const SizedBox(width: 10),
            Expanded(
              child: Text(
                endpoint?.label ?? placeholder,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: endpoint == null
                    ? theme.textTheme.bodyMedium?.copyWith(
                        color: theme.colorScheme.onSurfaceVariant,
                      )
                    : theme.textTheme.bodyMedium?.copyWith(
                        fontWeight: FontWeight.w500,
                      ),
              ),
            ),
            if (onClear != null) ...[
              GestureDetector(
                onTap: onClear,
                child: Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 4),
                  child: Icon(
                    Icons.close,
                    size: 16,
                    color: theme.colorScheme.onSurfaceVariant,
                  ),
                ),
              ),
            ],
            const SizedBox(width: 4),
            InkWell(
              onTap: onPickFromMap,
              borderRadius: BorderRadius.circular(16),
              child: Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 10,
                  vertical: 5,
                ),
                decoration: BoxDecoration(
                  color: theme.colorScheme.surfaceContainerHighest.withValues(
                    alpha: 0.7,
                  ),
                  borderRadius: BorderRadius.circular(16),
                ),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(
                      Icons.place_outlined,
                      size: 14,
                      color: theme.colorScheme.primary,
                    ),
                    const SizedBox(width: 4),
                    Text(
                      mapChipLabel,
                      style: theme.textTheme.labelSmall?.copyWith(
                        color: theme.colorScheme.primary,
                        fontWeight: FontWeight.w600,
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
