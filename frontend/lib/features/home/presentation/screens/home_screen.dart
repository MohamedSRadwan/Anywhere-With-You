import 'dart:async';
import 'dart:math';

import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/failure_messages.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/widgets/app_svg_icon.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_bounds.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:anywhere_with_you/features/home/domain/errors/location_failure.dart';
import 'package:anywhere_with_you/features/home/presentation/location_failure_messages.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/location_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/roads_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/states/map_viewport.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/current_location_layer.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_endpoints_layer.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_planner_card.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_search_sheet.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/locate_me_button.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/map_point_confirmation_card.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/routes_layer.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_route.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:geolocator/geolocator.dart';
import 'package:go_router/go_router.dart';
import 'package:latlong2/latlong.dart';

class HomeScreen extends ConsumerStatefulWidget {
  const HomeScreen({super.key});

  @override
  ConsumerState<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends ConsumerState<HomeScreen> {
  static const _debounce = Duration(milliseconds: 300);
  static const _initialCenter = LatLng(31.206494942391885, 29.925076386251106);
  static const _initialZoom = 14.0;
  static const _locateZoom = 16.0;

  static const _alexandriaBoundary = [
    LatLng(31.3144959, 30.0873103),
    LatLng(31.590323, 30.0842845),
    LatLng(31.5276444, 29.975861),
    LatLng(31.5155923, 29.9571557),
    LatLng(31.477642, 29.9040678),
    LatLng(31.3709731, 29.7361065),
    LatLng(31.3172087, 29.6602547),
    LatLng(31.2350264, 29.4716069),
    LatLng(31.1275122, 29.5234367),
    LatLng(31.0000466, 29.5875558),
    LatLng(30.9907216, 29.5922432),
    LatLng(30.7528237, 29.6032434),
    LatLng(30.5972468, 29.6082489),
    LatLng(30.4668843, 29.6120411),
    LatLng(30.3596751, 29.6174181),
    LatLng(30.464864, 29.7254185),
    LatLng(30.5793526, 29.9906743),
    LatLng(30.6984679, 29.9352973),
    LatLng(30.7275098, 29.9618782),
    LatLng(30.8692606, 29.8688449),
    LatLng(30.895875, 29.914254),
    LatLng(31.1085236, 30.0155939),
    LatLng(31.1966713, 30.0931217),
    LatLng(31.2822838, 30.0876634),
    LatLng(31.3093235, 30.0873672),
    LatLng(31.3144959, 30.0873103),
  ];

  static final _alexandriaBounds = LatLngBounds.fromPoints(_alexandriaBoundary);

  final _controller = MapController();
  Timer? _debounceTimer;

  JourneyEndpoint? _origin;
  JourneyEndpoint? _destination;
  GeoPoint? _pendingMapPoint;
  ActiveEndpointField? _pickingFieldFromMap;
  bool _isPlannerCollapsed = false;

  @override
  void dispose() {
    _debounceTimer?.cancel();
    _controller.dispose();

    super.dispose();
  }

  void _scheduleViewportUpdate(MapCamera camera) {
    _debounceTimer?.cancel();
    _debounceTimer = Timer(_debounce, () => _updateViewport(camera));
  }

  void _updateViewport(MapCamera camera) {
    if (!mounted) {
      return;
    }

    final visible = camera.visibleBounds;
    ref
        .read(mapViewportProvider.notifier)
        .update(
          MapViewport(
            bounds: GeoBounds(
              west: visible.west,
              south: visible.south,
              east: visible.east,
              north: visible.north,
            ),
            zoom: camera.zoom,
          ),
        );
  }

  Future<void> _locateMe() async {
    final notifier = ref.read(currentLocationProvider.notifier);
    final messenger = ScaffoldMessenger.of(context);

    final l10n = AppLocalizations.of(context)!;

    try {
      final point = await notifier.locate();
      if (!mounted) {
        return;
      }

      final target = LatLng(point.latitude, point.longitude);
      if (!_alexandriaBounds.contains(target)) {
        notifier.clear();

        messenger
          ..hideCurrentSnackBar()
          ..showSnackBar(SnackBar(content: Text(l10n.locationOutsideArea)));

        return;
      }

      _controller.move(target, max(_controller.camera.zoom, _locateZoom));
    } on Failure catch (failure) {
      if (!mounted) {
        return;
      }

      _showLocationFailure(failure, l10n);
    }
  }

  void _showLocationFailure(Failure failure, AppLocalizations l10n) {
    final message = switch (failure) {
      final LocationFailure location => locationFailureMessage(location, l10n),
      _ => failureMessage(failure, l10n),
    };

    final VoidCallback? openSettings = kIsWeb
        ? null
        : switch (failure) {
            LocationServicesDisabled() => Geolocator.openLocationSettings,
            LocationPermissionDeniedForever() => Geolocator.openAppSettings,
            _ => null,
          };

    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(message),
          action: openSettings == null
              ? null
              : SnackBarAction(
                  label: l10n.openSettings,
                  onPressed: openSettings,
                ),
        ),
      );
  }

  /// SCRUM-81: Uses device GPS to obtain the rider's current location after
  /// validating that the returned coordinates lie within Alexandria.
  Future<JourneyEndpoint?> _fetchGpsEndpoint() async {
    final notifier = ref.read(currentLocationProvider.notifier);
    final messenger = ScaffoldMessenger.of(context);
    final l10n = AppLocalizations.of(context)!;

    try {
      final point = await notifier.locate();
      if (!mounted) return null;

      final target = LatLng(point.latitude, point.longitude);
      if (!_alexandriaBounds.contains(target)) {
        notifier.clear();
        messenger
          ..hideCurrentSnackBar()
          ..showSnackBar(SnackBar(content: Text(l10n.locationOutsideArea)));
        return null;
      }

      _controller.move(target, max(_controller.camera.zoom, _locateZoom));
      return JourneyEndpoint(
        point: point,
        label: l10n.currentLocationGps,
        source: EndpointSource.gps,
      );
    } on Failure catch (failure) {
      if (mounted) {
        _showLocationFailure(failure, l10n);
      }
      return null;
    }
  }

  /// SCRUM-82: Tapping anywhere on the map either populates the field being
  /// picked from the sheet, or drops a pending pin and opens the bottom
  /// "From here / To here" confirmation card.
  void _onMapTap(TapPosition _, LatLng latLng) {
    if (!_alexandriaBounds.contains(latLng)) {
      final l10n = AppLocalizations.of(context)!;
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(SnackBar(content: Text(l10n.locationOutsideArea)));
      return;
    }

    final point = GeoPoint(
      latitude: latLng.latitude,
      longitude: latLng.longitude,
    );

    final targetField = _pickingFieldFromMap;
    if (targetField != null) {
      final endpoint = _mapTapEndpoint(point);
      setState(() {
        if (targetField == ActiveEndpointField.origin) {
          _origin = endpoint;
        } else {
          _destination = endpoint;
        }
        _pickingFieldFromMap = null;
        _pendingMapPoint = null;
      });
      _openSearchSheet(
        initialActiveField: targetField == ActiveEndpointField.origin
            ? ActiveEndpointField.destination
            : ActiveEndpointField.origin,
      );
      return;
    }

    setState(() => _pendingMapPoint = point);
  }

  JourneyEndpoint _mapTapEndpoint(GeoPoint point) {
    final label =
        '${point.latitude.toStringAsFixed(4)}, ${point.longitude.toStringAsFixed(4)}';
    return JourneyEndpoint(
      point: point,
      label: label,
      source: EndpointSource.mapTap,
    );
  }

  void _confirmPendingPointAs(ActiveEndpointField field) {
    final pending = _pendingMapPoint;
    if (pending == null) return;
    final endpoint = _mapTapEndpoint(pending);
    setState(() {
      if (field == ActiveEndpointField.origin) {
        _origin = endpoint;
      } else {
        _destination = endpoint;
      }
      _pendingMapPoint = null;
    });
    if (_origin != null && _destination != null) {
      _openSearchSheet(initialActiveField: field);
    }
  }

  Future<void> _openSearchSheet({
    ActiveEndpointField? initialActiveField,
  }) async {
    final activeField =
        initialActiveField ??
        (_origin == null
            ? ActiveEndpointField.origin
            : ActiveEndpointField.destination);

    setState(() {
      _pendingMapPoint = null;
      _pickingFieldFromMap = null;
    });

    final result = await JourneySearchSheet.show(
      context,
      origin: _origin,
      destination: _destination,
      initialActiveField: activeField,
      onOriginChanged: (endpoint) => setState(() => _origin = endpoint),
      onDestinationChanged: (endpoint) =>
          setState(() => _destination = endpoint),
      onSwap: _swapEndpoints,
      onRequestGps: _fetchGpsEndpoint,
    );

    if (!mounted || result == null) return;

    switch (result) {
      case PickFromMapResult(:final field):
        setState(() => _pickingFieldFromMap = field);
      case SearchJourneyResult():
        _searchJourney();
    }
  }

  void _swapEndpoints() {
    setState(() {
      final previousOrigin = _origin;
      _origin = _destination;
      _destination = previousOrigin;
    });
  }

  /// Navigates to `/journeys` once both origin and destination are chosen.
  void _searchJourney() {
    final origin = _origin;
    final destination = _destination;
    if (origin == null || destination == null) return;

    context.push(
      journeyLocation(
        JourneyQuery(origin: origin.point, destination: destination.point),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final padding = MediaQuery.paddingOf(context);
    final l10n = AppLocalizations.of(context)!;

    return Scaffold(
      body: Stack(
        children: [
          FlutterMap(
            mapController: _controller,
            options: MapOptions(
              initialCenter: _initialCenter,
              initialZoom: _initialZoom,
              cameraConstraint: CameraConstraint.containCenter(
                bounds: _alexandriaBounds,
              ),
              minZoom: 9,
              onTap: _onMapTap,
              onMapReady: () => _updateViewport(_controller.camera),
              onPositionChanged: (camera, hasGesture) =>
                  _scheduleViewportUpdate(camera),
            ),
            children: [
              TileLayer(
                urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                userAgentPackageName: 'com.sweet_potato.anywhere_with_you',
              ),
              if (_pickingFieldFromMap == null &&
                  _pendingMapPoint == null &&
                  _origin == null &&
                  _destination == null)
                const RoutesLayer(),
              const CurrentLocationLayer(),
              JourneyEndpointsLayer(
                origin: _origin,
                destination: _destination,
                pendingPoint: _pendingMapPoint,
              ),
              PolygonLayer(
                invertedFill: Colors.black.withValues(alpha: 0.5),
                polygons: [
                  Polygon(
                    points: _alexandriaBoundary,
                    color: Colors.transparent,
                    borderStrokeWidth: 0,
                  ),
                ],
              ),
            ],
          ),
          Positioned(
            left: 16,
            right: 16,
            bottom: padding.bottom + 84,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                LocateMeButton(onPressed: _locateMe),
                const SizedBox(height: 12),
                AnimatedSwitcher(
                  duration: const Duration(milliseconds: 220),
                  switchInCurve: Curves.easeOutCubic,
                  switchOutCurve: Curves.easeInCubic,
                  child: _pendingMapPoint != null
                      ? MapPointConfirmationCard(
                          key: const ValueKey('confirm-point'),
                          point: _pendingMapPoint!,
                          onSetOrigin: () => _confirmPendingPointAs(
                            ActiveEndpointField.origin,
                          ),
                          onSetDestination: () => _confirmPendingPointAs(
                            ActiveEndpointField.destination,
                          ),
                          onDismiss: () =>
                              setState(() => _pendingMapPoint = null),
                        )
                      : _pickingFieldFromMap != null
                      ? _PickingFromMapPill(
                          key: const ValueKey('picking-pill'),
                          hint: _pickingFieldFromMap ==
                                  ActiveEndpointField.origin
                              ? l10n.tapMapToSetOrigin
                              : l10n.tapMapToSetDestination,
                          onCancel: () =>
                              setState(() => _pickingFieldFromMap = null),
                        )
                      : _isPlannerCollapsed
                      ? Align(
                          key: const ValueKey('collapsed-pill'),
                          alignment: AlignmentDirectional.centerStart,
                          child: CollapsedPlannerPill(
                            origin: _origin,
                            destination: _destination,
                            onExpand: () =>
                                setState(() => _isPlannerCollapsed = false),
                          ),
                        )
                      : JourneyPlannerCard(
                          key: const ValueKey('expanded-card'),
                          origin: _origin,
                          destination: _destination,
                          activeField: _pickingFieldFromMap,
                          onTapOrigin: () => _openSearchSheet(
                            initialActiveField: ActiveEndpointField.origin,
                          ),
                          onTapDestination: () => _openSearchSheet(
                            initialActiveField:
                                ActiveEndpointField.destination,
                          ),
                          onPickOriginFromMap: () => setState(() {
                            _pendingMapPoint = null;
                            _pickingFieldFromMap = ActiveEndpointField.origin;
                          }),
                          onPickDestinationFromMap: () => setState(() {
                            _pendingMapPoint = null;
                            _pickingFieldFromMap =
                                ActiveEndpointField.destination;
                          }),
                          onClearOrigin: () => setState(() => _origin = null),
                          onClearDestination: () =>
                              setState(() => _destination = null),
                          onSwap: _swapEndpoints,
                          onSearch: _searchJourney,
                          onHide: () =>
                              setState(() => _isPlannerCollapsed = true),
                        ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _PickingFromMapPill extends StatelessWidget {
  const _PickingFromMapPill({
    super.key,
    required this.hint,
    required this.onCancel,
  });

  final String hint;
  final VoidCallback onCancel;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final appColors = theme.extension<AppThemeColors>()!;
    final isDark = theme.brightness == Brightness.dark;

    return Material(
      color: theme.colorScheme.surface,
      elevation: isDark ? 0 : 4,
      shadowColor: Colors.black.withValues(alpha: 0.14),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(24),
        side: BorderSide(color: appColors.inputBorder, width: 1),
      ),
      child: Padding(
        padding: const EdgeInsetsDirectional.fromSTEB(14, 10, 10, 10),
        child: Row(
          children: [
            AppSvgIcon(
              'assets/icons/map_pin.svg',
              size: 18,
              color: theme.colorScheme.primary,
            ),
            const SizedBox(width: 10),
            Expanded(
              child: Text(
                hint,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: theme.textTheme.bodyMedium?.copyWith(
                  color: appColors.primaryText,
                  fontWeight: FontWeight.w500,
                ),
              ),
            ),
            IconButton(
              key: const Key('cancel-map-pick-button'),
              onPressed: onCancel,
              visualDensity: VisualDensity.compact,
              constraints: const BoxConstraints(minWidth: 32, minHeight: 32),
              padding: const EdgeInsetsDirectional.all(4),
              icon: AppSvgIcon(
                'assets/icons/close.svg',
                size: 16,
                color: appColors.secondaryText,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
