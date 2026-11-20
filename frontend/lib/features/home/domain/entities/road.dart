import 'package:frontend/features/home/domain/entities/geo_point.dart';
import 'package:freezed_annotation/freezed_annotation.dart';

part 'road.freezed.dart';

@freezed
class const Road({
  required final int id,
  final String? name,
  required final List<GeoPoint> points,
}) with _$Road;
