import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:freezed_annotation/freezed_annotation.dart';

part 'road.freezed.dart';

enum RoadType {
  motorway,
  trunk,
  primary,
  secondary,
  tertiary,
  unclassified,
  residential,
  service,
  pedestrian,
  other;

  int get importance => switch (this) {
    motorway => 1,
    trunk => 2,
    primary => 3,
    secondary => 4,
    tertiary => 5,
    unclassified => 6,
    residential => 7,
    service => 8,
    pedestrian => 9,
    other => 10,
  };
}

@freezed
class const Road({
  required final int id,
  final String? nameEn,
  final String? nameAr,
  required final List<GeoPoint> points,
  required final RoadType type,
}) with _$Road;
