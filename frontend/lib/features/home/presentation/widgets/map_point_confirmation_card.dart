import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/widgets/app_svg_icon.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

/// Bottom confirmation card shown when the rider taps a point on the map
/// (SCRUM-82), letting them assign it as Origin ("From here") or Destination
/// ("To here").
class MapPointConfirmationCard extends StatelessWidget {
  const MapPointConfirmationCard({
    super.key,
    required this.point,
    required this.onSetOrigin,
    required this.onSetDestination,
    required this.onDismiss,
  });

  final GeoPoint point;
  final VoidCallback onSetOrigin;
  final VoidCallback onSetDestination;
  final VoidCallback onDismiss;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final l10n = AppLocalizations.of(context)!;
    final coordsLabel =
        '${point.latitude.toStringAsFixed(4)}, ${point.longitude.toStringAsFixed(4)}';

    return Material(
      key: const Key('map-point-confirmation-card'),
      elevation: 6,
      borderRadius: BorderRadius.circular(20),
      color: theme.colorScheme.surface,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                CircleAvatar(
                  radius: 22,
                  backgroundColor: theme.colorScheme.primary.withValues(
                    alpha: theme.brightness == Brightness.dark ? 0.18 : 0.12,
                  ),
                  child: AppSvgIcon(
                    'assets/icons/map_pin.svg',
                    size: 22,
                    color: theme.colorScheme.primary,
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        l10n.selectedPoint,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        coordsLabel,
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: theme.colorScheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                  ),
                ),
                IconButton(
                  key: const Key('dismiss-map-point-button'),
                  onPressed: onDismiss,
                  icon: AppSvgIcon(
                    'assets/icons/close.svg',
                    size: 18,
                    color: theme.extension<AppThemeColors>()?.secondaryText ??
                        theme.colorScheme.onSurfaceVariant,
                  ),
                  style: IconButton.styleFrom(
                    backgroundColor: theme.colorScheme.surfaceContainerHighest
                        .withValues(alpha: 0.6),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 16),
            Row(
              children: [
                Expanded(
                  child: OutlinedButton(
                    key: const Key('map-point-from-here-button'),
                    onPressed: onSetOrigin,
                    style: OutlinedButton.styleFrom(
                      padding: const EdgeInsets.symmetric(vertical: 14),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(14),
                      ),
                    ),
                    child: Text(l10n.fromHere),
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: FilledButton(
                    key: const Key('map-point-to-here-button'),
                    onPressed: onSetDestination,
                    style: FilledButton.styleFrom(
                      padding: const EdgeInsets.symmetric(vertical: 14),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(14),
                      ),
                    ),
                    child: Text(l10n.toHere),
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
