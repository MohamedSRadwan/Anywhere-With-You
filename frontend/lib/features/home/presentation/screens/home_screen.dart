import 'dart:async';
import 'dart:math';

import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/failure_messages.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_bounds.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:anywhere_with_you/features/home/domain/errors/location_failure.dart';
import 'package:anywhere_with_you/features/home/presentation/location_failure_messages.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/location_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/roads_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/states/map_viewport.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/current_location_layer.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/district_picker_sheet.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_endpoints_layer.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_planner_card.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/locate_me_button.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/roads_layer.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/routes_layer.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_route.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:geolocator/geolocator.dart';
import 'package:go_router/go_router.dart';
import 'package:latlong2/latlong.dart';
import 'package:url_launcher/url_launcher.dart';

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
  ActiveEndpointField _activeField = ActiveEndpointField.origin;
  bool _pickingFromMap = false;
  bool _locatingForEndpoint = false;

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

  /// Sets the currently active endpoint (origin or destination) and advances
  /// focus to the other field if it is still empty.
  void _setActiveEndpoint(JourneyEndpoint endpoint) {
    setState(() {
      if (_activeField == ActiveEndpointField.origin) {
        _origin = endpoint;
        if (_destination == null) {
          _activeField = ActiveEndpointField.destination;
        } else {
          _pickingFromMap = false;
        }
      } else {
        _destination = endpoint;
        if (_origin == null) {
          _activeField = ActiveEndpointField.origin;
        } else {
          _pickingFromMap = false;
        }
      }
    });
  }

  /// SCRUM-81: Uses device GPS to populate the active endpoint after validating
  /// that the returned coordinates lie within the Alexandria service area.
  Future<void> _useGpsForActiveField() async {
    if (_locatingForEndpoint) return;
    final notifier = ref.read(currentLocationProvider.notifier);
    final messenger = ScaffoldMessenger.of(context);
    final l10n = AppLocalizations.of(context)!;

    setState(() => _locatingForEndpoint = true);
    try {
      final point = await notifier.locate();
      if (!mounted) return;

      final target = LatLng(point.latitude, point.longitude);
      if (!_alexandriaBounds.contains(target)) {
        notifier.clear();
        messenger
          ..hideCurrentSnackBar()
          ..showSnackBar(SnackBar(content: Text(l10n.locationOutsideArea)));
        return;
      }

      _setActiveEndpoint(
        JourneyEndpoint(
          point: point,
          label: 'Current location (GPS)',
          source: EndpointSource.gps,
        ),
      );
      _controller.move(target, max(_controller.camera.zoom, _locateZoom));
    } on Failure catch (failure) {
      if (!mounted) return;
      _showLocationFailure(failure, l10n);
    } finally {
      if (mounted) {
        setState(() => _locatingForEndpoint = false);
      }
    }
  }

  /// SCRUM-82: Handles map taps when "Tap map" mode is active, setting the
  /// active endpoint to the tapped coordinates.
  void _onMapTap(TapPosition _, LatLng latLng) {
    if (!_pickingFromMap) return;
    if (!_alexandriaBounds.contains(latLng)) {
      final l10n = AppLocalizations.of(context)!;
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(SnackBar(content: Text(l10n.locationOutsideArea)));
      return;
    }

    final label =
        '${latLng.latitude.toStringAsFixed(4)}, ${latLng.longitude.toStringAsFixed(4)}';
    _setActiveEndpoint(
      JourneyEndpoint(
        point: GeoPoint(latitude: latLng.latitude, longitude: latLng.longitude),
        label: label,
        source: EndpointSource.mapTap,
      ),
    );
  }

  /// SCRUM-83: Opens [DistrictPickerSheet] and populates the active endpoint
  /// with the chosen district's name and coordinates.
  Future<void> _pickDistrictForActiveField() async {
    final title = _activeField == ActiveEndpointField.origin
        ? 'Choose origin district'
        : 'Choose destination district';
    final district = await DistrictPickerSheet.show(context, title: title);
    if (district == null || !mounted) return;

    final languageCode = Localizations.localeOf(context).languageCode;
    _setActiveEndpoint(
      JourneyEndpoint(
        point: district.point,
        label: district.localizedName(languageCode),
        source: EndpointSource.district,
      ),
    );
    _controller.move(
      LatLng(district.point.latitude, district.point.longitude),
      max(_controller.camera.zoom, _initialZoom),
    );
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
              if (!_pickingFromMap && _origin == null && _destination == null) ...[
                const RoadsLayer(),
                const RoutesLayer(),
              ],
              const CurrentLocationLayer(),
              JourneyEndpointsLayer(
                origin: _origin,
                destination: _destination,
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
            top: padding.top + 12,
            left: 12,
            right: 12,
            child: JourneyPlannerCard(
              origin: _origin,
              destination: _destination,
              activeField: _activeField,
              pickingFromMap: _pickingFromMap,
              locatingGps: _locatingForEndpoint,
              onSelectField: (field) => setState(() => _activeField = field),
              onClearOrigin: () => setState(() {
                _origin = null;
                _activeField = ActiveEndpointField.origin;
              }),
              onClearDestination: () => setState(() {
                _destination = null;
                _activeField = ActiveEndpointField.destination;
              }),
              onSwap: _swapEndpoints,
              onUseGps: _useGpsForActiveField,
              onToggleMapTap: () =>
                  setState(() => _pickingFromMap = !_pickingFromMap),
              onPickDistrict: _pickDistrictForActiveField,
              onSearch: _searchJourney,
            ),
          ),
          PositionedDirectional(
            end: 16,
            bottom: padding.bottom + 16,
            child: LocateMeButton(onPressed: _locateMe),
          ),
        ],
      ),
    );
  }
}
