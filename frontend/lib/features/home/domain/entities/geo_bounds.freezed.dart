// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'geo_bounds.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;
/// @nodoc
mixin _$GeoBounds {


/// Create a copy of GeoBounds
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$GeoBoundsCopyWith<GeoBounds> get copyWith => _$GeoBoundsCopyWithImpl<GeoBounds>(this as GeoBounds, _$identity);



@override
bool operator ==(Object other) {
  final _this = this as GeoBounds;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is GeoBounds&&(identical(other.west, _this.west) || other.west == _this.west)&&(identical(other.south, _this.south) || other.south == _this.south)&&(identical(other.east, _this.east) || other.east == _this.east)&&(identical(other.north, _this.north) || other.north == _this.north));
}


@override
int get hashCode {
  final _this = this as GeoBounds;
  return Object.hash(runtimeType,_this.west,_this.south,_this.east,_this.north);
}

@override
String toString() {
  final _this = this as GeoBounds;
  return 'GeoBounds(west: ${_this.west}, south: ${_this.south}, east: ${_this.east}, north: ${_this.north})';
}


}

/// @nodoc
abstract mixin class $GeoBoundsCopyWith<$Res>  {
  factory $GeoBoundsCopyWith(GeoBounds value, $Res Function(GeoBounds) _then) = _$GeoBoundsCopyWithImpl;
@useResult
$Res call({
 double west, double south, double east, double north
});




}
/// @nodoc
class _$GeoBoundsCopyWithImpl<$Res>
    implements $GeoBoundsCopyWith<$Res> {
  _$GeoBoundsCopyWithImpl(this._self, this._then);

  final GeoBounds _self;
  final $Res Function(GeoBounds) _then;

/// Create a copy of GeoBounds
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? west = null,Object? south = null,Object? east = null,Object? north = null,}) {
  return _then(GeoBounds(
west: null == west ? _self.west : west // ignore: cast_nullable_to_non_nullable
as double,south: null == south ? _self.south : south // ignore: cast_nullable_to_non_nullable
as double,east: null == east ? _self.east : east // ignore: cast_nullable_to_non_nullable
as double,north: null == north ? _self.north : north // ignore: cast_nullable_to_non_nullable
as double,
  ));
}

}



// dart format on
