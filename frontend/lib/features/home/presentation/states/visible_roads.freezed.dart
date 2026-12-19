// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'visible_roads.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;
/// @nodoc
mixin _$VisibleRoads {


/// Create a copy of VisibleRoads
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$VisibleRoadsCopyWith<VisibleRoads> get copyWith => _$VisibleRoadsCopyWithImpl<VisibleRoads>(this as VisibleRoads, _$identity);



@override
bool operator ==(Object other) {
  final _this = this as VisibleRoads;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is VisibleRoads&&const DeepCollectionEquality().equals(other.roads, _this.roads));
}


@override
int get hashCode {
  final _this = this as VisibleRoads;
  return Object.hash(runtimeType,const DeepCollectionEquality().hash(_this.roads));
}

@override
String toString() {
  final _this = this as VisibleRoads;
  return 'VisibleRoads(roads: ${_this.roads})';
}


}

/// @nodoc
abstract mixin class $VisibleRoadsCopyWith<$Res>  {
  factory $VisibleRoadsCopyWith(VisibleRoads value, $Res Function(VisibleRoads) _then) = _$VisibleRoadsCopyWithImpl;
@useResult
$Res call({
 List<Road> roads
});




}
/// @nodoc
class _$VisibleRoadsCopyWithImpl<$Res>
    implements $VisibleRoadsCopyWith<$Res> {
  _$VisibleRoadsCopyWithImpl(this._self, this._then);

  final VisibleRoads _self;
  final $Res Function(VisibleRoads) _then;

/// Create a copy of VisibleRoads
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? roads = null,}) {
  return _then(VisibleRoads(
roads: null == roads ? _self.roads : roads // ignore: cast_nullable_to_non_nullable
as List<Road>,
  ));
}

}



// dart format on
