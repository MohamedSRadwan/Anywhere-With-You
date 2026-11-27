import 'package:material_ui/material_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:latlong2/latlong.dart';

/// Interactive single-pin map picker with selected coordinate display card.
class TerminalPickerMapCard extends StatelessWidget {
  const TerminalPickerMapCard({
    super.key,
    required this.selectedLocation,
    required this.pinColor,
    required this.onSelectLocation,
    required this.onClearLocation,
  });

  static const _alexandriaCenter = LatLng(31.2001, 29.9187);

  final LatLng? selectedLocation;
  final Color pinColor;
  final ValueChanged<LatLng> onSelectLocation;
  final VoidCallback onClearLocation;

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
                      initialCenter: selectedLocation ?? _alexandriaCenter,
                      initialZoom: 13.5,
                      onTap: (_, point) => onSelectLocation(point),
                    ),
                    children: [
                      TileLayer(
                        urlTemplate:
                            'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                        userAgentPackageName:
                            'com.sweet_potato.anywhere_with_you',
                      ),
                      if (selectedLocation != null)
                        MarkerLayer(
                          markers: [
                            Marker(
                              point: selectedLocation!,
                              width: 40,
                              height: 40,
                              child: Container(
                                decoration: BoxDecoration(
                                  color: pinColor,
                                  shape: BoxShape.circle,
                                  border: Border.all(
                                    color: Colors.white,
                                    width: 3,
                                  ),
                                  boxShadow: const [
                                    BoxShadow(
                                      color: Color(0x33000000),
                                      blurRadius: 8,
                                    ),
                                  ],
                                ),
                                child: const Icon(
                                  Icons.location_on,
                                  color: Colors.white,
                                  size: 20,
                                ),
                              ),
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
                            Icons.location_on_outlined,
                            size: 15,
                            color: pinColor,
                          ),
                          const SizedBox(width: 6),
                          Text(
                            l10n.tapMapToPlaceTerminal,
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
            child: Row(
              children: [
                Icon(
                  Icons.location_on_outlined,
                  size: 20,
                  color: selectedLocation != null
                      ? pinColor
                      : colors.secondaryText,
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        l10n.locationLabel,
                        style: TextStyle(
                          fontSize: 12,
                          color: colors.secondaryText,
                        ),
                      ),
                      const SizedBox(height: 2),
                      Directionality(
                        textDirection: selectedLocation != null
                            ? TextDirection.ltr
                            : Directionality.of(context),
                        child: Text(
                          selectedLocation == null
                              ? l10n.locationNotSelected
                              : _formatCoordinates(selectedLocation!),
                          textAlign: TextAlign.start,
                          style: TextStyle(
                            fontSize: 14,
                            fontWeight: FontWeight.w700,
                            color: colors.primaryText,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
                if (selectedLocation != null)
                  IconButton(
                    onPressed: onClearLocation,
                    icon: Icon(
                      Icons.close,
                      size: 18,
                      color: colors.secondaryText,
                    ),
                  ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  String _formatCoordinates(LatLng loc) {
    final latHem = loc.latitude >= 0 ? 'N' : 'S';
    final lonHem = loc.longitude >= 0 ? 'E' : 'W';
    return '${loc.latitude.abs().toStringAsFixed(4)}° $latHem, '
        '${loc.longitude.abs().toStringAsFixed(4)}° $lonHem';
  }
}
