import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

/// Top floating search bar and map-tap hint pill on [HomeScreen], matching
/// the idle map layout: a primary "Where to?" search bar above a secondary
/// "Tap on the map to place a point" pill.
class MapSearchHeader extends StatelessWidget {
  const MapSearchHeader({
    super.key,
    required this.origin,
    required this.destination,
    required this.pickingHint,
    required this.onTapSearch,
    this.onCancelPicking,
  });

  final JourneyEndpoint? origin;
  final JourneyEndpoint? destination;
  final String? pickingHint;
  final VoidCallback onTapSearch;
  final VoidCallback? onCancelPicking;

  String _searchBarLabel(AppLocalizations l10n) {
    if (origin != null && destination != null) {
      return '${origin!.label} → ${destination!.label}';
    }
    if (origin != null) {
      return '${origin!.label} → ?';
    }
    if (destination != null) {
      return '? → ${destination!.label}';
    }
    return l10n.whereTo;
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;
    final hasAnyPoint = origin != null || destination != null;

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Material(
          elevation: 3,
          borderRadius: BorderRadius.circular(28),
          color: theme.colorScheme.surface,
          child: InkWell(
            key: const Key('map-search-bar'),
            onTap: onTapSearch,
            borderRadius: BorderRadius.circular(28),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 14),
              child: Row(
                children: [
                  Icon(
                    Icons.search,
                    color: theme.colorScheme.primary,
                    size: 22,
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      _searchBarLabel(l10n),
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.titleMedium?.copyWith(
                        color: hasAnyPoint
                            ? theme.colorScheme.onSurface
                            : theme.colorScheme.onSurfaceVariant,
                        fontWeight: hasAnyPoint
                            ? FontWeight.w600
                            : FontWeight.w500,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
        const SizedBox(height: 10),
        Material(
          elevation: 2,
          borderRadius: BorderRadius.circular(24),
          color: theme.colorScheme.surface,
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
            child: Row(
              children: [
                Icon(
                  Icons.place_outlined,
                  color: theme.colorScheme.primary,
                  size: 18,
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    pickingHint ?? l10n.tapMapToPlacePoint,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: theme.colorScheme.onSurface,
                    ),
                  ),
                ),
                if (onCancelPicking != null)
                  GestureDetector(
                    key: const Key('cancel-map-pick-button'),
                    onTap: onCancelPicking,
                    child: Icon(
                      Icons.close,
                      size: 18,
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                  ),
              ],
            ),
          ),
        ),
      ],
    );
  }
}
