// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'visible_tiles.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;
/// @nodoc
mixin _$VisibleTiles {


/// Create a copy of VisibleTiles
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$VisibleTilesCopyWith<VisibleTiles> get copyWith => _$VisibleTilesCopyWithImpl<VisibleTiles>(this as VisibleTiles, _$identity);



@override
bool operator ==(Object other) {
  final _this = this as VisibleTiles;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is VisibleTiles&&const DeepCollectionEquality().equals(other.tiles, _this.tiles));
}


@override
int get hashCode {
  final _this = this as VisibleTiles;
  return Object.hash(runtimeType,const DeepCollectionEquality().hash(_this.tiles));
}

@override
String toString() {
  final _this = this as VisibleTiles;
  return 'VisibleTiles(tiles: ${_this.tiles})';
}


}

/// @nodoc
abstract mixin class $VisibleTilesCopyWith<$Res>  {
  factory $VisibleTilesCopyWith(VisibleTiles value, $Res Function(VisibleTiles) _then) = _$VisibleTilesCopyWithImpl;
@useResult
$Res call({
 List<TileCoordinate> tiles
});




}
/// @nodoc
class _$VisibleTilesCopyWithImpl<$Res>
    implements $VisibleTilesCopyWith<$Res> {
  _$VisibleTilesCopyWithImpl(this._self, this._then);

  final VisibleTiles _self;
  final $Res Function(VisibleTiles) _then;

/// Create a copy of VisibleTiles
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? tiles = null,}) {
  return _then(VisibleTiles(
tiles: null == tiles ? _self.tiles : tiles // ignore: cast_nullable_to_non_nullable
as List<TileCoordinate>,
  ));
}

}



// dart format on
