import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/features/home/domain/entities/geo_bounds.dart';
import 'package:frontend/features/home/presentation/providers/roads_providers.dart';
import 'package:frontend/features/home/presentation/states/map_viewport.dart';
import 'package:frontend/features/home/presentation/widgets/roads_layer.dart';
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

  final _controller = MapController();
  Timer? _debounceTimer;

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

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: FlutterMap(
        mapController: _controller,
        options: MapOptions(
          initialCenter: _initialCenter,
          initialZoom: _initialZoom,
          onMapReady: () => _updateViewport(_controller.camera),
          onPositionChanged: (camera, hasGesture) =>
              _scheduleViewportUpdate(camera),
        ),
        children: [
          TileLayer(
            urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
            userAgentPackageName: 'com.sweet_potato.anywhere_with_you',
          ),
          const RoadsLayer(),
          RichAttributionWidget(
            attributions: [
              TextSourceAttribution(
                'OpenStreetMap contributors',
                onTap: () =>
                    launchUrl(Uri.parse('https://openstreetmap.org/copyright')),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
