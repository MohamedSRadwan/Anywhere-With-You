import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/home/data/repositories/remote_district_repository.dart';
import 'package:anywhere_with_you/features/home/domain/entities/district.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:dio/dio.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';

class _FakeApiClient extends ApiClient {
  _FakeApiClient() : super(Dio(), storage: AuthStorage());

  Future<Response> Function(String url, Map<String, dynamic>? query)? onGet;

  @override
  Future<Response> get(String url, {Map<String, dynamic>? queryParameters}) {
    return onGet!(url, queryParameters);
  }
}

void main() {
  setUpAll(() {
    dotenv.loadFromString(envString: 'BACKEND_API=http://localhost:8080');
  });

  test('fetches and parses districts from /districts', () async {
    final api = _FakeApiClient()
      ..onGet = (url, query) async {
        expect(url, '/districts');
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: [
            {
              'id': 1,
              'code': 'smouha',
              'nameEn': 'Smouha',
              'nameAr': 'سموحة',
              'point': {'x': 29.9465, 'y': 31.2156},
            },
            {
              'id': 2,
              'code': 'stanley',
              'nameEn': 'Stanley',
              'nameAr': 'ستانلي',
              'point': {'x': 29.9499, 'y': 31.2345},
            },
          ],
        );
      };

    final districts = await RemoteDistrictRepository(api).getDistricts();

    expect(districts, hasLength(2));
    expect(districts.first.code, 'smouha');
    expect(districts.first.localizedName('en'), 'Smouha');
    expect(districts.first.localizedName('ar'), 'سموحة');
    expect(districts.first.point.latitude, 31.2156);
    expect(districts.first.point.longitude, 29.9465);
    expect(districts.first.toJson()['point'], {'x': 29.9465, 'y': 31.2156});
    expect(
      districts.first.copyWith(nameEn: 'Smouha District'),
      const District(
        id: 1,
        code: 'smouha',
        nameEn: 'Smouha District',
        nameAr: 'سموحة',
        point: GeoPoint(latitude: 31.2156, longitude: 29.9465),
      ),
    );
  });

  test('throws SerializationFailure on invalid response shape', () async {
    final api = _FakeApiClient()
      ..onGet = (url, query) async => Response(
        requestOptions: RequestOptions(path: url),
        statusCode: 200,
        data: {'unexpected': true},
      );

    await expectLater(
      RemoteDistrictRepository(api).getDistricts(),
      throwsA(isA<SerializationFailure>()),
    );
  });
}
