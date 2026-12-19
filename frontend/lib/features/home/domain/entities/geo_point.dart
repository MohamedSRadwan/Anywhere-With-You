import 'package:freezed_annotation/freezed_annotation.dart';

part 'geo_point.freezed.dart';

@freezed
class const GeoPoint({
  required final double latitude,
  required final double longitude,
}) with _$GeoPoint;
