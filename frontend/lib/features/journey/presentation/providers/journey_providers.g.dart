// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'journey_providers.dart';

// **************************************************************************
// RiverpodGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// ignore_for_file: type=lint, type=warning

@ProviderFor(journeyRemoteDataSource)
final journeyRemoteDataSourceProvider = JourneyRemoteDataSourceProvider._();

final class JourneyRemoteDataSourceProvider
    extends
        $FunctionalProvider<
          JourneyRemoteDataSource,
          JourneyRemoteDataSource,
          JourneyRemoteDataSource
        >
    with $Provider<JourneyRemoteDataSource> {
  JourneyRemoteDataSourceProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'journeyRemoteDataSourceProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$journeyRemoteDataSourceHash();

  @$internal
  @override
  $ProviderElement<JourneyRemoteDataSource> $createElement(
    $ProviderPointer pointer,
  ) => $ProviderElement(pointer);

  @override
  JourneyRemoteDataSource create(Ref ref) {
    return journeyRemoteDataSource(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(JourneyRemoteDataSource value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<JourneyRemoteDataSource>(value),
    );
  }
}

String _$journeyRemoteDataSourceHash() =>
    r'72c847d5f487fd2fc6ab415992fd2ddc61a447bf';

@ProviderFor(journeyRepository)
final journeyRepositoryProvider = JourneyRepositoryProvider._();

final class JourneyRepositoryProvider
    extends
        $FunctionalProvider<
          JourneyRepository,
          JourneyRepository,
          JourneyRepository
        >
    with $Provider<JourneyRepository> {
  JourneyRepositoryProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'journeyRepositoryProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$journeyRepositoryHash();

  @$internal
  @override
  $ProviderElement<JourneyRepository> $createElement(
    $ProviderPointer pointer,
  ) => $ProviderElement(pointer);

  @override
  JourneyRepository create(Ref ref) {
    return journeyRepository(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(JourneyRepository value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<JourneyRepository>(value),
    );
  }
}

String _$journeyRepositoryHash() => r'5ca58257c36730ce199562a8c731989f1b136b42';

@ProviderFor(getJourneys)
final getJourneysProvider = GetJourneysProvider._();

final class GetJourneysProvider
    extends $FunctionalProvider<GetJourneys, GetJourneys, GetJourneys>
    with $Provider<GetJourneys> {
  GetJourneysProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'getJourneysProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$getJourneysHash();

  @$internal
  @override
  $ProviderElement<GetJourneys> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  GetJourneys create(Ref ref) {
    return getJourneys(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(GetJourneys value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<GetJourneys>(value),
    );
  }
}

String _$getJourneysHash() => r'8ebe3a63a4dbf973dcc4c43f54966239a563cf58';

@ProviderFor(locationTracker)
final locationTrackerProvider = LocationTrackerProvider._();

final class LocationTrackerProvider
    extends
        $FunctionalProvider<LocationTracker, LocationTracker, LocationTracker>
    with $Provider<LocationTracker> {
  LocationTrackerProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'locationTrackerProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$locationTrackerHash();

  @$internal
  @override
  $ProviderElement<LocationTracker> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  LocationTracker create(Ref ref) {
    return locationTracker(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(LocationTracker value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<LocationTracker>(value),
    );
  }
}

String _$locationTrackerHash() => r'52d50861b97d6377a45fafdab31544a20c6ec63d';

@ProviderFor(journeyProgressCalculator)
final journeyProgressCalculatorProvider = JourneyProgressCalculatorProvider._();

final class JourneyProgressCalculatorProvider
    extends
        $FunctionalProvider<
          JourneyProgressCalculator,
          JourneyProgressCalculator,
          JourneyProgressCalculator
        >
    with $Provider<JourneyProgressCalculator> {
  JourneyProgressCalculatorProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'journeyProgressCalculatorProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$journeyProgressCalculatorHash();

  @$internal
  @override
  $ProviderElement<JourneyProgressCalculator> $createElement(
    $ProviderPointer pointer,
  ) => $ProviderElement(pointer);

  @override
  JourneyProgressCalculator create(Ref ref) {
    return journeyProgressCalculator(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(JourneyProgressCalculator value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<JourneyProgressCalculator>(value),
    );
  }
}

String _$journeyProgressCalculatorHash() =>
    r'3b6e0f37bf5ccc53f846d8caa706762a23e9c78e';

/// The journeys between two points. Failures reach the UI as AsyncError holding
/// a Failure.

@ProviderFor(journeys)
final journeysProvider = JourneysFamily._();

/// The journeys between two points. Failures reach the UI as AsyncError holding
/// a Failure.

final class JourneysProvider
    extends
        $FunctionalProvider<
          AsyncValue<List<Journey>>,
          List<Journey>,
          FutureOr<List<Journey>>
        >
    with $FutureModifier<List<Journey>>, $FutureProvider<List<Journey>> {
  /// The journeys between two points. Failures reach the UI as AsyncError holding
  /// a Failure.
  JourneysProvider._({
    required JourneysFamily super.from,
    required JourneyQuery super.argument,
  }) : super(
         retry: null,
         name: r'journeysProvider',
         isAutoDispose: true,
         dependencies: null,
         $allTransitiveDependencies: null,
       );

  @override
  String debugGetCreateSourceHash() => _$journeysHash();

  @override
  String toString() {
    return r'journeysProvider'
        ''
        '($argument)';
  }

  @$internal
  @override
  $FutureProviderElement<List<Journey>> $createElement(
    $ProviderPointer pointer,
  ) => $FutureProviderElement(pointer);

  @override
  FutureOr<List<Journey>> create(Ref ref) {
    final argument = this.argument as JourneyQuery;
    return journeys(ref, argument);
  }

  @override
  bool operator ==(Object other) {
    return other is JourneysProvider && other.argument == argument;
  }

  @override
  int get hashCode {
    return argument.hashCode;
  }
}

String _$journeysHash() => r'efd6f8ba398064f8cfe7845b1675c704fc919164';

/// The journeys between two points. Failures reach the UI as AsyncError holding
/// a Failure.

final class JourneysFamily extends $Family
    with $FunctionalFamilyOverride<FutureOr<List<Journey>>, JourneyQuery> {
  JourneysFamily._()
    : super(
        retry: null,
        name: r'journeysProvider',
        dependencies: null,
        $allTransitiveDependencies: null,
        isAutoDispose: true,
      );

  /// The journeys between two points. Failures reach the UI as AsyncError holding
  /// a Failure.

  JourneysProvider call(JourneyQuery query) =>
      JourneysProvider._(argument: query, from: this);

  @override
  String toString() => r'journeysProvider';
}

/// Follows one journey with the device position. The screen calls [start] and
/// [stop]; leaving the screen disposes this and cancels the position stream.

@ProviderFor(JourneyTrackerNotifier)
final journeyTrackerProvider = JourneyTrackerNotifierProvider._();

/// Follows one journey with the device position. The screen calls [start] and
/// [stop]; leaving the screen disposes this and cancels the position stream.
final class JourneyTrackerNotifierProvider
    extends $NotifierProvider<JourneyTrackerNotifier, TrackingState> {
  /// Follows one journey with the device position. The screen calls [start] and
  /// [stop]; leaving the screen disposes this and cancels the position stream.
  JourneyTrackerNotifierProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'journeyTrackerProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$journeyTrackerNotifierHash();

  @$internal
  @override
  JourneyTrackerNotifier create() => JourneyTrackerNotifier();

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(TrackingState value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<TrackingState>(value),
    );
  }
}

String _$journeyTrackerNotifierHash() =>
    r'2c7a4a7ae5ec78b341c34249b35915787e8c37d5';

/// Follows one journey with the device position. The screen calls [start] and
/// [stop]; leaving the screen disposes this and cancels the position stream.

abstract class _$JourneyTrackerNotifier extends $Notifier<TrackingState> {
  TrackingState build();
  @$mustCallSuper
  @override
  WhenComplete runBuild() {
    final ref = this.ref as $Ref<TrackingState, TrackingState>;
    final element =
        ref.element
            as $ClassProviderElement<
              AnyNotifier<TrackingState, TrackingState>,
              TrackingState,
              Object?,
              Object?
            >;
    return element.handleCreate(ref, build);
  }
}
