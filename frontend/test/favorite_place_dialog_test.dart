import 'package:anywhere_with_you/features/profilepage/models/favorite_place.dart';
import 'package:anywhere_with_you/features/profilepage/widgets/favorite_place_dialog.dart';
import 'package:anywhere_with_you/features/profilepage/widgets/favorite_place_map_picker.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:cupertino_ui/cupertino_ui.dart';
import 'package:flutter_localizations/flutter_localizations.dart'
    as flutter_localizations;
import 'package:flutter_map/flutter_map.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

Widget _app(Widget home) {
  return MaterialApp(
    localizationsDelegates: const [
      AppLocalizations.delegate,
      GlobalMaterialLocalizations.delegate,
      GlobalCupertinoLocalizations.delegate,
      flutter_localizations.GlobalWidgetsLocalizations.delegate,
    ],
    supportedLocales: AppLocalizations.supportedLocales,
    home: home,
  );
}

void main() {
  testWidgets('uses a map-picked location instead of manual coordinates', (
    tester,
  ) async {
    FavoritePlace? savedPlace;
    GeoPoint? requestedInitial;

    Future<GeoPoint?> picker(
      BuildContext context, {
      GeoPoint? initialLocation,
    }) async {
      requestedInitial = initialLocation;
      return const GeoPoint(latitude: 31.2, longitude: 29.9);
    }

    await tester.pumpWidget(
      _app(
        Builder(
          builder: (context) => Scaffold(
            body: TextButton(
              onPressed: () async {
                savedPlace = await FavoritePlaceDialog.show(
                  context,
                  locationPicker: picker,
                );
              },
              child: const Text('Open form'),
            ),
          ),
        ),
      ),
    );

    await tester.tap(find.text('Open form'));
    await tester.pumpAndSettle();

    // The form no longer asks for latitude/longitude by hand.
    expect(find.text('Latitude'), findsNothing);
    expect(find.text('Longitude'), findsNothing);
    expect(find.byType(TextFormField), findsOneWidget);
    expect(find.text('No location selected yet'), findsOneWidget);

    await tester.enterText(find.byType(TextFormField), 'Home');
    await tester.tap(find.text('Save'));
    await tester.pumpAndSettle();

    expect(find.text('Pick a location on the map.'), findsOneWidget);
    expect(savedPlace, isNull);

    await tester.tap(find.text('Pick on map'));
    await tester.pump();

    expect(requestedInitial, isNull);
    expect(find.text('31.200000, 29.900000'), findsOneWidget);
    expect(find.text('Change location'), findsOneWidget);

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

  testWidgets('map picker returns the pinned location', (tester) async {
    GeoPoint? picked;
    const initial = GeoPoint(latitude: 31.25, longitude: 29.95);

    await tester.pumpWidget(
      _app(
        Builder(
          builder: (context) => Scaffold(
            body: TextButton(
              onPressed: () async {
                picked = await pickFavoritePlaceLocation(
                  context,
                  initialLocation: initial,
                );
              },
              child: const Text('Open picker'),
            ),
          ),
        ),
      ),
    );

    await tester.tap(find.text('Open picker'));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 300));

    expect(find.byType(FavoritePlaceMapPicker), findsOneWidget);
    expect(find.byType(FlutterMap), findsOneWidget);
    expect(find.text('Tap the map to place the pin.'), findsOneWidget);
    expect(find.text('31.250000, 29.950000'), findsOneWidget);

    await tester.tap(find.text('Use this location'));
    await tester.pumpAndSettle();

    expect(picked, initial);
  });
}
