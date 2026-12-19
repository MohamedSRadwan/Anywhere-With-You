import 'dart:convert';
import 'dart:typed_data';

import 'package:anywhere_with_you/features/journey/data/datasources/walking_path_resolver.dart';
import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:latlong2/latlong.dart';

class _StubAdapter implements HttpClientAdapter {
  _StubAdapter(this.handler);

  final Future<ResponseBody> Function(RequestOptions options) handler;
  int calls = 0;

  @override
  Future<ResponseBody> fetch(
    RequestOptions options,
    Stream<Uint8List>? requestStream,
    Future<void>? cancelFuture,
  ) {
    calls++;
    return handler(options);
  }

  @override
  void close({bool force = false}) {}
}

ResponseBody _jsonBody(Map<String, dynamic> payload) {
  return ResponseBody.fromString(
    jsonEncode(payload),
    200,
    headers: {
      Headers.contentTypeHeader: [Headers.jsonContentType],
    },
  );
}

void main() {
  const from = LatLng(31.21000, 29.94000);
  const to = LatLng(31.21500, 29.94600);

  test('parses OSRM GeoJSON [lon, lat] coordinates into LatLng(lat, lon)', () async {
    final adapter = _StubAdapter((options) async {
      expect(
        options.uri.toString(),
        contains('https://routing.openstreetmap.de/routed-foot/route/v1/foot/'),
      );
      return _jsonBody({
        'routes': [
          {
            'geometry': {
              'type': 'LineString',
              'coordinates': [
                [29.9400, 31.2100],
                [29.9430, 31.2125],
                [29.9460, 31.2150],
              ],
            },
          },
        ],
      });
    });
    final dio = Dio()..httpClientAdapter = adapter;
    final resolver = WalkingPathResolver(dio: dio);

    final result = await resolver.resolve(from, to);

    expect(adapter.calls, 1);
    expect(result, const [
      LatLng(31.2100, 29.9400),
      LatLng(31.2125, 29.9430),
      LatLng(31.2150, 29.9460),
    ]);
  });

  test('reuses in-memory cache for repeated coordinates', () async {
    final adapter = _StubAdapter((_) async {
      return _jsonBody({
        'routes': [
          {
            'geometry': {
              'coordinates': [
                [29.9400, 31.2100],
                [29.9460, 31.2150],
              ],
            },
          },
        ],
      });
    });
    final dio = Dio()..httpClientAdapter = adapter;
    final resolver = WalkingPathResolver(dio: dio);

    final first = await resolver.resolve(from, to);
    final second = await resolver.resolve(from, to);

    expect(adapter.calls, 1);
    expect(second, first);
  });

  test('short-circuits distances under 40m without HTTP requests', () async {
    final adapter = _StubAdapter((_) async => throw StateError('Unexpected HTTP call'));
    final dio = Dio()..httpClientAdapter = adapter;
    final resolver = WalkingPathResolver(dio: dio);

    const nearby = LatLng(31.21010, 29.94010);
    final result = await resolver.resolve(from, nearby);

    expect(adapter.calls, 0);
    expect(result, const [from, nearby]);
  });

  test('falls back silently to [from, to] on DioException', () async {
    final adapter = _StubAdapter((options) async {
      throw DioException(
        requestOptions: options,
        type: DioExceptionType.connectionTimeout,
      );
    });
    final dio = Dio()..httpClientAdapter = adapter;
    final resolver = WalkingPathResolver(dio: dio);

    final result = await resolver.resolve(from, to);

    expect(adapter.calls, 1);
    expect(result, const [from, to]);
  });
}
