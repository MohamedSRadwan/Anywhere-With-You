// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'tile_coordinate.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;
/// @nodoc
mixin _$TileCoordinate {


/// Create a copy of TileCoordinate
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$TileCoordinateCopyWith<TileCoordinate> get copyWith => _$TileCoordinateCopyWithImpl<TileCoordinate>(this as TileCoordinate, _$identity);



@override
bool operator ==(Object other) {
  final _this = this as TileCoordinate;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is TileCoordinate&&(identical(other.z, _this.z) || other.z == _this.z)&&(identical(other.x, _this.x) || other.x == _this.x)&&(identical(other.y, _this.y) || other.y == _this.y));
}


@override
int get hashCode {
  final _this = this as TileCoordinate;
  return Object.hash(runtimeType,_this.z,_this.x,_this.y);
}

@override
String toString() {
  final _this = this as TileCoordinate;
  return 'TileCoordinate(z: ${_this.z}, x: ${_this.x}, y: ${_this.y})';
}


}

/// @nodoc
abstract mixin class $TileCoordinateCopyWith<$Res>  {
  factory $TileCoordinateCopyWith(TileCoordinate value, $Res Function(TileCoordinate) _then) = _$TileCoordinateCopyWithImpl;
@useResult
$Res call({
 int z, int x, int y
});




}
/// @nodoc
class _$TileCoordinateCopyWithImpl<$Res>
    implements $TileCoordinateCopyWith<$Res> {
  _$TileCoordinateCopyWithImpl(this._self, this._then);

  final TileCoordinate _self;
  final $Res Function(TileCoordinate) _then;

/// Create a copy of TileCoordinate
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? z = null,Object? x = null,Object? y = null,}) {
  return _then(TileCoordinate(
z: null == z ? _self.z : z // ignore: cast_nullable_to_non_nullable
as int,x: null == x ? _self.x : x // ignore: cast_nullable_to_non_nullable
as int,y: null == y ? _self.y : y // ignore: cast_nullable_to_non_nullable
as int,
  ));
}

}



// dart format on
