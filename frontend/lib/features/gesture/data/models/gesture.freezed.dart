// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'gesture.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;

/// @nodoc
mixin _$Gesture {

 int get id; String? get url;@JsonKey(name: 'contentType') String? get contentType;@JsonKey(name: 'sizeBytes') int? get sizeBytes;
/// Create a copy of Gesture
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$GestureCopyWith<Gesture> get copyWith => _$GestureCopyWithImpl<Gesture>(this as Gesture, _$identity);

  /// Serializes this Gesture to a JSON map.
  Map<String, dynamic> toJson();


@override
bool operator ==(Object other) {
  final _this = this as Gesture;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is Gesture&&(identical(other.id, _this.id) || other.id == _this.id)&&(identical(other.url, _this.url) || other.url == _this.url)&&(identical(other.contentType, _this.contentType) || other.contentType == _this.contentType)&&(identical(other.sizeBytes, _this.sizeBytes) || other.sizeBytes == _this.sizeBytes));
}

@JsonKey(includeFromJson: false, includeToJson: false)
@override
int get hashCode {
  final _this = this as Gesture;
  return Object.hash(runtimeType,_this.id,_this.url,_this.contentType,_this.sizeBytes);
}

@override
String toString() {
  final _this = this as Gesture;
  return 'Gesture(id: ${_this.id}, url: ${_this.url}, contentType: ${_this.contentType}, sizeBytes: ${_this.sizeBytes})';
}


}

/// @nodoc
abstract mixin class $GestureCopyWith<$Res>  {
  factory $GestureCopyWith(Gesture value, $Res Function(Gesture) _then) = _$GestureCopyWithImpl;
@useResult
$Res call({
 int id, String? url,@JsonKey(name: 'contentType') String? contentType,@JsonKey(name: 'sizeBytes') int? sizeBytes
});




}
/// @nodoc
class _$GestureCopyWithImpl<$Res>
    implements $GestureCopyWith<$Res> {
  _$GestureCopyWithImpl(this._self, this._then);

  final Gesture _self;
  final $Res Function(Gesture) _then;

/// Create a copy of Gesture
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? id = null,Object? url = freezed,Object? contentType = freezed,Object? sizeBytes = freezed,}) {
  return _then(Gesture(
id: null == id ? _self.id : id // ignore: cast_nullable_to_non_nullable
as int,url: freezed == url ? _self.url : url // ignore: cast_nullable_to_non_nullable
as String?,contentType: freezed == contentType ? _self.contentType : contentType // ignore: cast_nullable_to_non_nullable
as String?,sizeBytes: freezed == sizeBytes ? _self.sizeBytes : sizeBytes // ignore: cast_nullable_to_non_nullable
as int?,
  ));
}

}


/// Adds pattern-matching-related methods to [Gesture].
extension GesturePatterns on Gesture {
/// A variant of `map` that fallback to returning `orElse`.
///
/// It is equivalent to doing:
/// ```dart
/// switch (sealedClass) {
///   case final Subclass value:
///     return ...;
///   case _:
///     return orElse();
/// }
/// ```

@optionalTypeArgs TResult maybeMap<TResult extends Object?>(TResult Function( _Gesture value)?  $default,{required TResult orElse(),}){
final _that = this;
switch (_that) {
case _Gesture() when $default != null:
return $default(_that);case _:
  return orElse();

}
}
/// A `switch`-like method, using callbacks.
///
/// Callbacks receives the raw object, upcasted.
/// It is equivalent to doing:
/// ```dart
/// switch (sealedClass) {
///   case final Subclass value:
///     return ...;
///   case final Subclass2 value:
///     return ...;
/// }
/// ```

@optionalTypeArgs TResult map<TResult extends Object?>(TResult Function( _Gesture value)  $default,){
final _that = this;
switch (_that) {
case _Gesture():
return $default(_that);case _:
  throw StateError('Unexpected subclass');

}
}
/// A variant of `map` that fallback to returning `null`.
///
/// It is equivalent to doing:
/// ```dart
/// switch (sealedClass) {
///   case final Subclass value:
///     return ...;
///   case _:
///     return null;
/// }
/// ```

@optionalTypeArgs TResult? mapOrNull<TResult extends Object?>(TResult? Function( _Gesture value)?  $default,){
final _that = this;
switch (_that) {
case _Gesture() when $default != null:
return $default(_that);case _:
  return null;

}
}
/// A variant of `when` that fallback to an `orElse` callback.
///
/// It is equivalent to doing:
/// ```dart
/// switch (sealedClass) {
///   case Subclass(:final field):
///     return ...;
///   case _:
///     return orElse();
/// }
/// ```

@optionalTypeArgs TResult maybeWhen<TResult extends Object?>(TResult Function( int id,  String? url, @JsonKey(name: 'contentType')  String? contentType, @JsonKey(name: 'sizeBytes')  int? sizeBytes)?  $default,{required TResult orElse(),}) {final _that = this;
switch (_that) {
case _Gesture() when $default != null:
return $default(_that.id,_that.url,_that.contentType,_that.sizeBytes);case _:
  return orElse();

}
}
/// A `switch`-like method, using callbacks.
///
/// As opposed to `map`, this offers destructuring.
/// It is equivalent to doing:
/// ```dart
/// switch (sealedClass) {
///   case Subclass(:final field):
///     return ...;
///   case Subclass2(:final field2):
///     return ...;
/// }
/// ```

@optionalTypeArgs TResult when<TResult extends Object?>(TResult Function( int id,  String? url, @JsonKey(name: 'contentType')  String? contentType, @JsonKey(name: 'sizeBytes')  int? sizeBytes)  $default,) {final _that = this;
switch (_that) {
case _Gesture():
return $default(_that.id,_that.url,_that.contentType,_that.sizeBytes);case _:
  throw StateError('Unexpected subclass');

}
}
/// A variant of `when` that fallback to returning `null`
///
/// It is equivalent to doing:
/// ```dart
/// switch (sealedClass) {
///   case Subclass(:final field):
///     return ...;
///   case _:
///     return null;
/// }
/// ```

@optionalTypeArgs TResult? whenOrNull<TResult extends Object?>(TResult? Function( int id,  String? url, @JsonKey(name: 'contentType')  String? contentType, @JsonKey(name: 'sizeBytes')  int? sizeBytes)?  $default,) {final _that = this;
switch (_that) {
case _Gesture() when $default != null:
return $default(_that.id,_that.url,_that.contentType,_that.sizeBytes);case _:
  return null;

}
}

}

