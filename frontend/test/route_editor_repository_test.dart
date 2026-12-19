import 'dart:typed_data';

import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/themes/light_theme.dart';
import 'package:anywhere_with_you/features/contribute/data/route_editor_repository.dart';
import 'package:anywhere_with_you/features/contribute/presentation/route_contribution_editor_screen.dart';
import 'package:anywhere_with_you/features/vehicle/domain/vehicle_type.dart';
import 'package:dio/dio.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:image_picker/image_picker.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

class _FakeApiClient extends ApiClient {
  _FakeApiClient() : super(Dio(), storage: AuthStorage());

  Future<Response> Function(String url, dynamic data)? onPost;

  @override
  Future<Response> post(String url, {dynamic data}) => onPost!(url, data);
}

void main() {
  setUpAll(() {
    dotenv.loadFromString(envString: 'BACKEND_API=http://localhost:8080');
  });

  test('sends control points and parses returned snapped geometry', () async {
    final api = _FakeApiClient()
      ..onPost = (url, data) async {
        expect(url, '/api/snap');
        expect(data, {
          'points': [
            {'lat': 31.2, 'lng': 29.9},
            {'lat': 31.3, 'lng': 30.0},
          ],
        });
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {
            'coordinates': [
              {'lat': 31.21, 'lon': 29.91},
              {'lat': 31.29, 'lon': 29.99},
            ],
            'pathDistance': 12000,
            'durationMinutes': 24,
            'fallback': false,
          },
        );
      };

    final result = await RouteEditorRepository(api)
        .snap([const LatLng(31.2, 29.9), const LatLng(31.3, 30.0)]);

    expect(result.points, [
      const LatLng(31.21, 29.91),
      const LatLng(31.29, 29.99),
    ]);
    expect(result.distanceMeters, 12000);
    expect(result.durationMinutes, 24);
    expect(result.fallback, isFalse);
  });

  test(
    'submits the preview geometry and returns the contribution ID',
    () async {
      final api = _FakeApiClient()
        ..onPost = (url, data) async {
          expect(url, '/users/contributions');
          expect(data['vehicleType'], 'MICROBUS');
          expect(data['durationMin'], 24);
          expect(data['gestureId'], isNull);
          expect(data['path'], [
            {'lat': 31.21, 'lng': 29.91},
            {'lat': 31.29, 'lng': 29.99},
          ]);
          return Response(
            requestOptions: RequestOptions(path: url),
            statusCode: 201,
            data: {'id': '73'},
          );
        };

      final result = await RouteEditorRepository(api).submit(
        titleEn: 'Stanley - Raml',
        titleAr: null,
        descriptionEn: null,
        descriptionAr: null,
        vehicleType: VehicleType.microbus,
        fare: 5,
        durationMinutes: 24,
        path: const [LatLng(31.21, 29.91), LatLng(31.29, 29.99)],
      );

      expect(result, '73');
    },
  );

  test('uploads an optional gesture before submitting its ID', () async {
    final api = _FakeApiClient()
      ..onPost = (url, data) async {
        if (url == '/gestures') {
          expect(data, isA<FormData>());
          final form = data as FormData;
          expect(form.files.single.key, 'file');
          expect(form.files.single.value.length, 3);
          return Response(
            requestOptions: RequestOptions(path: url),
            statusCode: 201,
            data: {'id': 87},
          );
        }

        expect(url, '/users/contributions');
        expect(data['gestureId'], 87);
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 201,
          data: {'id': '74'},
        );
      };

    final result = await RouteEditorRepository(api).submit(
      titleEn: 'Stanley - Raml',
      titleAr: null,
      descriptionEn: null,
      descriptionAr: null,
      vehicleType: VehicleType.microbus,
      fare: 5,
      durationMinutes: 24,
      path: const [LatLng(31.21, 29.91), LatLng(31.29, 29.99)],
      gestureImage: XFile.fromData(
        Uint8List.fromList([1, 2, 3]),
        name: 'gesture.png',
      ),
    );

    expect(result, '74');
  });

  test('reuses an uploaded gesture when a contribution submission is retried', () async {
    var gestureUploads = 0;
    var contributionSubmissions = 0;
    final api = _FakeApiClient()
      ..onPost = (url, data) async {
        if (url == '/gestures') {
          gestureUploads++;
          return Response(
            requestOptions: RequestOptions(path: url),
            statusCode: 201,
            data: {'id': 87},
          );
        }

        contributionSubmissions++;
        expect(data['gestureId'], 87);
        if (contributionSubmissions == 1) {
          throw DioException(
            requestOptions: RequestOptions(path: url),
            response: Response(
              requestOptions: RequestOptions(path: url),
              statusCode: 409,
            ),
            type: DioExceptionType.badResponse,
          );
        }
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 201,
          data: {'id': '75'},
        );
      };
    final repository = RouteEditorRepository(api);
    final image = XFile.fromData(
      Uint8List.fromList([1, 2, 3]),
      name: 'gesture.png',
    );

    Future<String> submit() => repository.submit(
      titleEn: 'Stanley - Raml',
      titleAr: null,
      descriptionEn: null,
      descriptionAr: null,
      vehicleType: VehicleType.microbus,
      fare: 5,
      durationMinutes: 24,
      path: const [LatLng(31.21, 29.91), LatLng(31.29, 29.99)],
      gestureImage: image,
    );

    await expectLater(submit(), throwsA(isA<DioException>()));
    expect(await submit(), '75');
    expect(gestureUploads, 1);
    expect(contributionSubmissions, 2);
  });

  testWidgets('renders the map-based route editor', (tester) async {
    await tester.pumpWidget(
      ProviderScope(
        child: MaterialApp(
          theme: LightTheme.theme,
          localizationsDelegates: AppLocalizations.localizationsDelegates,
          supportedLocales: AppLocalizations.supportedLocales,
          home: const RouteContributionEditorScreen(),
        ),
      ),
    );
    await tester.pump();

    expect(find.text('Tap the map to add a point'), findsOneWidget);
    expect(find.byType(FlutterMap), findsOneWidget);
  });
}
