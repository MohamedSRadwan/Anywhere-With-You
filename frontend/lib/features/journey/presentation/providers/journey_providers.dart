import 'dart:async';

import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/journey/data/datasources/journey_remote_data_source.dart';
import 'package:anywhere_with_you/features/journey/data/repositories/journey_repository_impl.dart';
import 'package:anywhere_with_you/features/journey/data/repositories/location_tracker_impl.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/journey/domain/repositories/journey_repository.dart';
import 'package:anywhere_with_you/features/journey/domain/repositories/location_tracker.dart';
import 'package:anywhere_with_you/features/journey/domain/services/journey_progress_calculator.dart';
import 'package:anywhere_with_you/features/journey/domain/usecases/get_journeys.dart';
import 'package:anywhere_with_you/features/journey/presentation/states/tracking_state.dart';
import 'package:anywhere_with_you/features/vehicle/domain/vehicle_type.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'journey_providers.g.dart';

@riverpod
JourneyRemoteDataSource journeyRemoteDataSource(Ref ref) =>
    JourneyRemoteDataSourceImpl(ref.watch(apiClientProvider));

@riverpod
JourneyRepository journeyRepository(Ref ref) =>
    JourneyRepositoryImpl(ref.watch(journeyRemoteDataSourceProvider));

@riverpod
GetJourneys getJourneys(Ref ref) =>
    GetJourneys(ref.watch(journeyRepositoryProvider));

@riverpod
LocationTracker locationTracker(Ref ref) => const LocationTrackerImpl();

@riverpod
JourneyProgressCalculator journeyProgressCalculator(Ref ref) =>
    const JourneyProgressCalculator();

/// The journeys between two points. Failures reach the UI as AsyncError holding
/// a Failure.
@riverpod
Future<List<Journey>> journeys(Ref ref, JourneyQuery query) =>
    ref.watch(getJourneysProvider)(query);

/// Supported vehicle types returned by the backend for filtering.
final vehicleTypesProvider = FutureProvider<List<VehicleType>>(
  (ref) => ref.watch(journeyRepositoryProvider).getVehicleTypes(),
);

/// Follows one journey with the device position. The screen calls [start] and
/// [stop]; leaving the screen disposes this and cancels the position stream.
@riverpod
class JourneyTrackerNotifier extends _$JourneyTrackerNotifier {
  StreamSubscription<GeoPoint>? _subscription;
  Journey? _journey;
  int? _legIndex;

  @override
  TrackingState build() {
    ref.onDispose(() => _subscription?.cancel());

    return const TrackingIdle();
  }

  void start(Journey journey) {
    _subscription?.cancel();
    _journey = journey;
    _legIndex = null;

    state = const TrackingLocating();

    _subscription = ref
        .read(locationTrackerProvider)
        .watch()
        .listen(_onPosition, onError: _onError);
  }

  void stop() {
    _subscription?.cancel();
    _subscription = null;
    _journey = null;
    _legIndex = null;

    state = const TrackingIdle();
  }

  void _onPosition(GeoPoint position) {
    final journey = _journey;
    if (journey == null) {
      return;
    }

    final progress = ref
        .read(journeyProgressCalculatorProvider)
        .calculate(journey, position, previousLegIndex: _legIndex);

    _legIndex = progress.legIndex;

    if (progress.hasArrived) {
      _subscription?.cancel();
      _subscription = null;
      state = TrackingArrived(progress);
    } else {
      state = TrackingActive(progress);
    }
  }

  void _onError(Object error, StackTrace stackTrace) {
    _subscription?.cancel();
    _subscription = null;

    state = TrackingFailed(toLocationFailure(error, stackTrace));
  }
}
