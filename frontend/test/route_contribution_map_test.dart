import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/themes/light_theme.dart';
import 'package:anywhere_with_you/features/admin/data/models/route_contribution.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/route_contribution_repository.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/route_contribution_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/screens/route_contribution_map_screen.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/route_geometry.dart';
import 'package:anywhere_with_you/features/home/domain/entities/tile_coordinate.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/route_repository.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/route_providers.dart';
import 'package:anywhere_with_you/features/suggestion/data/models/suggestion.dart';
import 'package:anywhere_with_you/features/suggestion/data/repository/suggestion_repository.dart';
import 'package:anywhere_with_you/features/suggestion/presentation/suggestion_view_model.dart';
import 'package:anywhere_with_you/features/suggestion/suggestion_page.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';

class _MemorySuggestionRepository implements SuggestionRepository {
  @override
  Future<SuggestionPageData> getPendingSuggestions({
    required int page,
    required int pageSize,
  }) async {
    return SuggestionPageData(
      suggestions: const [],
      pageIndex: page,
      totalPages: 0,
      totalElements: 0,
    );
  }

  @override
  Future<void> approveSuggestion(int suggestionId) async {}

  @override
  Future<void> rejectSuggestion(int suggestionId, String reason) async {}
}

class _MemoryRouteContributionRepository
    implements RouteContributionRepository {
  _MemoryRouteContributionRepository(this.contributions);

  final List<RouteContribution> contributions;

  @override
  Future<RouteContributionPageData> getPendingContributions({
    required int page,
    required int pageSize,
  }) async {
    return RouteContributionPageData(
      contributions: contributions,
      pageIndex: page,
      totalPages: contributions.isEmpty ? 0 : 1,
      totalElements: contributions.length,
    );
  }

  @override
  Future<void> applyContribution(String contributionId) async {}

  @override
  Future<void> rejectContribution(String contributionId, String reason) async {}
}

class _FakeRouteRepository implements RouteRepository {
  _FakeRouteRepository({required this.onGetAll});

  final Future<List<RouteGeometry>> Function() onGetAll;

  @override
  Future<List<RouteGeometry>> getAllRoutes() => onGetAll();

  @override
  Future<List<RouteGeometry>> getRoutesInTile(TileCoordinate tile) async =>
      const [];
}

final _sampleContribution = RouteContribution(
  id: '42',
  username: 'Mona Khaled',
  status: RouteContributionStatus.underReview,
  createdAt: DateTime(2026, 12, 15),
  titleEn: 'Stanley - Raml',
  path: const [
    GeoPoint(latitude: 31.23, longitude: 29.95),
    GeoPoint(latitude: 31.20, longitude: 29.90),
  ],
);

const _storedRoutes = [
  RouteGeometry(
    id: 1,
    points: [
      GeoPoint(latitude: 31.21, longitude: 29.91),
      GeoPoint(latitude: 31.22, longitude: 29.94),
    ],
  ),
  RouteGeometry(
    id: 2,
    points: [
      GeoPoint(latitude: 31.24, longitude: 29.96),
      GeoPoint(latitude: 31.26, longitude: 29.99),
    ],
  ),
];

void main() {
  testWidgets(
    'pressing a contribution card opens map with contributed route and stored routes in distinct colors',
    (tester) async {
      final routeRepo = _FakeRouteRepository(
        onGetAll: () async => _storedRoutes,
      );

      await tester.pumpWidget(
        ProviderScope(
          overrides: [
            storedAuthDataProvider.overrideWith(
              (ref) async => const StoredAuthData(
                username: 'admin',
                email: 'admin@awy.local',
                role: 'ADMIN',
              ),
            ),
            suggestionRepositoryProvider.overrideWithValue(
              _MemorySuggestionRepository(),
            ),
            routeContributionRepositoryProvider.overrideWithValue(
              _MemoryRouteContributionRepository([_sampleContribution]),
            ),
            routeRepositoryProvider.overrideWithValue(routeRepo),
          ],
          child: MaterialApp(
            locale: const Locale('en'),
            supportedLocales: AppLocalizations.supportedLocales,
            localizationsDelegates: AppLocalizations.localizationsDelegates,
            theme: LightTheme.theme,
            home: const SuggestionPage(),
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Stanley - Raml'), findsOneWidget);
      expect(find.text('Tap card to view on map'), findsOneWidget);

      await tester.tap(find.text('Stanley - Raml'));
      await tester.pump();
      await tester.pump(const Duration(milliseconds: 350));

      expect(find.byType(RouteContributionMapScreen), findsOneWidget);
      expect(find.byType(FlutterMap), findsOneWidget);
      expect(find.text('Contributed route'), findsOneWidget);
      expect(find.text('Stored routes'), findsOneWidget);

      final layer = tester.widget<PolylineLayer>(find.byType(PolylineLayer));
      expect(layer.polylines, hasLength(3));

      final theme = LightTheme.theme;
      final colors = theme.extension<AppThemeColors>()!;

      final storedPolylines = layer.polylines.sublist(0, 2);
      final contributedPolyline = layer.polylines.last;

      for (final polyline in storedPolylines) {
        expect(polyline.color, theme.colorScheme.primary.withValues(alpha: 0.8));
      }
      expect(contributedPolyline.color, colors.accent);
      expect(contributedPolyline.color, isNot(storedPolylines.first.color));
      expect(contributedPolyline.points, const [
        LatLng(31.23, 29.95),
        LatLng(31.20, 29.90),
      ]);
    },
  );

  testWidgets(
    'shows retry action when stored routes fail to load and message when path is missing',
    (tester) async {
      var shouldFail = true;
      final routeRepo = _FakeRouteRepository(
        onGetAll: () async {
          if (shouldFail) {
            throw const NoConnectionFailure();
          }
          return _storedRoutes;
        },
      );
      final contributionWithoutPath = RouteContribution(
        id: '99',
        username: 'Sara Ali',
        status: RouteContributionStatus.underReview,
        createdAt: DateTime(2026, 12, 16),
        titleEn: 'Empty Path Route',
      );

      await tester.pumpWidget(
        ProviderScope(
          overrides: [
            routeRepositoryProvider.overrideWithValue(routeRepo),
          ],
          child: MaterialApp(
            locale: const Locale('en'),
            supportedLocales: AppLocalizations.supportedLocales,
            localizationsDelegates: AppLocalizations.localizationsDelegates,
            theme: LightTheme.theme,
            home: RouteContributionMapScreen(
              contribution: contributionWithoutPath,
            ),
          ),
        ),
      );
      await tester.pump();
      await tester.pump(const Duration(milliseconds: 100));

      expect(find.text('Could not load stored routes.'), findsOneWidget);
      expect(
        find.text('Route path is not available for this contribution.'),
        findsOneWidget,
      );

      shouldFail = false;
      await tester.tap(find.text('Retry'));
      await tester.pump();
      await tester.pump(const Duration(milliseconds: 100));

      expect(find.text('Could not load stored routes.'), findsNothing);
      final layer = tester.widget<PolylineLayer>(find.byType(PolylineLayer));
      expect(layer.polylines, hasLength(2));
    },
  );
}