/// @nodoc
@JsonSerializable()

class _Gesture implements Gesture {
  const _Gesture({required this.id, this.url, @JsonKey(name: 'contentType') this.contentType, @JsonKey(name: 'sizeBytes') this.sizeBytes});
  factory _Gesture.fromJson(Map<String, dynamic> json) => _$GestureFromJson(json);

@override final  int id;
@override final  String? url;
@override@JsonKey(name: 'contentType') final  String? contentType;
@override@JsonKey(name: 'sizeBytes') final  int? sizeBytes;

/// Create a copy of Gesture
/// with the given fields replaced by the non-null parameter values.
@override @JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
_$GestureCopyWith<_Gesture> get copyWith => __$GestureCopyWithImpl<_Gesture>(this, _$identity);

@override
Map<String, dynamic> toJson() {
  return _$GestureToJson(this, );
}

@override
bool operator ==(Object other) {
    return identical(this, other) || (other.runtimeType == runtimeType&&other is _Gesture&&(identical(other.id, id) || other.id == id)&&(identical(other.url, url) || other.url == url)&&(identical(other.contentType, contentType) || other.contentType == contentType)&&(identical(other.sizeBytes, sizeBytes) || other.sizeBytes == sizeBytes));
}

@JsonKey(includeFromJson: false, includeToJson: false)
@override
int get hashCode {
    return Object.hash(runtimeType,id,url,contentType,sizeBytes);
}

@override
String toString() {
    return 'Gesture(id: $id, url: $url, contentType: $contentType, sizeBytes: $sizeBytes)';
}


}

/// @nodoc
abstract mixin class _$GestureCopyWith<$Res> implements $GestureCopyWith<$Res> {
  factory _$GestureCopyWith(_Gesture value, $Res Function(_Gesture) _then) = __$GestureCopyWithImpl;
@override @useResult
$Res call({
 int id, String? url,@JsonKey(name: 'contentType') String? contentType,@JsonKey(name: 'sizeBytes') int? sizeBytes
});




}
/// @nodoc
class __$GestureCopyWithImpl<$Res>
    implements _$GestureCopyWith<$Res> {
  __$GestureCopyWithImpl(this._self, this._then);

  final _Gesture _self;
  final $Res Function(_Gesture) _then;

/// Create a copy of Gesture
/// with the given fields replaced by the non-null parameter values.
@override @pragma('vm:prefer-inline') $Res call({Object? id = null,Object? url = freezed,Object? contentType = freezed,Object? sizeBytes = freezed,}) {
  return _then(_Gesture(
id: null == id ? _self.id : id // ignore: cast_nullable_to_non_nullable
as int,url: freezed == url ? _self.url : url // ignore: cast_nullable_to_non_nullable
as String?,contentType: freezed == contentType ? _self.contentType : contentType // ignore: cast_nullable_to_non_nullable
as String?,sizeBytes: freezed == sizeBytes ? _self.sizeBytes : sizeBytes // ignore: cast_nullable_to_non_nullable
as int?,
  ));
}


}

// dart format on
