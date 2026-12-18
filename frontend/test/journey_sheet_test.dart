import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/journey/data/models/journey_json.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/presentation/states/tracking_state.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/journey_completed_sheet.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/journey_sheet.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';

void main() {
  testWidgets('tapping a journey option transitions cleanly to Journey steps', (
    tester,
  ) async {
    const journeys = [
      Journey(
        legs: [
          WalkLeg(
            from: GeoPoint(latitude: 31.21, longitude: 29.94),
            to: GeoPoint(latitude: 31.211, longitude: 29.941),
            minutes: 3,
          ),
          RideLeg(
            revisionId: 1,
            titleEn: 'Smouha to Mahatet Misr',
            titleAr: 'سموحة إلى محطة مصر',
            vehicle: Vehicle(
              code: 'microbus',
              nameEn: 'Microbus',
              nameAr: 'مشروع',
              color: '#2E7D32',
            ),
            board: GeoPoint(latitude: 31.211, longitude: 29.941),
            alight: GeoPoint(latitude: 31.20, longitude: 29.91),
            waitMinutes: 4,
            minutes: 18,
            fare: 6,
            geometry: [
              GeoPoint(latitude: 31.211, longitude: 29.941),
              GeoPoint(latitude: 31.20, longitude: 29.91),
            ],
          ),
        ],
        totalMinutes: 25,
        totalFare: 6,
      ),
    ];

    var showingSteps = false;
    var selected = 0;

    await tester.pumpWidget(
      MaterialApp(
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: StatefulBuilder(
          builder: (context, setState) => Scaffold(
            body: Stack(
              children: [
                JourneySheet(
                  journeys: journeys,
                  selected: selected,
                  showingSteps: showingSteps,
                  tracking: const TrackingIdle(),
                  onSelected: (i) => setState(() => selected = i),
                  onOpenSteps: (i) => setState(() {
                    selected = i;
                    showingSteps = true;
                  }),
                  onFollow: () {},
                  onStop: () {},
                  onDone: () {},
                ),
              ],
            ),
          ),
        ),
      ),
    );

    expect(find.text('Best options'), findsOneWidget);
    await tester.tap(find.byKey(const Key('journey-option-card-0')));
    await tester.pumpAndSettle();

    expect(find.text('Journey steps'), findsOneWidget);
    expect(find.byKey(const Key('journey-done-button')), findsOneWidget);

    await tester.scrollUntilVisible(
      find.byKey(const Key('gesture-image-fallback')),
      150,
      scrollable: find.byType(Scrollable).first,
    );
    expect(find.byKey(const Key('gesture-image-fallback')), findsOneWidget);
    expect(find.text('Stop sign'), findsOneWidget);
  });

  test('parseJourneys reads optional gestureImageUrl on ride legs', () {
    final parsed = parseJourneys([
      {
        'totalMinutes': 18,
        'totalFare': 6,
        'legs': [
          {
            'type': 'RIDE',
            'revisionId': 1,
            'titleEn': 'Smouha to Mahatet Misr',
            'titleAr': 'سموحة إلى محطة مصر',
            'vehicle': {
              'code': 'microbus',
              'nameEn': 'Microbus',
              'nameAr': 'مشروع',
              'color': '#2E7D32',
            },
            'board': {'lat': 31.211, 'lon': 29.941},
            'alight': {'lat': 31.20, 'lon': 29.91},
            'waitMinutes': 4,
            'minutes': 18,
            'fare': 6,
            'geometry': [
              {'lat': 31.211, 'lon': 29.941},
              {'lat': 31.20, 'lon': 29.91},
            ],
            'gestureImageUrl': 'https://example.com/sign.png',
          },
        ],
      },
    ]);

    final ride = parsed.single.legs.single as RideLeg;
    expect(ride.gestureImageUrl, 'https://example.com/sign.png');
  });

  testWidgets('JourneyCompletedSheet lets user pick feedback and confirm', (
    tester,
  ) async {
    JourneyFeedback? submitted;
    const journey = Journey(legs: [], totalMinutes: 35, totalFare: 12);

    await tester.pumpWidget(
      MaterialApp(
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        home: Scaffold(
          body: JourneyCompletedSheet(
            journey: journey,
            destinationLabel: 'Qaitbay Citadel',
            onReport: () {},
            onConfirm: (feedback) => submitted = feedback,
          ),
        ),
      ),
    );

    expect(find.text("You've arrived safely!"), findsOneWidget);
    expect(find.text('Qaitbay Citadel · 35 min'), findsOneWidget);
    expect(find.byKey(const Key('journey-report-button')), findsOneWidget);

    await tester.tap(find.byKey(const Key('journey-feedback-positive')));
    await tester.pumpAndSettle();

    await tester.tap(find.byKey(const Key('journey-completed-confirm-button')));
    await tester.pumpAndSettle();

    expect(submitted, JourneyFeedback.positive);
  });
}
