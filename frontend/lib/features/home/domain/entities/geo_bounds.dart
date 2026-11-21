import 'package:freezed_annotation/freezed_annotation.dart';

part 'geo_bounds.freezed.dart';

@freezed
class const GeoBounds({
  required final double west,
  required final double south,
  required final double east,
  required final double north,
}) with _$GeoBounds;
