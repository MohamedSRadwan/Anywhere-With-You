// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'roads_providers.dart';

// **************************************************************************
// RiverpodGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// ignore_for_file: type=lint, type=warning

@ProviderFor(roadRemoteDataSource)
final roadRemoteDataSourceProvider = RoadRemoteDataSourceProvider._();

final class RoadRemoteDataSourceProvider
    extends
        $FunctionalProvider<
          RoadRemoteDataSource,
          RoadRemoteDataSource,
          RoadRemoteDataSource
        >
    with $Provider<RoadRemoteDataSource> {
  RoadRemoteDataSourceProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'roadRemoteDataSourceProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$roadRemoteDataSourceHash();

  @$internal
  @override
  $ProviderElement<RoadRemoteDataSource> $createElement(
    $ProviderPointer pointer,
  ) => $ProviderElement(pointer);

  @override
  RoadRemoteDataSource create(Ref ref) {
    return roadRemoteDataSource(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(RoadRemoteDataSource value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<RoadRemoteDataSource>(value),
    );
  }
}

String _$roadRemoteDataSourceHash() =>
    r'bc5fd4c016b3c4d999269993e37ddf97499425c5';

@ProviderFor(roadRepository)
final roadRepositoryProvider = RoadRepositoryProvider._();

final class RoadRepositoryProvider
    extends $FunctionalProvider<RoadRepository, RoadRepository, RoadRepository>
    with $Provider<RoadRepository> {
  RoadRepositoryProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'roadRepositoryProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$roadRepositoryHash();

  @$internal
  @override
  $ProviderElement<RoadRepository> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  RoadRepository create(Ref ref) {
    return roadRepository(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(RoadRepository value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<RoadRepository>(value),
    );
  }
}

String _$roadRepositoryHash() => r'4ab8d406fb8a3b8f42fa4316dc83b8c05d8357a7';

@ProviderFor(getRoadsInTile)
final getRoadsInTileProvider = GetRoadsInTileProvider._();

final class GetRoadsInTileProvider
    extends $FunctionalProvider<GetRoadsInTile, GetRoadsInTile, GetRoadsInTile>
    with $Provider<GetRoadsInTile> {
  GetRoadsInTileProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'getRoadsInTileProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$getRoadsInTileHash();

  @$internal
  @override
  $ProviderElement<GetRoadsInTile> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  GetRoadsInTile create(Ref ref) {
    return getRoadsInTile(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(GetRoadsInTile value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<GetRoadsInTile>(value),
    );
  }
}

String _$getRoadsInTileHash() => r'4cffb22953acb2cb12f3e2352fca2c26f902b436';

@ProviderFor(getVisibleTiles)
final getVisibleTilesProvider = GetVisibleTilesProvider._();

final class GetVisibleTilesProvider
    extends
        $FunctionalProvider<GetVisibleTiles, GetVisibleTiles, GetVisibleTiles>
    with $Provider<GetVisibleTiles> {
  GetVisibleTilesProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'getVisibleTilesProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$getVisibleTilesHash();

  @$internal
  @override
  $ProviderElement<GetVisibleTiles> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  GetVisibleTiles create(Ref ref) {
    return getVisibleTiles(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(GetVisibleTiles value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<GetVisibleTiles>(value),
    );
  }
}

String _$getVisibleTilesHash() => r'c70ce854ad547236964427ce7e85cff4d46373d5';

@ProviderFor(MapViewportNotifier)
final mapViewportProvider = MapViewportNotifierProvider._();

final class MapViewportNotifierProvider
    extends $NotifierProvider<MapViewportNotifier, MapViewport?> {
  MapViewportNotifierProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'mapViewportProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$mapViewportNotifierHash();

  @$internal
  @override
  MapViewportNotifier create() => MapViewportNotifier();

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(MapViewport? value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<MapViewport?>(value),
    );
  }
}

String _$mapViewportNotifierHash() =>
    r'aaaf7118a03996b76a9e9a169055ba1480b76d7c';

abstract class _$MapViewportNotifier extends $Notifier<MapViewport?> {
  MapViewport? build();
  @$mustCallSuper
  @override
  WhenComplete runBuild() {
    final ref = this.ref as $Ref<MapViewport?, MapViewport?>;
    final element =
        ref.element
            as $ClassProviderElement<
              AnyNotifier<MapViewport?, MapViewport?>,
              MapViewport?,
              Object?,
              Object?
            >;
    return element.handleCreate(ref, build);
  }
}

@ProviderFor(visibleTiles)
final visibleTilesProvider = VisibleTilesProvider._();

final class VisibleTilesProvider
    extends $FunctionalProvider<VisibleTiles, VisibleTiles, VisibleTiles>
    with $Provider<VisibleTiles> {
  VisibleTilesProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'visibleTilesProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$visibleTilesHash();

  @$internal
  @override
  $ProviderElement<VisibleTiles> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  VisibleTiles create(Ref ref) {
    return visibleTiles(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(VisibleTiles value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<VisibleTiles>(value),
    );
  }
}

String _$visibleTilesHash() => r'f763de29438e875b8456f890e164ece15a53c80a';

@ProviderFor(roadTile)
final roadTileProvider = RoadTileFamily._();

final class RoadTileProvider
    extends
        $FunctionalProvider<
          AsyncValue<List<Road>>,
          List<Road>,
          FutureOr<List<Road>>
        >
    with $FutureModifier<List<Road>>, $FutureProvider<List<Road>> {
  RoadTileProvider._({
    required RoadTileFamily super.from,
    required TileCoordinate super.argument,
  }) : super(
         retry: null,
         name: r'roadTileProvider',
         isAutoDispose: true,
         dependencies: null,
         $allTransitiveDependencies: null,
       );

  @override
  String debugGetCreateSourceHash() => _$roadTileHash();

  @override
  String toString() {
    return r'roadTileProvider'
        ''
        '($argument)';
  }

  @$internal
  @override
  $FutureProviderElement<List<Road>> $createElement($ProviderPointer pointer) =>
      $FutureProviderElement(pointer);

  @override
  FutureOr<List<Road>> create(Ref ref) {
    final argument = this.argument as TileCoordinate;
    return roadTile(ref, argument);
  }

  @override
  bool operator ==(Object other) {
    return other is RoadTileProvider && other.argument == argument;
  }

  @override
  int get hashCode {
    return argument.hashCode;
  }
}

String _$roadTileHash() => r'849067bf67789aee744fba50a6e6007dff01d861';

final class RoadTileFamily extends $Family
    with $FunctionalFamilyOverride<FutureOr<List<Road>>, TileCoordinate> {
  RoadTileFamily._()
    : super(
        retry: null,
        name: r'roadTileProvider',
        dependencies: null,
        $allTransitiveDependencies: null,
        isAutoDispose: true,
      );

  RoadTileProvider call(TileCoordinate tile) =>
      RoadTileProvider._(argument: tile, from: this);

  @override
  String toString() => r'roadTileProvider';
}

@ProviderFor(visibleRoads)
final visibleRoadsProvider = VisibleRoadsProvider._();

final class VisibleRoadsProvider
    extends $FunctionalProvider<VisibleRoads, VisibleRoads, VisibleRoads>
    with $Provider<VisibleRoads> {
  VisibleRoadsProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'visibleRoadsProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$visibleRoadsHash();

  @$internal
  @override
  $ProviderElement<VisibleRoads> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  VisibleRoads create(Ref ref) {
    return visibleRoads(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(VisibleRoads value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<VisibleRoads>(value),
    );
  }
}

String _$visibleRoadsHash() => r'a463a2be3d8896aac3060a47e86e4ccd0d500275';
