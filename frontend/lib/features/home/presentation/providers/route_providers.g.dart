// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'route_providers.dart';

// **************************************************************************
// RiverpodGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// ignore_for_file: type=lint, type=warning

@ProviderFor(routeRemoteDataSource)
final routeRemoteDataSourceProvider = RouteRemoteDataSourceProvider._();

final class RouteRemoteDataSourceProvider
    extends
        $FunctionalProvider<
          RouteRemoteDataSource,
          RouteRemoteDataSource,
          RouteRemoteDataSource
        >
    with $Provider<RouteRemoteDataSource> {
  RouteRemoteDataSourceProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'routeRemoteDataSourceProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$routeRemoteDataSourceHash();

  @$internal
  @override
  $ProviderElement<RouteRemoteDataSource> $createElement(
    $ProviderPointer pointer,
  ) => $ProviderElement(pointer);

  @override
  RouteRemoteDataSource create(Ref ref) {
    return routeRemoteDataSource(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(RouteRemoteDataSource value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<RouteRemoteDataSource>(value),
    );
  }
}

String _$routeRemoteDataSourceHash() =>
    r'6d593a40e9cc0842f4fc3216c38cd0ed56abd76d';

@ProviderFor(routeRepository)
final routeRepositoryProvider = RouteRepositoryProvider._();

final class RouteRepositoryProvider
    extends
        $FunctionalProvider<RouteRepository, RouteRepository, RouteRepository>
    with $Provider<RouteRepository> {
  RouteRepositoryProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'routeRepositoryProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$routeRepositoryHash();

  @$internal
  @override
  $ProviderElement<RouteRepository> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  RouteRepository create(Ref ref) {
    return routeRepository(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(RouteRepository value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<RouteRepository>(value),
    );
  }
}

String _$routeRepositoryHash() => r'95090c2f19f25257a96edb2b45daa229757ff696';

@ProviderFor(getRoutesInTile)
final getRoutesInTileProvider = GetRoutesInTileProvider._();

final class GetRoutesInTileProvider
    extends
        $FunctionalProvider<GetRoutesInTile, GetRoutesInTile, GetRoutesInTile>
    with $Provider<GetRoutesInTile> {
  GetRoutesInTileProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'getRoutesInTileProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$getRoutesInTileHash();

  @$internal
  @override
  $ProviderElement<GetRoutesInTile> $createElement($ProviderPointer pointer) =>
      $ProviderElement(pointer);

  @override
  GetRoutesInTile create(Ref ref) {
    return getRoutesInTile(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(GetRoutesInTile value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<GetRoutesInTile>(value),
    );
  }
}

String _$getRoutesInTileHash() => r'405e4d274c37d46a475cbba80b4a70dad666f901';

@ProviderFor(routeTile)
final routeTileProvider = RouteTileFamily._();

final class RouteTileProvider
    extends
        $FunctionalProvider<
          AsyncValue<List<RouteGeometry>>,
          List<RouteGeometry>,
          FutureOr<List<RouteGeometry>>
        >
    with
        $FutureModifier<List<RouteGeometry>>,
        $FutureProvider<List<RouteGeometry>> {
  RouteTileProvider._({
    required RouteTileFamily super.from,
    required TileCoordinate super.argument,
  }) : super(
         retry: null,
         name: r'routeTileProvider',
         isAutoDispose: true,
         dependencies: null,
         $allTransitiveDependencies: null,
       );

  @override
  String debugGetCreateSourceHash() => _$routeTileHash();

  @override
  String toString() {
    return r'routeTileProvider'
        ''
        '($argument)';
  }

  @$internal
  @override
  $FutureProviderElement<List<RouteGeometry>> $createElement(
    $ProviderPointer pointer,
  ) => $FutureProviderElement(pointer);

  @override
  FutureOr<List<RouteGeometry>> create(Ref ref) {
    final argument = this.argument as TileCoordinate;
    return routeTile(ref, argument);
  }

  @override
  bool operator ==(Object other) {
    return other is RouteTileProvider && other.argument == argument;
  }

  @override
  int get hashCode {
    return argument.hashCode;
  }
}

String _$routeTileHash() => r'a8b99523491c79097ac6c7d32491008699e9a58c';

final class RouteTileFamily extends $Family
    with
        $FunctionalFamilyOverride<
          FutureOr<List<RouteGeometry>>,
          TileCoordinate
        > {
  RouteTileFamily._()
    : super(
        retry: null,
        name: r'routeTileProvider',
        dependencies: null,
        $allTransitiveDependencies: null,
        isAutoDispose: true,
      );

  RouteTileProvider call(TileCoordinate tile) =>
      RouteTileProvider._(argument: tile, from: this);

  @override
  String toString() => r'routeTileProvider';
}

@ProviderFor(allRoutes)
final allRoutesProvider = AllRoutesProvider._();

final class AllRoutesProvider
    extends
        $FunctionalProvider<
          AsyncValue<List<RouteGeometry>>,
          List<RouteGeometry>,
          FutureOr<List<RouteGeometry>>
        >
    with
        $FutureModifier<List<RouteGeometry>>,
        $FutureProvider<List<RouteGeometry>> {
  AllRoutesProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'allRoutesProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$allRoutesHash();

  @$internal
  @override
  $FutureProviderElement<List<RouteGeometry>> $createElement(
    $ProviderPointer pointer,
  ) => $FutureProviderElement(pointer);

  @override
  FutureOr<List<RouteGeometry>> create(Ref ref) {
    return allRoutes(ref);
  }
}

String _$allRoutesHash() => r'4d8b813b5791e087f30839561906a22b42c98717';

@ProviderFor(visibleRoutes)
final visibleRoutesProvider = VisibleRoutesProvider._();

final class VisibleRoutesProvider
    extends
        $FunctionalProvider<
          List<RouteGeometry>,
          List<RouteGeometry>,
          List<RouteGeometry>
        >
    with $Provider<List<RouteGeometry>> {
  VisibleRoutesProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'visibleRoutesProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$visibleRoutesHash();

  @$internal
  @override
  $ProviderElement<List<RouteGeometry>> $createElement(
    $ProviderPointer pointer,
  ) => $ProviderElement(pointer);

  @override
  List<RouteGeometry> create(Ref ref) {
    return visibleRoutes(ref);
  }

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(List<RouteGeometry> value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<List<RouteGeometry>>(value),
    );
  }
}

String _$visibleRoutesHash() => r'a187b8d4f018e2999aa1890cd960a3b2e9d3334f';
