import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/admin/data/models/route_contribution.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/route_geometry.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/route_providers.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

/// Full-screen map previewing a pending [RouteContribution] alongside all
/// currently stored routes in distinct colors.
class RouteContributionMapScreen extends ConsumerWidget {
  const RouteContributionMapScreen({super.key, required this.contribution});

  static const _defaultCenter = LatLng(31.206494942391885, 29.925076386251106);
  static const _defaultZoom = 14.0;

  final RouteContribution contribution;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final languageCode = Localizations.localeOf(context).languageCode;
    final title = contribution.localizedTitle(languageCode);
    final displayTitle = title.isEmpty ? l10n.untitledRoute : title;

    final contributedColor = colors.accent;
    final storedColor = theme.colorScheme.primary;

    final contributionPoints = _toLatLngs(contribution.path);
    final allRoutesAsync = ref.watch(allRoutesProvider);
    final storedRoutes = allRoutesAsync.value ?? const <RouteGeometry>[];

    final polylines = <Polyline>[
      for (final route in storedRoutes)
        if (route.points.length >= 2)
          Polyline(
            points: _toLatLngs(route.points),
            color: storedColor.withValues(alpha: 0.8),
            strokeWidth: 4.5,
          ),
      if (contributionPoints.length >= 2)
        Polyline(
          points: contributionPoints,
          color: contributedColor,
          strokeWidth: 6,
          borderStrokeWidth: 2,
          borderColor: Colors.white,
        ),
    ];

    return Scaffold(
      appBar: AppBar(title: Text(displayTitle)),
      body: SafeArea(
        top: false,
        child: Stack(
          children: [
            FlutterMap(
              options: _mapOptions(contributionPoints),
              children: [
                TileLayer(
                  urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                  userAgentPackageName: 'com.sweetpotato.anywhere_with_you',
                ),
                PolylineLayer(polylines: polylines),
                if (contributionPoints.length >= 2)
                  MarkerLayer(
                    markers: [
                      Marker(
                        point: contributionPoints.first,
                        width: 20,
                        height: 20,
                        child: Container(
                          decoration: BoxDecoration(
                            color: contributedColor,
                            shape: BoxShape.circle,
                            border: Border.all(color: Colors.white, width: 3),
                            boxShadow: const [
                              BoxShadow(color: Colors.black38, blurRadius: 4),
                            ],
                          ),
                        ),
                      ),
                      Marker(
                        point: contributionPoints.last,
                        width: 40,
                        height: 40,
                        alignment: Alignment.topCenter,
                        child: Icon(
                          Icons.location_on,
                          size: 40,
                          color: contributedColor,
                        ),
                      ),
                    ],
                  ),
                RichAttributionWidget(
                  attributions: [
                    TextSourceAttribution(
                      l10n.osmContributors,
                      onTap: () => launchUrl(
                        Uri.parse('https://openstreetmap.org/copyright'),
                      ),
                    ),
                  ],
                ),
              ],
            ),
            Positioned(
              top: 16,
              left: 16,
              right: 16,
              child: _RouteLegendCard(
                contributedColor: contributedColor,
                storedColor: storedColor,
                isLoadingStored: allRoutesAsync.isLoading,
                hasStoredError: allRoutesAsync.hasError,
                onRetryStored: () => ref.invalidate(allRoutesProvider),
              ),
            ),
            Positioned(
              left: 16,
              right: 16,
              bottom: 64,
              child: _ContributionSummaryCard(
                title: displayTitle,
                username: contribution.username,
                hasPath: contributionPoints.length >= 2,
              ),
            ),
          ],
        ),
      ),
    );
  }

  static MapOptions _mapOptions(List<LatLng> contributionPoints) {
    if (contributionPoints.length >= 2) {
      final bounds = LatLngBounds.fromPoints(contributionPoints);
      if (bounds.north != bounds.south || bounds.east != bounds.west) {
        return MapOptions(
          initialCameraFit: CameraFit.bounds(
            bounds: bounds,
            padding: const EdgeInsets.fromLTRB(36, 120, 36, 140),
            maxZoom: 17,
          ),
        );
      }
      return MapOptions(
        initialCenter: contributionPoints.first,
        initialZoom: _defaultZoom,
      );
    }

    return const MapOptions(
      initialCenter: _defaultCenter,
      initialZoom: _defaultZoom,
    );
  }

  static List<LatLng> _toLatLngs(List<GeoPoint> points) => [
    for (final point in points) LatLng(point.latitude, point.longitude),
  ];
}

class _RouteLegendCard extends StatelessWidget {
  const _RouteLegendCard({
    required this.contributedColor,
    required this.storedColor,
    required this.isLoadingStored,
    required this.hasStoredError,
    required this.onRetryStored,
  });

  final Color contributedColor;
  final Color storedColor;
  final bool isLoadingStored;
  final bool hasStoredError;
  final VoidCallback onRetryStored;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;

    return Card(
      color: colors.surface,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Wrap(
              spacing: 16,
              runSpacing: 8,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                _LegendItem(
                  color: contributedColor,
                  label: l10n.contributedRouteLegend,
                ),
                Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    _LegendItem(
                      color: storedColor,
                      label: l10n.storedRoutesLegend,
                    ),
                    if (isLoadingStored) ...[
                      const SizedBox(width: 8),
                      const SizedBox.square(
                        dimension: 14,
                        child: CircularProgressIndicator(strokeWidth: 2),
                      ),
                    ],
                  ],
                ),
              ],
            ),
            if (hasStoredError) ...[
              const SizedBox(height: 6),
              Row(
                children: [
                  Expanded(
                    child: Text(
                      l10n.storedRoutesLoadFailed,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: theme.colorScheme.error,
                      ),
                    ),
                  ),
                  TextButton(
                    onPressed: onRetryStored,
                    style: TextButton.styleFrom(
                      visualDensity: VisualDensity.compact,
                      padding: const EdgeInsets.symmetric(horizontal: 8),
                    ),
                    child: Text(l10n.retry),
                  ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _LegendItem extends StatelessWidget {
  const _LegendItem({required this.color, required this.label});

  final Color color;
  final String label;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Container(
          width: 18,
          height: 5,
          decoration: BoxDecoration(
            color: color,
            borderRadius: BorderRadius.circular(999),
          ),
        ),
        const SizedBox(width: 8),
        Text(
          label,
          style: TextStyle(
            fontSize: 12,
            fontWeight: FontWeight.w600,
            color: colors.primaryText,
          ),
        ),
      ],
    );
  }
}

class _ContributionSummaryCard extends StatelessWidget {
  const _ContributionSummaryCard({
    required this.title,
    required this.username,
    required this.hasPath,
  });

  final String title;
  final String username;
  final bool hasPath;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;

    return Card(
      color: colors.surface,
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              title,
              maxLines: 2,
              overflow: TextOverflow.ellipsis,
              style: theme.textTheme.titleMedium?.copyWith(
                fontWeight: FontWeight.w700,
                color: colors.primaryText,
              ),
            ),
            const SizedBox(height: 4),
            Text(
              '${l10n.suggestionSubmitterLabel}: $username',
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(fontSize: 12, color: colors.secondaryText),
            ),
            if (!hasPath) ...[
              const SizedBox(height: 6),
              Text(
                l10n.routeGeometryUnavailable,
                style: TextStyle(fontSize: 12, color: colors.warning),
              ),
            ],
          ],
        ),
      ),
    );
  }
}
