import 'package:anywhere_with_you/features/home/domain/entities/district.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/district_repository.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/district_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/district_picker_sheet.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_planner_card.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';

class _FakeDistrictRepository implements DistrictRepository {
  const _FakeDistrictRepository(this.districts);

  final List<District> districts;

  @override
  Future<List<District>> getDistricts() async => districts;
}

void main() {
  testWidgets('disables Find journey until both origin and destination are set', (
    tester,
  ) async {
    var searched = false;

    await tester.pumpWidget(
      MaterialApp(
        home: Scaffold(
          body: JourneyPlannerCard(
            origin: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2156, longitude: 29.9465),
              label: 'Smouha',
              source: EndpointSource.district,
            ),
            destination: null,
            activeField: ActiveEndpointField.destination,
            pickingFromMap: false,
            locatingGps: false,
            onSelectField: (_) {},
            onClearOrigin: () {},
            onClearDestination: () {},
            onSwap: () {},
            onUseGps: () {},
            onToggleMapTap: () {},
            onPickDistrict: () {},
            onSearch: () => searched = true,
          ),
        ),
      ),
    );

    expect(find.text('Smouha'), findsOneWidget);
    expect(find.text('Choose destination'), findsOneWidget);

    await tester.tap(find.byKey(const Key('find-journey-button')));
    expect(searched, isFalse);
  });

  testWidgets('shows chosen origin and destination and enables Find journey', (
    tester,
  ) async {
    var searched = false;

    await tester.pumpWidget(
      MaterialApp(
        home: Scaffold(
          body: JourneyPlannerCard(
            origin: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2156, longitude: 29.9465),
              label: 'Current location (GPS)',
              source: EndpointSource.gps,
            ),
            destination: const JourneyEndpoint(
              point: GeoPoint(latitude: 31.2345, longitude: 29.9499),
              label: 'Stanley',
              source: EndpointSource.district,
            ),
            activeField: ActiveEndpointField.destination,
            pickingFromMap: false,
            locatingGps: false,
            onSelectField: (_) {},
            onClearOrigin: () {},
            onClearDestination: () {},
            onSwap: () {},
            onUseGps: () {},
            onToggleMapTap: () {},
            onPickDistrict: () {},
            onSearch: () => searched = true,
          ),
        ),
      ),
    );

    expect(find.text('Current location (GPS)'), findsOneWidget);
    expect(find.text('Stanley'), findsOneWidget);

    await tester.tap(find.byKey(const Key('find-journey-button')));
    expect(searched, isTrue);
  });

  testWidgets('DistrictPickerSheet filters and returns chosen district', (
    tester,
  ) async {
    const districts = [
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

    District? picked;

    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          districtRepositoryProvider.overrideWithValue(
            const _FakeDistrictRepository(districts),
          ),
        ],
        child: MaterialApp(
          home: Scaffold(
            body: Builder(
              builder: (context) => ElevatedButton(
                onPressed: () async {
                  picked = await DistrictPickerSheet.show(
                    context,
                    title: 'Choose origin district',
                  );
                },
                child: const Text('Pick'),
              ),
            ),
          ),
        ),
      ),
    );

    await tester.tap(find.text('Pick'));
    await tester.pumpAndSettle();

    await tester.enterText(
      find.byKey(const Key('district-search-input')),
      'stan',
    );
    await tester.pumpAndSettle();

    expect(find.text('Stanley'), findsOneWidget);
    expect(find.text('Smouha'), findsNothing);

    await tester.tap(find.byKey(const Key('district-item-stanley')));
    await tester.pumpAndSettle();

    expect(picked?.code, 'stanley');
  });
}
