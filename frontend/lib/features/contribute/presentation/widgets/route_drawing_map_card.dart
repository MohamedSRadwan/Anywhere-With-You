import 'package:material_ui/material_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:latlong2/latlong.dart';

/// Interactive polyline map drawer with live point/km stats and Undo/Reverse/Clear.
class RouteDrawingMapCard extends StatelessWidget {
  const RouteDrawingMapCard({
    super.key,
    required this.points,
    required this.distanceKm,
    required this.routeColor,
    required this.onTapPoint,
    required this.onUndo,
    required this.onReverse,
    required this.onClear,
  });

  static const _alexandriaCenter = LatLng(31.2001, 29.9187);

  final List<LatLng> points;
  final double distanceKm;
  final Color routeColor;
  final ValueChanged<LatLng> onTapPoint;
  final VoidCallback onUndo;
  final VoidCallback onReverse;
  final VoidCallback onClear;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: BorderRadius.circular(20),
        border: Border.all(
          color: colors.inputBorder.withValues(alpha: isDark ? 0.8 : 0.6),
        ),
        boxShadow: isDark
            ? null
            : const [
                BoxShadow(
                  color: Color(0x0D000000),
                  blurRadius: 16,
                  offset: Offset(0, 4),
                ),
              ],
      ),
      child: Column(
        children: [
          SizedBox(
            height: 220,
            child: ClipRRect(
              borderRadius: BorderRadius.circular(16),
              child: Stack(
                children: [
                  FlutterMap(
                    options: MapOptions(
                      initialCenter: _alexandriaCenter,
                      initialZoom: 13.5,
                      onTap: (_, point) => onTapPoint(point),
                    ),
                    children: [
                      TileLayer(
                        urlTemplate:
                            'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                        userAgentPackageName:
                            'com.sweet_potato.anywhere_with_you',
                      ),
                      if (points.length >= 2)
                        PolylineLayer(
                          polylines: [
                            Polyline(
                              points: points,
                              color: routeColor,
                              strokeWidth: 4.5,
                            ),
                          ],
                        ),
                      if (points.isNotEmpty)
                        MarkerLayer(
                          markers: [
                            for (var i = 0; i < points.length; i++)
                              _buildPointMarker(
                                point: points[i],
                                index: i,
                                total: points.length,
                                routeColor: routeColor,
                              ),
                          ],
                        ),
                    ],
                  ),
                  PositionedDirectional(
                    bottom: 10,
                    start: 10,
                    child: Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 12,
                        vertical: 8,
                      ),
                      decoration: BoxDecoration(
                        color: colors.surface,
                        borderRadius: BorderRadius.circular(999),
                        boxShadow: const [
                          BoxShadow(
                            color: Color(0x18000000),
                            blurRadius: 8,
                            offset: Offset(0, 2),
                          ),
                        ],
                      ),
                      child: Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Icon(
                            Icons.touch_app_outlined,
                            size: 15,
                            color: colors.accent,
                          ),
                          const SizedBox(width: 6),
                          Text(
                            l10n.tapMapToAddPoint,
                            style: TextStyle(
                              fontSize: 12,
                              fontWeight: FontWeight.w600,
                              color: colors.primaryText,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 12),
          Container(
            padding: const EdgeInsets.all(14),
            decoration: BoxDecoration(
              color: colors.surfaceVariant,
              borderRadius: BorderRadius.circular(14),
              border: Border.all(color: colors.inputBorder),
            ),
            child: IntrinsicHeight(
              child: Row(
                children: [
                  Expanded(
                    child: _StatColumn(
                      icon: Icons.hub_outlined,
                      label: l10n.mapPointsLabel,
                      value: '${points.length}',
                    ),
                  ),
                  VerticalDivider(
                    color: colors.inputBorder,
                    width: 24,
                    thickness: 1,
                  ),
                  Expanded(
                    child: _StatColumn(
                      icon: Icons.straighten_outlined,
                      label: l10n.mapApproxDistanceLabel,
                      value:
                          '${distanceKm.toStringAsFixed(2)} ${l10n.unitKm}',
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 10),
          Row(
            children: [
              Expanded(
                child: _MapActionButton(
                  icon: Icons.undo_rounded,
                  label: l10n.actionUndo,
                  enabled: points.isNotEmpty,
                  onTap: onUndo,
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: _MapActionButton(
                  icon: Icons.swap_horiz_rounded,
                  label: l10n.actionReverse,
                  enabled: points.length >= 2,
                  onTap: onReverse,
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: _MapActionButton(
                  icon: Icons.delete_outline_rounded,
                  label: l10n.actionClear,
                  enabled: points.isNotEmpty,
                  isDestructive: true,
                  onTap: onClear,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Marker _buildPointMarker({
    required LatLng point,
    required int index,
    required int total,
    required Color routeColor,
  }) {
    final isEndpoint = index == 0 || index == total - 1;
    if (isEndpoint) {
      return Marker(
        point: point,
        width: 26,
        height: 26,
        child: Container(
          decoration: BoxDecoration(
            color: routeColor,
            shape: BoxShape.circle,
            border: Border.all(color: Colors.white, width: 2.5),
            boxShadow: const [
              BoxShadow(color: Color(0x33000000), blurRadius: 4),
            ],
          ),
          child: Center(
            child: Text(
              '${index + 1}',
              style: const TextStyle(
                color: Colors.white,
                fontSize: 11,
                fontWeight: FontWeight.w700,
              ),
            ),
          ),
        ),
      );
    }

    return Marker(
      point: point,
      width: 20,
      height: 20,
      child: Container(
        decoration: BoxDecoration(
          color: Colors.white,
          shape: BoxShape.circle,
          border: Border.all(color: routeColor, width: 2),
        ),
        child: Center(
          child: Text(
            '${index + 1}',
            style: TextStyle(
              color: routeColor,
              fontSize: 10,
              fontWeight: FontWeight.w700,
            ),
          ),
        ),
      ),
    );
  }
}

class _StatColumn extends StatelessWidget {
  const _StatColumn({
    required this.icon,
    required this.label,
    required this.value,
  });

  final IconData icon;
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;

    return Row(
      children: [
        Icon(icon, size: 18, color: colors.secondaryText),
        const SizedBox(width: 8),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                label,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  fontSize: 11,
                  color: colors.secondaryText,
                ),
              ),
              const SizedBox(height: 2),
              Text(
                value,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  fontSize: 14,
                  fontWeight: FontWeight.w700,
                  color: colors.primaryText,
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _MapActionButton extends StatelessWidget {
  const _MapActionButton({
    required this.icon,
    required this.label,
    required this.enabled,
    required this.onTap,
    this.isDestructive = false,
  });

  final IconData icon;
  final String label;
  final bool enabled;
  final VoidCallback onTap;
  final bool isDestructive;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final fg = isDestructive ? theme.colorScheme.error : colors.primaryText;
    final bg = isDestructive ? colors.errorContainer : colors.surfaceVariant;

    return Opacity(
      opacity: enabled ? 1.0 : 0.45,
      child: SizedBox(
        height: 42,
        child: Material(
          color: bg,
          borderRadius: BorderRadius.circular(12),
          child: InkWell(
            borderRadius: BorderRadius.circular(12),
            onTap: enabled ? onTap : null,
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 6),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Icon(icon, size: 16, color: fg),
                  const SizedBox(width: 4),
                  Flexible(
                    child: Text(
                      label,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(
                        fontSize: 12,
                        fontWeight: FontWeight.w600,
                        color: fg,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
