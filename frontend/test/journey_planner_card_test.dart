import 'package:anywhere_with_you/core/themes/dark_theme.dart';
import 'package:anywhere_with_you/core/themes/light_theme.dart';
import 'package:anywhere_with_you/features/home/domain/entities/district.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/district_repository.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/district_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_planner_card.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_search_sheet.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/map_point_confirmation_card.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/map_search_header.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';

class _FakeDistrictRepository implements DistrictRepository {
  const _FakeDistrictRepository(this.districts);

  final List<District> districts;

  @override
  Future<List<District>> getDistricts() async => districts;
}

const _sampleDistricts = [
  District(
    id: 1,
    code: 'smouha',
    nameEn: 'Smouha',
    nameAr: 'سموحة',
    point: GeoPoint(latitude: 31.2156, longitude: 29.9465),
  ),
  District(
    id: 2,
    code: 'stanley',
    nameEn: 'Stanley',
    nameAr: 'ستانلي',
    point: GeoPoint(latitude: 31.2345, longitude: 29.9499),
  ),
];

void main() {
  testWidgets('MapSearchHeader shows idle prompt and summarizes chosen points', (
    tester,
  ) async {
    var tapped = false;

    await tester.pumpWidget(
      MaterialApp(
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: Scaffold(
          body: MapSearchHeader(
            origin: null,
            destination: null,
            pickingHint: null,
            onTapSearch: () => tapped = true,
          ),
        ),
      ),
    );

    expect(find.text('Where to?'), findsOneWidget);
    expect(find.text('Tap on the map to place a point'), findsOneWidget);

    await tester.tap(find.byKey(const Key('map-search-bar')));
    expect(tapped, isTrue);

    await tester.pumpWidget(
      MaterialApp(
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: Scaffold(
          body: MapSearchHeader(
            origin: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2156, longitude: 29.9465),
              label: 'Smouha',
              source: EndpointSource.district,
            ),
            destination: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2345, longitude: 29.9499),
              label: 'Stanley',
              source: EndpointSource.district,
            ),
            pickingHint: null,
            onTapSearch: () {},
          ),
        ),
      ),
    );

    expect(find.text('Smouha → Stanley'), findsOneWidget);
  });

  testWidgets('MapPointConfirmationCard invokes From here, To here, and dismiss', (
    tester,
  ) async {
    var setOrigin = false;
    var setDestination = false;
    var dismissed = false;

    await tester.pumpWidget(
      MaterialApp(
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: Scaffold(
          body: MapPointConfirmationCard(
            point: const GeoPoint(latitude: 31.2156, longitude: 29.9465),
            onSetOrigin: () => setOrigin = true,
            onSetDestination: () => setDestination = true,
            onDismiss: () => dismissed = true,
          ),
        ),
      ),
    );

    expect(find.text('Selected point'), findsOneWidget);
    expect(find.text('31.2156, 29.9465'), findsOneWidget);

    await tester.tap(find.byKey(const Key('map-point-from-here-button')));
    await tester.tap(find.byKey(const Key('map-point-to-here-button')));
    await tester.tap(find.byKey(const Key('dismiss-map-point-button')));

    expect(setOrigin, isTrue);
    expect(setDestination, isTrue);
    expect(dismissed, isTrue);
  });

  testWidgets(
    'JourneySearchSheet lets rider pick districts, use GPS, and search once both points are set',
    (tester) async {
      JourneyEndpoint? origin;
      JourneyEndpoint? destination;
      JourneySearchSheetResult? sheetResult;

      await tester.pumpWidget(
        ProviderScope(
          overrides: [
            districtRepositoryProvider.overrideWithValue(
              const _FakeDistrictRepository(_sampleDistricts),
            ),
          ],
          child: MaterialApp(
            localizationsDelegates: AppLocalizations.localizationsDelegates,
            supportedLocales: AppLocalizations.supportedLocales,
            home: Scaffold(
              body: Builder(
                builder: (context) => ElevatedButton(
                  onPressed: () async {
                    sheetResult = await JourneySearchSheet.show(
                      context,
                      origin: origin,
                      destination: destination,
                      initialActiveField: ActiveEndpointField.origin,
                      onOriginChanged: (value) => origin = value,
                      onDestinationChanged: (value) => destination = value,
                      onSwap: () {
                        final prev = origin;
                        origin = destination;
                        destination = prev;
                      },
                      onRequestGps: () async => const JourneyEndpoint(
                        point: GeoPoint(latitude: 31.21, longitude: 29.94),
                        label: 'Current location (GPS)',
                        source: EndpointSource.gps,
                      ),
                    );
                  },
                  child: const Text('Open'),
                ),
              ),
            ),
          ),
        ),
      );

      await tester.tap(find.text('Open'));
      await tester.pumpAndSettle();

      // Search is disabled before both points are chosen.
      await tester.tap(find.byKey(const Key('find-journey-button')));
      await tester.pumpAndSettle();
      expect(sheetResult, isNull);

      // Set origin via GPS.
      await tester.tap(find.byKey(const Key('set-via-gps-tile')));
      await tester.pumpAndSettle();
      expect(origin?.source, EndpointSource.gps);

      // Filter and pick Stanley as destination.
      await tester.enterText(
        find.byKey(const Key('district-search-input')),
        'stan',
      );
      await tester.pumpAndSettle();
      expect(find.text('Stanley'), findsOneWidget);
      expect(find.text('Smouha'), findsNothing);

      await tester.tap(find.byKey(const Key('district-item-stanley')));
      await tester.pumpAndSettle();
      expect(destination?.label, 'Stanley');

      // Now Search is enabled and returns SearchJourneyResult.
      await tester.tap(find.byKey(const Key('find-journey-button')));
      await tester.pumpAndSettle();
      expect(sheetResult, isA<SearchJourneyResult>());
    },
  );

  testWidgets('JourneyPlannerCard shows transit rail, pick-on-map, hide, swap, and Search CTA when ready', (
    tester,
  ) async {
    var originTapped = false;
    var destinationTapped = false;
    var pickOriginFromMap = false;
    var pickDestinationFromMap = false;
    var hidden = false;
    var expanded = false;
    var swapped = false;
    var searched = false;

    await tester.pumpWidget(
      MaterialApp(
        theme: LightTheme.theme,
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: Scaffold(
          body: JourneyPlannerCard(
            origin: null,
            destination: null,
            onTapOrigin: () => originTapped = true,
            onTapDestination: () => destinationTapped = true,
            onPickOriginFromMap: () => pickOriginFromMap = true,
            onPickDestinationFromMap: () => pickDestinationFromMap = true,
            onClearOrigin: () {},
            onClearDestination: () {},
            onSwap: () => swapped = true,
            onSearch: () => searched = true,
            onHide: () => hidden = true,
          ),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('Choose origin'), findsOneWidget);
    expect(find.text('Choose destination'), findsOneWidget);
    expect(find.byKey(const Key('find-journey-button')), findsNothing);

    await tester.tap(find.byKey(const Key('origin-field-tile')));
    await tester.tap(find.byKey(const Key('destination-field-tile')));
    await tester.tap(find.byKey(const Key('pick-origin-on-map-button')));
    await tester.tap(find.byKey(const Key('pick-destination-on-map-button')));
    await tester.tap(find.byKey(const Key('collapse-planner-button')));
    expect(originTapped, isTrue);
    expect(destinationTapped, isTrue);
    expect(pickOriginFromMap, isTrue);
    expect(pickDestinationFromMap, isTrue);
    expect(hidden, isTrue);

    await tester.pumpWidget(
      MaterialApp(
        theme: DarkTheme.theme,
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: Scaffold(
          body: JourneyPlannerCard(
            origin: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2156, longitude: 29.9465),
              label: 'Smouha',
              source: EndpointSource.district,
            ),
            destination: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2345, longitude: 29.9499),
              label: 'Stanley',
              source: EndpointSource.district,
            ),
            onTapOrigin: () {},
            onTapDestination: () {},
            onPickOriginFromMap: () {},
            onPickDestinationFromMap: () {},
            onClearOrigin: () {},
            onClearDestination: () {},
            onSwap: () => swapped = true,
            onSearch: () => searched = true,
          ),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('Smouha'), findsOneWidget);
    expect(find.text('Stanley'), findsOneWidget);
    expect(find.byKey(const Key('find-journey-button')), findsOneWidget);

    await tester.tap(find.byKey(const Key('swap-endpoints-button')));
    await tester.tap(find.byKey(const Key('find-journey-button')));
    expect(swapped, isTrue);
    expect(searched, isTrue);

    await tester.pumpWidget(
      MaterialApp(
        theme: DarkTheme.theme,
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: Scaffold(
          body: CollapsedPlannerPill(
            origin: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2156, longitude: 29.9465),
              label: 'Smouha',
              source: EndpointSource.district,
            ),
            destination: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2345, longitude: 29.9499),
              label: 'Stanley',
              source: EndpointSource.district,
            ),
            onExpand: () => expanded = true,
          ),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('Smouha → Stanley'), findsOneWidget);
    await tester.tap(find.byKey(const Key('expand-planner-pill')));
    expect(expanded, isTrue);
  });
}
