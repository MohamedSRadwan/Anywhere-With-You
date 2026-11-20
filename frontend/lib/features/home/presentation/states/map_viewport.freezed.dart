// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'map_viewport.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;
/// @nodoc
mixin _$MapViewport {


/// Create a copy of MapViewport
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$MapViewportCopyWith<MapViewport> get copyWith => _$MapViewportCopyWithImpl<MapViewport>(this as MapViewport, _$identity);



@override
bool operator ==(Object other) {
  final _this = this as MapViewport;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is MapViewport&&(identical(other.bounds, _this.bounds) || other.bounds == _this.bounds)&&(identical(other.zoom, _this.zoom) || other.zoom == _this.zoom));
}


@override
int get hashCode {
  final _this = this as MapViewport;
  return Object.hash(runtimeType,_this.bounds,_this.zoom);
}

@override
String toString() {
  final _this = this as MapViewport;
  return 'MapViewport(bounds: ${_this.bounds}, zoom: ${_this.zoom})';
}


}

/// @nodoc
abstract mixin class $MapViewportCopyWith<$Res>  {
  factory $MapViewportCopyWith(MapViewport value, $Res Function(MapViewport) _then) = _$MapViewportCopyWithImpl;
@useResult
$Res call({
 GeoBounds bounds, double zoom
});


$GeoBoundsCopyWith<$Res> get bounds;

}
/// @nodoc
class _$MapViewportCopyWithImpl<$Res>
    implements $MapViewportCopyWith<$Res> {
  _$MapViewportCopyWithImpl(this._self, this._then);

  final MapViewport _self;
  final $Res Function(MapViewport) _then;

/// Create a copy of MapViewport
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? bounds = null,Object? zoom = null,}) {
  return _then(MapViewport(
bounds: null == bounds ? _self.bounds : bounds // ignore: cast_nullable_to_non_nullable
as GeoBounds,zoom: null == zoom ? _self.zoom : zoom // ignore: cast_nullable_to_non_nullable
as double,
  ));
}
/// Create a copy of MapViewport
/// with the given fields replaced by the non-null parameter values.
@override
@pragma('vm:prefer-inline')
$GeoBoundsCopyWith<$Res> get bounds {
  
  return $GeoBoundsCopyWith<$Res>(_self.bounds, (value) {
    return _then(_self.copyWith(bounds: value));
  });
}
}



// dart format on
