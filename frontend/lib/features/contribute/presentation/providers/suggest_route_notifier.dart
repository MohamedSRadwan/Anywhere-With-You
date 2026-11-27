import 'dart:math' as math;

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/features/contribute/data/models/route_suggestion_draft.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/contribute_providers.dart';
import 'package:latlong2/latlong.dart';

/// Computes total polyline length in kilometers using the Haversine formula.
double calculateHaversineDistanceKm(List<LatLng> points) {
  if (points.length < 2) return 0;
  const earthRadiusKm = 6371.0;
  var totalKm = 0.0;

  for (var i = 0; i < points.length - 1; i++) {
    final a = points[i];
    final b = points[i + 1];
    final dLat = _degToRad(b.latitude - a.latitude);
    final dLon = _degToRad(b.longitude - a.longitude);
    final lat1 = _degToRad(a.latitude);
    final lat2 = _degToRad(b.latitude);

    final haversine =
        math.sin(dLat / 2) * math.sin(dLat / 2) +
        math.cos(lat1) *
            math.cos(lat2) *
            math.sin(dLon / 2) *
            math.sin(dLon / 2);
    final c = 2 * math.atan2(math.sqrt(haversine), math.sqrt(1 - haversine));
    totalKm += earthRadiusKm * c;
  }

  return totalKm;
}

double _degToRad(double degrees) => degrees * (math.pi / 180.0);

class SuggestRouteState {
  const SuggestRouteState({
    this.vehicleType = VehicleType.microbus,
    this.points = const [],
    this.distanceKm = 0,
    this.handGestureImagePath,
    this.isSubmitting = false,
  });

  final VehicleType vehicleType;
  final List<LatLng> points;
  final double distanceKm;
  final String? handGestureImagePath;
  final bool isSubmitting;

  SuggestRouteState copyWith({
    VehicleType? vehicleType,
    List<LatLng>? points,
    double? distanceKm,
    String? handGestureImagePath,
    bool clearImage = false,
    bool? isSubmitting,
  }) {
    return SuggestRouteState(
      vehicleType: vehicleType ?? this.vehicleType,
      points: points ?? this.points,
      distanceKm: distanceKm ?? this.distanceKm,
      handGestureImagePath: clearImage
          ? null
          : (handGestureImagePath ?? this.handGestureImagePath),
      isSubmitting: isSubmitting ?? this.isSubmitting,
    );
  }
}

final suggestRouteProvider =
    NotifierProvider<SuggestRouteNotifier, SuggestRouteState>(
      SuggestRouteNotifier.new,
    );

class SuggestRouteNotifier extends Notifier<SuggestRouteState> {
  @override
  SuggestRouteState build() => const SuggestRouteState();

  void setVehicleType(VehicleType type) {
    state = state.copyWith(vehicleType: type);
  }

  void addPoint(LatLng point) {
    final updated = [...state.points, point];
    state = state.copyWith(
      points: updated,
      distanceKm: calculateHaversineDistanceKm(updated),
    );
  }

  void undoLastPoint() {
    if (state.points.isEmpty) return;
    final updated = state.points.sublist(0, state.points.length - 1);
    state = state.copyWith(
      points: updated,
      distanceKm: calculateHaversineDistanceKm(updated),
    );
  }

  void reversePoints() {
    if (state.points.length < 2) return;
    final updated = state.points.reversed.toList();
    state = state.copyWith(points: updated);
  }

  void clearPoints() {
    if (state.points.isEmpty) return;
    state = state.copyWith(points: const [], distanceKm: 0);
  }

  void setHandGestureImagePath(String? path) {
    if (path == null) {
      state = state.copyWith(clearImage: true);
    } else {
      state = state.copyWith(handGestureImagePath: path);
    }
  }

  Future<bool> submit({
    required String routeName,
    required String mainRoad,
    required double fareEgp,
    String? handGestureDescription,
    String? notes,
  }) async {
    if (state.isSubmitting) return false;
    state = state.copyWith(isSubmitting: true);
    try {
      await ref
          .read(contributeRepositoryProvider)
          .submitRouteSuggestion(
            RouteSuggestionDraft(
              vehicleType: state.vehicleType,
              points: state.points,
              distanceKm: state.distanceKm,
              routeName: routeName,
              mainRoad: mainRoad,
              fareEgp: fareEgp,
              handGestureDescription: handGestureDescription,
              handGestureImagePath: state.handGestureImagePath,
              notes: notes,
            ),
          );
      await ref.read(myContributionsProvider.notifier).refreshFirstPage();
      reset();
      return true;
    } catch (_) {
      state = state.copyWith(isSubmitting: false);
      return false;
    }
  }

  void reset() {
    state = const SuggestRouteState();
  }
}
