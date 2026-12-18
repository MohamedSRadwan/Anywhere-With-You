import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:material_ui/material_ui.dart';

/// Which endpoint field (origin or destination) quick-set actions currently target.
enum ActiveEndpointField { origin, destination }

/// Floating card on [HomeScreen] for choosing origin and destination via GPS
/// (SCRUM-81), map tap (SCRUM-82), or district (SCRUM-83), previewing both
/// chosen points (SCRUM-85), and launching `/journeys`.
class JourneyPlannerCard extends StatelessWidget {
  const JourneyPlannerCard({
    super.key,
    required this.origin,
    required this.destination,
    required this.activeField,
    required this.pickingFromMap,
    required this.locatingGps,
    required this.onSelectField,
    required this.onClearOrigin,
    required this.onClearDestination,
    required this.onSwap,
    required this.onUseGps,
    required this.onToggleMapTap,
    required this.onPickDistrict,
    required this.onSearch,
  });

  final JourneyEndpoint? origin;
  final JourneyEndpoint? destination;
  final ActiveEndpointField activeField;
  final bool pickingFromMap;
  final bool locatingGps;
  final ValueChanged<ActiveEndpointField> onSelectField;
  final VoidCallback onClearOrigin;
  final VoidCallback onClearDestination;
  final VoidCallback onSwap;
  final VoidCallback onUseGps;
  final VoidCallback onToggleMapTap;
  final VoidCallback onPickDistrict;
  final VoidCallback onSearch;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final canSearch = origin != null && destination != null;
    final activeLabel = activeField == ActiveEndpointField.origin
        ? 'origin'
        : 'destination';

    return Material(
      elevation: 4,
      borderRadius: BorderRadius.circular(16),
      color: theme.colorScheme.surface,
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Expanded(
                  child: Column(
                    children: [
                      _EndpointTile(
                        key: const Key('origin-field-tile'),
                        badge: 'A',
                        badgeColor: Colors.green.shade700,
                        placeholder: 'Choose origin',
                        endpoint: origin,
                        selected: activeField == ActiveEndpointField.origin,
                        onTap: () => onSelectField(ActiveEndpointField.origin),
                        onClear: origin == null ? null : onClearOrigin,
                      ),
                      const SizedBox(height: 8),
                      _EndpointTile(
                        key: const Key('destination-field-tile'),
                        badge: 'B',
                        badgeColor: Colors.red.shade700,
                        placeholder: 'Choose destination',
                        endpoint: destination,
                        selected:
                            activeField == ActiveEndpointField.destination,
                        onTap: () =>
                            onSelectField(ActiveEndpointField.destination),
                        onClear: destination == null
                            ? null
                            : onClearDestination,
                      ),
                    ],
                  ),
                ),
                const SizedBox(width: 4),
                IconButton(
                  key: const Key('swap-endpoints-button'),
                  tooltip: 'Swap origin and destination',
                  icon: const Icon(Icons.swap_vert),
                  onPressed: (origin != null || destination != null)
                      ? onSwap
                      : null,
                ),
              ],
            ),
            const SizedBox(height: 10),
            Wrap(
              spacing: 8,
              runSpacing: 6,
              children: [
                ActionChip(
                  key: const Key('set-via-gps-chip'),
                  avatar: locatingGps
                      ? const SizedBox(
                          width: 14,
                          height: 14,
                          child: CircularProgressIndicator(strokeWidth: 2),
                        )
                      : const Icon(Icons.my_location, size: 16),
                  label: const Text('GPS'),
                  onPressed: locatingGps ? null : onUseGps,
                ),
                FilterChip(
                  key: const Key('set-via-map-chip'),
                  avatar: const Icon(Icons.touch_app_outlined, size: 16),
                  label: const Text('Tap map'),
                  selected: pickingFromMap,
                  onSelected: (_) => onToggleMapTap(),
                ),
                ActionChip(
                  key: const Key('set-via-district-chip'),
                  avatar: const Icon(Icons.location_city_outlined, size: 16),
                  label: const Text('District'),
                  onPressed: onPickDistrict,
                ),
              ],
            ),
            if (pickingFromMap) ...[
              const SizedBox(height: 6),
              Text(
                'Tap anywhere on the map to set your $activeLabel.',
                style: theme.textTheme.bodySmall?.copyWith(
                  color: theme.colorScheme.primary,
                ),
              ),
            ],
            const SizedBox(height: 10),
            FilledButton.icon(
              key: const Key('find-journey-button'),
              onPressed: canSearch ? onSearch : null,
              icon: const Icon(Icons.directions),
              label: const Text('Find journey'),
            ),
          ],
        ),
      ),
    );
  }
}

class _EndpointTile extends StatelessWidget {
  const _EndpointTile({
    super.key,
    required this.badge,
    required this.badgeColor,
    required this.placeholder,
    required this.endpoint,
    required this.selected,
    required this.onTap,
    required this.onClear,
  });

  final String badge;
  final Color badgeColor;
  final String placeholder;
  final JourneyEndpoint? endpoint;
  final bool selected;
  final VoidCallback onTap;
  final VoidCallback? onClear;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final sourceIcon = switch (endpoint?.source) {
      EndpointSource.gps => Icons.my_location,
      EndpointSource.mapTap => Icons.place_outlined,
      EndpointSource.district => Icons.location_city_outlined,
      null => null,
    };

    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(10),
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(10),
          color: selected
              ? theme.colorScheme.primaryContainer.withValues(alpha: 0.45)
              : theme.colorScheme.surfaceContainerHighest.withValues(
                  alpha: 0.4,
                ),
          border: Border.all(
            color: selected
                ? theme.colorScheme.primary
                : theme.colorScheme.outlineVariant,
            width: selected ? 1.5 : 1,
          ),
        ),
        child: Row(
          children: [
            CircleAvatar(
              radius: 11,
              backgroundColor: badgeColor,
              child: Text(
                badge,
                style: const TextStyle(
                  color: Colors.white,
                  fontSize: 12,
                  fontWeight: FontWeight.bold,
                ),
              ),
            ),
            const SizedBox(width: 8),
            if (sourceIcon != null) ...[
              Icon(
                sourceIcon,
                size: 16,
                color: theme.colorScheme.onSurfaceVariant,
              ),
              const SizedBox(width: 6),
            ],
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
            if (onClear != null)
              GestureDetector(
                onTap: onClear,
                child: Icon(
                  Icons.close,
                  size: 18,
                  color: theme.colorScheme.onSurfaceVariant,
                ),
              ),
          ],
        ),
      ),
    );
  }
}
