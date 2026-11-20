import 'package:freezed_annotation/freezed_annotation.dart';

part 'tile_coordinate.freezed.dart';

@freezed
class const TileCoordinate({
  required final int z,
  required final int x,
  required final int y,
}) with _$TileCoordinate;
