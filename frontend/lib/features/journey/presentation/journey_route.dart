import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/journey/presentation/screens/journey_screen.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

const journeyRoutePath = '/journeys';

/// The location to push for a query:
/// `context.push(journeyLocation(JourneyQuery(origin: a, destination: b)))`.
String journeyLocation(JourneyQuery query) => Uri(
  path: journeyRoutePath,
  queryParameters: {
    'originLat': '${query.origin.latitude}',
    'originLon': '${query.origin.longitude}',
    'destLat': '${query.destination.latitude}',
    'destLon': '${query.destination.longitude}',
  },
).toString();

/// Null when any coordinate is missing or not a number.
JourneyQuery? _parseQuery(Map<String, String> params) {
  double? read(String key) => double.tryParse(params[key] ?? '');

  final originLat = read('originLat');
  final originLon = read('originLon');
  final destLat = read('destLat');
  final destLon = read('destLon');

  if (originLat == null ||
      originLon == null ||
      destLat == null ||
      destLon == null) {
    return null;
  }

  return JourneyQuery(
    origin: GeoPoint(latitude: originLat, longitude: originLon),
    destination: GeoPoint(latitude: destLat, longitude: destLon),
  );
}

Widget journeyRouteBuilder(BuildContext context, GoRouterState state) {
  final query = _parseQuery(state.uri.queryParameters);

  if (query == null) {
    final l10n = AppLocalizations.of(context)!;

    return Scaffold(
      body: SafeArea(child: Center(child: Text(l10n.unexpectedFailure))),
    );
  }

  return JourneyScreen(query: query);
}
