// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'road_model.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;
/// @nodoc
mixin _$RoadModel {


/// Create a copy of RoadModel
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$RoadModelCopyWith<RoadModel> get copyWith => _$RoadModelCopyWithImpl<RoadModel>(this as RoadModel, _$identity);



@override
bool operator ==(Object other) {
  final _this = this as RoadModel;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is RoadModel&&(identical(other.id, _this.id) || other.id == _this.id)&&(identical(other.nameEn, _this.nameEn) || other.nameEn == _this.nameEn)&&(identical(other.nameAr, _this.nameAr) || other.nameAr == _this.nameAr)&&const DeepCollectionEquality().equals(other.points, _this.points)&&(identical(other.type, _this.type) || other.type == _this.type));
}


@override
int get hashCode {
  final _this = this as RoadModel;
  return Object.hash(runtimeType,_this.id,_this.nameEn,_this.nameAr,const DeepCollectionEquality().hash(_this.points),_this.type);
}

@override
String toString() {
  final _this = this as RoadModel;
  return 'RoadModel(id: ${_this.id}, nameEn: ${_this.nameEn}, nameAr: ${_this.nameAr}, points: ${_this.points}, type: ${_this.type})';
}


}

/// @nodoc
abstract mixin class $RoadModelCopyWith<$Res>  {
  factory $RoadModelCopyWith(RoadModel value, $Res Function(RoadModel) _then) = _$RoadModelCopyWithImpl;
@useResult
$Res call({
 int id, String? nameEn, String? nameAr, List<GeoPoint> points, RoadType type
});




}
/// @nodoc
class _$RoadModelCopyWithImpl<$Res>
    implements $RoadModelCopyWith<$Res> {
  _$RoadModelCopyWithImpl(this._self, this._then);

  final RoadModel _self;
  final $Res Function(RoadModel) _then;

/// Create a copy of RoadModel
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? id = null,Object? nameEn = freezed,Object? nameAr = freezed,Object? points = null,Object? type = null,}) {
  return _then(RoadModel(
id: null == id ? _self.id : id // ignore: cast_nullable_to_non_nullable
as int,nameEn: freezed == nameEn ? _self.nameEn : nameEn // ignore: cast_nullable_to_non_nullable
as String?,nameAr: freezed == nameAr ? _self.nameAr : nameAr // ignore: cast_nullable_to_non_nullable
as String?,points: null == points ? _self.points : points // ignore: cast_nullable_to_non_nullable
as List<GeoPoint>,type: null == type ? _self.type : type // ignore: cast_nullable_to_non_nullable
as RoadType,
  ));
}

}



// dart format on
