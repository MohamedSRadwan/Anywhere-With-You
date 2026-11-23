// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'location_providers.dart';

// **************************************************************************
// RiverpodGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// ignore_for_file: type=lint, type=warning

@ProviderFor(locationRepository)
final locationRepositoryProvider = LocationRepositoryProvider._();

final class LocationRepositoryProvider
    extends
        $FunctionalProvider<
          LocationRepository,
          LocationRepository,
          LocationRepository
        >
    with $Provider<LocationRepository> {
  LocationRepositoryProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'locationRepositoryProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$locationRepositoryHash();

  @$internal
  @override
  $ProviderElement<LocationRepository> $createElement(
    $ProviderPointer pointer,
  ) => $ProviderElement(pointer);

  @override
  LocationRepository create(Ref ref) {
    return locationRepository(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(LocationRepository value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<LocationRepository>(value),
    );
  }
}

String _$locationRepositoryHash() =>
    r'02936173da836ad7fb27b56c39751d0c25299f6e';

@ProviderFor(getCurrentLocation)
final getCurrentLocationProvider = GetCurrentLocationProvider._();

final class GetCurrentLocationProvider
    extends
        $FunctionalProvider<
          GetCurrentLocation,
          GetCurrentLocation,
          GetCurrentLocation
        >
    with $Provider<GetCurrentLocation> {
  GetCurrentLocationProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'getCurrentLocationProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$getCurrentLocationHash();

  @$internal
  @override
  $ProviderElement<GetCurrentLocation> $createElement(
    $ProviderPointer pointer,
  ) => $ProviderElement(pointer);

  @override
  GetCurrentLocation create(Ref ref) {
    return getCurrentLocation(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(GetCurrentLocation value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<GetCurrentLocation>(value),
    );
  }
}

String _$getCurrentLocationHash() =>
    r'f8e478857d752f7855c35e663ede8fff3c48f7f6';

@ProviderFor(CurrentLocationNotifier)
final currentLocationProvider = CurrentLocationNotifierProvider._();

final class CurrentLocationNotifierProvider
    extends $AsyncNotifierProvider<CurrentLocationNotifier, GeoPoint?> {
  CurrentLocationNotifierProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'currentLocationProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$currentLocationNotifierHash();

  @$internal
  @override
  CurrentLocationNotifier create() => CurrentLocationNotifier();
}

String _$currentLocationNotifierHash() =>
    r'23ca080c517ca65b98a890c9c0863f4e5f83ecbe';

abstract class _$CurrentLocationNotifier extends $AsyncNotifier<GeoPoint?> {
  FutureOr<GeoPoint?> build();
  @$mustCallSuper
  @override
  WhenComplete runBuild() {
    final ref = this.ref as $Ref<AsyncValue<GeoPoint?>, GeoPoint?>;
    final element =
        ref.element
            as $ClassProviderElement<
              AnyNotifier<AsyncValue<GeoPoint?>, GeoPoint?>,
              AsyncValue<GeoPoint?>,
              Object?,
              Object?
            >;
    return element.handleCreate(ref, build);
  }
}
