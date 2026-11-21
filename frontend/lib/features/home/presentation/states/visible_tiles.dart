import 'package:frontend/features/home/domain/entities/tile_coordinate.dart';
import 'package:freezed_annotation/freezed_annotation.dart';

part 'visible_tiles.freezed.dart';

@freezed
class const VisibleTiles({required final List<TileCoordinate> tiles})
    with _$VisibleTiles;
