import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

/// Opens the map picker and returns the location the user pinned, if any.
typedef FavoritePlaceLocationPicker = Future<GeoPoint?> Function(
  BuildContext context, {
  GeoPoint? initialLocation,
});

/// Default map picker used by the favorite-place form.
Future<GeoPoint?> pickFavoritePlaceLocation(
  BuildContext context, {
  GeoPoint? initialLocation,
}) {
  return Navigator.of(context).push<GeoPoint>(
    MaterialPageRoute(
      builder: (_) => FavoritePlaceMapPicker(
        initialLocation: initialLocation,
      ),
    ),
  );
}

/// Full-screen map where the user taps to place a pin and confirms the
/// coordinates, replacing manual latitude/longitude entry.
class FavoritePlaceMapPicker extends StatefulWidget {
  const FavoritePlaceMapPicker({super.key, this.initialLocation});

  /// Center of Alexandria, used before the user picks a point.
  static const defaultCenter = LatLng(
    31.206494942391885,
    29.925076386251106,
  );

  final GeoPoint? initialLocation;

  @override
  State<FavoritePlaceMapPicker> createState() => _FavoritePlaceMapPickerState();
}

class _FavoritePlaceMapPickerState extends State<FavoritePlaceMapPicker> {
  static const _zoom = 16.0;

  late LatLng _selected;

  @override
  void initState() {
    super.initState();
    final initial = widget.initialLocation;
    _selected = initial == null
        ? FavoritePlaceMapPicker.defaultCenter
        : LatLng(initial.latitude, initial.longitude);
  }

  /// Whether the pin still sits on the suggested default center instead of a
  /// spot the user tapped.
  bool get _isDefaultLocation {
    final center = FavoritePlaceMapPicker.defaultCenter;
    return _selected.latitude == center.latitude &&
        _selected.longitude == center.longitude;
  }

  Future<void> _confirm() async {
    if (_isDefaultLocation) {
      final useSuggested = await _showSuggestedLocationDialog();
      if (!mounted || useSuggested != true) return;
    }
    if (!mounted) return;
    Navigator.of(context).pop(
      GeoPoint(
        latitude: _selected.latitude,
        longitude: _selected.longitude,
      ),
    );
  }

  /// Warns the user that the pin has not been moved from the suggested center.
  Future<bool?> _showSuggestedLocationDialog() {
    final l10n = AppLocalizations.of(context)!;
    return showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text(l10n.favoritePlaceSuggestedLocationTitle),
        content: Text(l10n.favoritePlaceSuggestedLocationMessage),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: Text(l10n.favoritePlacePickDifferentLocation),
          ),
          FilledButton(
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: Text(l10n.favoritePlaceUseSuggestedLocation),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final coordinates =
        '${_selected.latitude.toStringAsFixed(6)}, '
        '${_selected.longitude.toStringAsFixed(6)}';

    return Scaffold(
      appBar: AppBar(title: Text(l10n.favoritePlaceMapPickerTitle)),
      body: SafeArea(
        top: false,
        child: Stack(
          children: [
            FlutterMap(
              options: MapOptions(
                initialCenter: _selected,
                initialZoom: _zoom,
                onTap: (_, point) => setState(() => _selected = point),
              ),
              children: [
                TileLayer(
                  urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                  userAgentPackageName: 'com.sweet_potato.anywhere_with_you',
                ),
                MarkerLayer(
                  markers: [
                    Marker(
                      point: _selected,
                      width: 56,
                      height: 56,
                      child: Icon(
                        Icons.location_on,
                        size: 52,
                        color: theme.colorScheme.error,
                        shadows: const [
                          Shadow(color: Colors.black38, blurRadius: 6),
                        ],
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
              child: Card(
                child: Padding(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 12,
                  ),
                  child: Row(
                    children: [
                      Icon(
                        Icons.touch_app_outlined,
                        size: 20,
                        color: theme.colorScheme.primary,
                      ),
                      const SizedBox(width: 12),
                      Expanded(child: Text(l10n.favoritePlaceMapPickerHint)),
                    ],
                  ),
                ),
              ),
            ),
            Positioned(
              left: 16,
              right: 16,
              bottom: 16,
              child: Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Row(
                        children: [
                          Icon(
                            Icons.place_outlined,
                            size: 22,
                            color: theme.colorScheme.primary,
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  l10n.favoritePlaceLocation,
                                  style: theme.textTheme.bodySmall,
                                ),
                                const SizedBox(height: 2),
                                Text(
                                  coordinates,
                                  style: theme.textTheme.titleSmall?.copyWith(
                                    fontWeight: FontWeight.w600,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 14),
                      SizedBox(
                        width: double.infinity,
                        child: FilledButton.icon(
                          onPressed: _confirm,
                          icon: const Icon(Icons.check),
                          label: Text(l10n.favoritePlaceMapPickerConfirm),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
