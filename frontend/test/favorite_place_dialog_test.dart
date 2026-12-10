import 'package:anywhere_with_you/features/profilepage/models/favorite_place.dart';
import 'package:anywhere_with_you/features/profilepage/widgets/favorite_place_dialog.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:cupertino_ui/cupertino_ui.dart';
import 'package:flutter_localizations/flutter_localizations.dart'
    as flutter_localizations;
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('collects and validates latitude and longitude', (tester) async {
    FavoritePlace? savedPlace;

    await tester.pumpWidget(
      MaterialApp(
        localizationsDelegates: const [
          AppLocalizations.delegate,
          GlobalMaterialLocalizations.delegate,
          GlobalCupertinoLocalizations.delegate,
          flutter_localizations.GlobalWidgetsLocalizations.delegate,
        ],
        supportedLocales: AppLocalizations.supportedLocales,
        home: Builder(
          builder: (context) => Scaffold(
            body: TextButton(
              onPressed: () async {
                savedPlace = await FavoritePlaceDialog.show(context);
              },
              child: const Text('Open form'),
            ),
          ),
        ),
      ),
    );

    await tester.tap(find.text('Open form'));
    await tester.pumpAndSettle();

    expect(find.text('Latitude'), findsOneWidget);
    expect(find.text('Longitude'), findsOneWidget);
    final fields = find.byType(TextFormField);
    await tester.enterText(fields.at(0), 'Home');
    await tester.enterText(fields.at(1), '91');
    await tester.enterText(fields.at(2), '200');
    await tester.tap(find.text('Save'));
    await tester.pumpAndSettle();

    expect(find.text('Enter a latitude between -90 and 90.'), findsOneWidget);
    expect(
      find.text('Enter a longitude between -180 and 180.'),
      findsOneWidget,
    );

    await tester.enterText(fields.at(1), '31.2');
    await tester.enterText(fields.at(2), '29.9');
    await tester.tap(find.text('Save'));
    await tester.pumpAndSettle();

    expect(savedPlace?.name, 'Home');
    expect(savedPlace?.location.latitude, 31.2);
    expect(savedPlace?.location.longitude, 29.9);
    expect(
      savedPlace?.location,
      const GeoPoint(latitude: 31.2, longitude: 29.9),
    );
  });
}
