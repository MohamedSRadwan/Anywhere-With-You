import 'package:frontend/features/home/domain/entities/geo_bounds.dart';
import 'package:freezed_annotation/freezed_annotation.dart';

part 'map_viewport.freezed.dart';

@freezed
class const MapViewport({
  required final GeoBounds bounds,
  required final double zoom,
}) with _$MapViewport;
