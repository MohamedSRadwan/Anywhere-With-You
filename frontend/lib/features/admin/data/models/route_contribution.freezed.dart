// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'route_contribution.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;

/// @nodoc
mixin _$RouteContribution {

@JsonKey(fromJson: _idFromJson) String get id;@JsonKey(fromJson: _usernameFromJson, defaultValue: '—') String get username; String get type;@JsonKey(unknownEnumValue: RouteContributionStatus.underReview, defaultValue: RouteContributionStatus.underReview) RouteContributionStatus get status;@JsonKey(name: 'createdAt') DateTime get createdAt;@JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson) String? get titleEn;@JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson) String? get titleAr;@JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson) String? get rejectionReason; Gesture? get gesture;
/// Create a copy of RouteContribution
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$RouteContributionCopyWith<RouteContribution> get copyWith => _$RouteContributionCopyWithImpl<RouteContribution>(this as RouteContribution, _$identity);

  /// Serializes this RouteContribution to a JSON map.
  Map<String, dynamic> toJson();


@override
bool operator ==(Object other) {
  final _this = this as RouteContribution;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is RouteContribution&&(identical(other.id, _this.id) || other.id == _this.id)&&(identical(other.username, _this.username) || other.username == _this.username)&&(identical(other.type, _this.type) || other.type == _this.type)&&(identical(other.status, _this.status) || other.status == _this.status)&&(identical(other.createdAt, _this.createdAt) || other.createdAt == _this.createdAt)&&(identical(other.titleEn, _this.titleEn) || other.titleEn == _this.titleEn)&&(identical(other.titleAr, _this.titleAr) || other.titleAr == _this.titleAr)&&(identical(other.rejectionReason, _this.rejectionReason) || other.rejectionReason == _this.rejectionReason)&&(identical(other.gesture, _this.gesture) || other.gesture == _this.gesture));
}

@JsonKey(includeFromJson: false, includeToJson: false)
@override
int get hashCode {
  final _this = this as RouteContribution;
  return Object.hash(runtimeType,_this.id,_this.username,_this.type,_this.status,_this.createdAt,_this.titleEn,_this.titleAr,_this.rejectionReason,_this.gesture);
}

@override
String toString() {
  final _this = this as RouteContribution;
  return 'RouteContribution(id: ${_this.id}, username: ${_this.username}, type: ${_this.type}, status: ${_this.status}, createdAt: ${_this.createdAt}, titleEn: ${_this.titleEn}, titleAr: ${_this.titleAr}, rejectionReason: ${_this.rejectionReason}, gesture: ${_this.gesture})';
}


}

/// @nodoc
abstract mixin class $RouteContributionCopyWith<$Res>  {
  factory $RouteContributionCopyWith(RouteContribution value, $Res Function(RouteContribution) _then) = _$RouteContributionCopyWithImpl;
@useResult
$Res call({
@JsonKey(fromJson: _idFromJson) String id,@JsonKey(fromJson: _usernameFromJson, defaultValue: '—') String username, String type,@JsonKey(unknownEnumValue: RouteContributionStatus.underReview, defaultValue: RouteContributionStatus.underReview) RouteContributionStatus status,@JsonKey(name: 'createdAt') DateTime createdAt,@JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson) String? titleEn,@JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson) String? titleAr,@JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson) String? rejectionReason, Gesture? gesture
});


$GestureCopyWith<$Res>? get gesture;

}
/// @nodoc
class _$RouteContributionCopyWithImpl<$Res>
    implements $RouteContributionCopyWith<$Res> {
  _$RouteContributionCopyWithImpl(this._self, this._then);

  final RouteContribution _self;
  final $Res Function(RouteContribution) _then;

/// Create a copy of RouteContribution
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? id = null,Object? username = null,Object? type = null,Object? status = null,Object? createdAt = null,Object? titleEn = freezed,Object? titleAr = freezed,Object? rejectionReason = freezed,Object? gesture = freezed,}) {
  return _then(RouteContribution(
id: null == id ? _self.id : id // ignore: cast_nullable_to_non_nullable
as String,username: null == username ? _self.username : username // ignore: cast_nullable_to_non_nullable
as String,type: null == type ? _self.type : type // ignore: cast_nullable_to_non_nullable
as String,status: null == status ? _self.status : status // ignore: cast_nullable_to_non_nullable
as RouteContributionStatus,createdAt: null == createdAt ? _self.createdAt : createdAt // ignore: cast_nullable_to_non_nullable
as DateTime,titleEn: freezed == titleEn ? _self.titleEn : titleEn // ignore: cast_nullable_to_non_nullable
as String?,titleAr: freezed == titleAr ? _self.titleAr : titleAr // ignore: cast_nullable_to_non_nullable
as String?,rejectionReason: freezed == rejectionReason ? _self.rejectionReason : rejectionReason // ignore: cast_nullable_to_non_nullable
as String?,gesture: freezed == gesture ? _self.gesture : gesture // ignore: cast_nullable_to_non_nullable
as Gesture?,
  ));
}
/// Create a copy of RouteContribution
/// with the given fields replaced by the non-null parameter values.
@override
@pragma('vm:prefer-inline')
$GestureCopyWith<$Res>? get gesture {
    if (_self.gesture == null) {
    return null;
  }

  return $GestureCopyWith<$Res>(_self.gesture!, (value) {
    return _then(_self.copyWith(gesture: value));
  });
}
}


/// Adds pattern-matching-related methods to [RouteContribution].
extension RouteContributionPatterns on RouteContribution {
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

@optionalTypeArgs TResult maybeMap<TResult extends Object?>(TResult Function( _RouteContribution value)?  $default,{required TResult orElse(),}){
final _that = this;
switch (_that) {
case _RouteContribution() when $default != null:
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

@optionalTypeArgs TResult map<TResult extends Object?>(TResult Function( _RouteContribution value)  $default,){
final _that = this;
switch (_that) {
case _RouteContribution():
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

@optionalTypeArgs TResult? mapOrNull<TResult extends Object?>(TResult? Function( _RouteContribution value)?  $default,){
final _that = this;
switch (_that) {
case _RouteContribution() when $default != null:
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

@optionalTypeArgs TResult maybeWhen<TResult extends Object?>(TResult Function(@JsonKey(fromJson: _idFromJson)  String id, @JsonKey(fromJson: _usernameFromJson, defaultValue: '—')  String username,  String type, @JsonKey(unknownEnumValue: RouteContributionStatus.underReview, defaultValue: RouteContributionStatus.underReview)  RouteContributionStatus status, @JsonKey(name: 'createdAt')  DateTime createdAt, @JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson)  String? titleEn, @JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson)  String? titleAr, @JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson)  String? rejectionReason,  Gesture? gesture)?  $default,{required TResult orElse(),}) {final _that = this;
switch (_that) {
case _RouteContribution() when $default != null:
return $default(_that.id,_that.username,_that.type,_that.status,_that.createdAt,_that.titleEn,_that.titleAr,_that.rejectionReason,_that.gesture);case _:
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

@optionalTypeArgs TResult when<TResult extends Object?>(TResult Function(@JsonKey(fromJson: _idFromJson)  String id, @JsonKey(fromJson: _usernameFromJson, defaultValue: '—')  String username,  String type, @JsonKey(unknownEnumValue: RouteContributionStatus.underReview, defaultValue: RouteContributionStatus.underReview)  RouteContributionStatus status, @JsonKey(name: 'createdAt')  DateTime createdAt, @JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson)  String? titleEn, @JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson)  String? titleAr, @JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson)  String? rejectionReason,  Gesture? gesture)  $default,) {final _that = this;
switch (_that) {
case _RouteContribution():
return $default(_that.id,_that.username,_that.type,_that.status,_that.createdAt,_that.titleEn,_that.titleAr,_that.rejectionReason,_that.gesture);case _:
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

@optionalTypeArgs TResult? whenOrNull<TResult extends Object?>(TResult? Function(@JsonKey(fromJson: _idFromJson)  String id, @JsonKey(fromJson: _usernameFromJson, defaultValue: '—')  String username,  String type, @JsonKey(unknownEnumValue: RouteContributionStatus.underReview, defaultValue: RouteContributionStatus.underReview)  RouteContributionStatus status, @JsonKey(name: 'createdAt')  DateTime createdAt, @JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson)  String? titleEn, @JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson)  String? titleAr, @JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson)  String? rejectionReason,  Gesture? gesture)?  $default,) {final _that = this;
switch (_that) {
case _RouteContribution() when $default != null:
return $default(_that.id,_that.username,_that.type,_that.status,_that.createdAt,_that.titleEn,_that.titleAr,_that.rejectionReason,_that.gesture);case _:
  return null;

}
}

}

/// @nodoc
@JsonSerializable()

class _RouteContribution extends RouteContribution {
  const _RouteContribution({@JsonKey(fromJson: _idFromJson) required this.id, @JsonKey(fromJson: _usernameFromJson, defaultValue: '—') required this.username, this.type = 'ROUTE', @JsonKey(unknownEnumValue: RouteContributionStatus.underReview, defaultValue: RouteContributionStatus.underReview) required this.status, @JsonKey(name: 'createdAt') required this.createdAt, @JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson) this.titleEn, @JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson) this.titleAr, @JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson) this.rejectionReason, this.gesture}): super._();
  factory _RouteContribution.fromJson(Map<String, dynamic> json) => _$RouteContributionFromJson(json);

@override@JsonKey(fromJson: _idFromJson) final  String id;
@override@JsonKey(fromJson: _usernameFromJson, defaultValue: '—') final  String username;
@override@JsonKey() final  String type;
@override@JsonKey(unknownEnumValue: RouteContributionStatus.underReview, defaultValue: RouteContributionStatus.underReview) final  RouteContributionStatus status;
@override@JsonKey(name: 'createdAt') final  DateTime createdAt;
@override@JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson) final  String? titleEn;
@override@JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson) final  String? titleAr;
@override@JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson) final  String? rejectionReason;
@override final  Gesture? gesture;

/// Create a copy of RouteContribution
/// with the given fields replaced by the non-null parameter values.
@override @JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
_$RouteContributionCopyWith<_RouteContribution> get copyWith => __$RouteContributionCopyWithImpl<_RouteContribution>(this, _$identity);

@override
Map<String, dynamic> toJson() {
  return _$RouteContributionToJson(this, );
}

@override
bool operator ==(Object other) {
    return identical(this, other) || (other.runtimeType == runtimeType&&other is _RouteContribution&&(identical(other.id, id) || other.id == id)&&(identical(other.username, username) || other.username == username)&&(identical(other.type, type) || other.type == type)&&(identical(other.status, status) || other.status == status)&&(identical(other.createdAt, createdAt) || other.createdAt == createdAt)&&(identical(other.titleEn, titleEn) || other.titleEn == titleEn)&&(identical(other.titleAr, titleAr) || other.titleAr == titleAr)&&(identical(other.rejectionReason, rejectionReason) || other.rejectionReason == rejectionReason)&&(identical(other.gesture, gesture) || other.gesture == gesture));
}

@JsonKey(includeFromJson: false, includeToJson: false)
@override
int get hashCode {
    return Object.hash(runtimeType,id,username,type,status,createdAt,titleEn,titleAr,rejectionReason,gesture);
}

@override
String toString() {
    return 'RouteContribution(id: $id, username: $username, type: $type, status: $status, createdAt: $createdAt, titleEn: $titleEn, titleAr: $titleAr, rejectionReason: $rejectionReason, gesture: $gesture)';
}


}

/// @nodoc
abstract mixin class _$RouteContributionCopyWith<$Res> implements $RouteContributionCopyWith<$Res> {
  factory _$RouteContributionCopyWith(_RouteContribution value, $Res Function(_RouteContribution) _then) = __$RouteContributionCopyWithImpl;
@override @useResult
$Res call({
@JsonKey(fromJson: _idFromJson) String id,@JsonKey(fromJson: _usernameFromJson, defaultValue: '—') String username, String type,@JsonKey(unknownEnumValue: RouteContributionStatus.underReview, defaultValue: RouteContributionStatus.underReview) RouteContributionStatus status,@JsonKey(name: 'createdAt') DateTime createdAt,@JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson) String? titleEn,@JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson) String? titleAr,@JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson) String? rejectionReason, Gesture? gesture
});


@override $GestureCopyWith<$Res>? get gesture;

}
/// @nodoc
class __$RouteContributionCopyWithImpl<$Res>
    implements _$RouteContributionCopyWith<$Res> {
  __$RouteContributionCopyWithImpl(this._self, this._then);

  final _RouteContribution _self;
  final $Res Function(_RouteContribution) _then;

/// Create a copy of RouteContribution
/// with the given fields replaced by the non-null parameter values.
@override @pragma('vm:prefer-inline') $Res call({Object? id = null,Object? username = null,Object? type = null,Object? status = null,Object? createdAt = null,Object? titleEn = freezed,Object? titleAr = freezed,Object? rejectionReason = freezed,Object? gesture = freezed,}) {
  return _then(_RouteContribution(
id: null == id ? _self.id : id // ignore: cast_nullable_to_non_nullable
as String,username: null == username ? _self.username : username // ignore: cast_nullable_to_non_nullable
as String,type: null == type ? _self.type : type // ignore: cast_nullable_to_non_nullable
as String,status: null == status ? _self.status : status // ignore: cast_nullable_to_non_nullable
as RouteContributionStatus,createdAt: null == createdAt ? _self.createdAt : createdAt // ignore: cast_nullable_to_non_nullable
as DateTime,titleEn: freezed == titleEn ? _self.titleEn : titleEn // ignore: cast_nullable_to_non_nullable
as String?,titleAr: freezed == titleAr ? _self.titleAr : titleAr // ignore: cast_nullable_to_non_nullable
as String?,rejectionReason: freezed == rejectionReason ? _self.rejectionReason : rejectionReason // ignore: cast_nullable_to_non_nullable
as String?,gesture: freezed == gesture ? _self.gesture : gesture // ignore: cast_nullable_to_non_nullable
as Gesture?,
  ));
}

/// Create a copy of RouteContribution
/// with the given fields replaced by the non-null parameter values.
@override
@pragma('vm:prefer-inline')
$GestureCopyWith<$Res>? get gesture {
    if (_self.gesture == null) {
    return null;
  }

  return $GestureCopyWith<$Res>(_self.gesture!, (value) {
    return _then(_self.copyWith(gesture: value));
  });
}
}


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

/// @nodoc
mixin _$RouteContributionPageData {

@JsonKey(name: 'content') List<RouteContribution> get contributions;@JsonKey(name: 'pageIndex') int get pageIndex;@JsonKey(name: 'totalPages') int get totalPages;@JsonKey(name: 'totalElements') int get totalElements;
/// Create a copy of RouteContributionPageData
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$RouteContributionPageDataCopyWith<RouteContributionPageData> get copyWith => _$RouteContributionPageDataCopyWithImpl<RouteContributionPageData>(this as RouteContributionPageData, _$identity);



@override
bool operator ==(Object other) {
  final _this = this as RouteContributionPageData;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is RouteContributionPageData&&const DeepCollectionEquality().equals(other.contributions, _this.contributions)&&(identical(other.pageIndex, _this.pageIndex) || other.pageIndex == _this.pageIndex)&&(identical(other.totalPages, _this.totalPages) || other.totalPages == _this.totalPages)&&(identical(other.totalElements, _this.totalElements) || other.totalElements == _this.totalElements));
}


@override
int get hashCode {
  final _this = this as RouteContributionPageData;
  return Object.hash(runtimeType,const DeepCollectionEquality().hash(_this.contributions),_this.pageIndex,_this.totalPages,_this.totalElements);
}

@override
String toString() {
  final _this = this as RouteContributionPageData;
  return 'RouteContributionPageData(contributions: ${_this.contributions}, pageIndex: ${_this.pageIndex}, totalPages: ${_this.totalPages}, totalElements: ${_this.totalElements})';
}


}

/// @nodoc
abstract mixin class $RouteContributionPageDataCopyWith<$Res>  {
  factory $RouteContributionPageDataCopyWith(RouteContributionPageData value, $Res Function(RouteContributionPageData) _then) = _$RouteContributionPageDataCopyWithImpl;
@useResult
$Res call({
@JsonKey(name: 'content') List<RouteContribution> contributions,@JsonKey(name: 'pageIndex') int pageIndex,@JsonKey(name: 'totalPages') int totalPages,@JsonKey(name: 'totalElements') int totalElements
});




}
/// @nodoc
class _$RouteContributionPageDataCopyWithImpl<$Res>
    implements $RouteContributionPageDataCopyWith<$Res> {
  _$RouteContributionPageDataCopyWithImpl(this._self, this._then);

  final RouteContributionPageData _self;
  final $Res Function(RouteContributionPageData) _then;

/// Create a copy of RouteContributionPageData
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? contributions = null,Object? pageIndex = null,Object? totalPages = null,Object? totalElements = null,}) {
  return _then(RouteContributionPageData(
contributions: null == contributions ? _self.contributions : contributions // ignore: cast_nullable_to_non_nullable
as List<RouteContribution>,pageIndex: null == pageIndex ? _self.pageIndex : pageIndex // ignore: cast_nullable_to_non_nullable
as int,totalPages: null == totalPages ? _self.totalPages : totalPages // ignore: cast_nullable_to_non_nullable
as int,totalElements: null == totalElements ? _self.totalElements : totalElements // ignore: cast_nullable_to_non_nullable
as int,
  ));
}

}


/// Adds pattern-matching-related methods to [RouteContributionPageData].
extension RouteContributionPageDataPatterns on RouteContributionPageData {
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

@optionalTypeArgs TResult maybeMap<TResult extends Object?>(TResult Function( _RouteContributionPageData value)?  $default,{required TResult orElse(),}){
final _that = this;
switch (_that) {
case _RouteContributionPageData() when $default != null:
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

@optionalTypeArgs TResult map<TResult extends Object?>(TResult Function( _RouteContributionPageData value)  $default,){
final _that = this;
switch (_that) {
case _RouteContributionPageData():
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

@optionalTypeArgs TResult? mapOrNull<TResult extends Object?>(TResult? Function( _RouteContributionPageData value)?  $default,){
final _that = this;
switch (_that) {
case _RouteContributionPageData() when $default != null:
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

@optionalTypeArgs TResult maybeWhen<TResult extends Object?>(TResult Function(@JsonKey(name: 'content')  List<RouteContribution> contributions, @JsonKey(name: 'pageIndex')  int pageIndex, @JsonKey(name: 'totalPages')  int totalPages, @JsonKey(name: 'totalElements')  int totalElements)?  $default,{required TResult orElse(),}) {final _that = this;
switch (_that) {
case _RouteContributionPageData() when $default != null:
return $default(_that.contributions,_that.pageIndex,_that.totalPages,_that.totalElements);case _:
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

@optionalTypeArgs TResult when<TResult extends Object?>(TResult Function(@JsonKey(name: 'content')  List<RouteContribution> contributions, @JsonKey(name: 'pageIndex')  int pageIndex, @JsonKey(name: 'totalPages')  int totalPages, @JsonKey(name: 'totalElements')  int totalElements)  $default,) {final _that = this;
switch (_that) {
case _RouteContributionPageData():
return $default(_that.contributions,_that.pageIndex,_that.totalPages,_that.totalElements);case _:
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

@optionalTypeArgs TResult? whenOrNull<TResult extends Object?>(TResult? Function(@JsonKey(name: 'content')  List<RouteContribution> contributions, @JsonKey(name: 'pageIndex')  int pageIndex, @JsonKey(name: 'totalPages')  int totalPages, @JsonKey(name: 'totalElements')  int totalElements)?  $default,) {final _that = this;
switch (_that) {
case _RouteContributionPageData() when $default != null:
return $default(_that.contributions,_that.pageIndex,_that.totalPages,_that.totalElements);case _:
  return null;

}
}

}

/// @nodoc


class _RouteContributionPageData implements RouteContributionPageData {
  const _RouteContributionPageData({@JsonKey(name: 'content') required  List<RouteContribution> contributions, @JsonKey(name: 'pageIndex') required this.pageIndex, @JsonKey(name: 'totalPages') required this.totalPages, @JsonKey(name: 'totalElements') required this.totalElements}): _contributions = contributions;
  

 final  List<RouteContribution> _contributions;
@override@JsonKey(name: 'content') List<RouteContribution> get contributions {
  if (_contributions is EqualUnmodifiableListView) return _contributions;
  // ignore: implicit_dynamic_type
  return EqualUnmodifiableListView(_contributions);
}

@override@JsonKey(name: 'pageIndex') final  int pageIndex;
@override@JsonKey(name: 'totalPages') final  int totalPages;
@override@JsonKey(name: 'totalElements') final  int totalElements;

/// Create a copy of RouteContributionPageData
/// with the given fields replaced by the non-null parameter values.
@override @JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
_$RouteContributionPageDataCopyWith<_RouteContributionPageData> get copyWith => __$RouteContributionPageDataCopyWithImpl<_RouteContributionPageData>(this, _$identity);



@override
bool operator ==(Object other) {
    return identical(this, other) || (other.runtimeType == runtimeType&&other is _RouteContributionPageData&&const DeepCollectionEquality().equals(other.contributions, _contributions)&&(identical(other.pageIndex, pageIndex) || other.pageIndex == pageIndex)&&(identical(other.totalPages, totalPages) || other.totalPages == totalPages)&&(identical(other.totalElements, totalElements) || other.totalElements == totalElements));
}


@override
int get hashCode {
    return Object.hash(runtimeType,const DeepCollectionEquality().hash(_contributions),pageIndex,totalPages,totalElements);
}

@override
String toString() {
    return 'RouteContributionPageData(contributions: $contributions, pageIndex: $pageIndex, totalPages: $totalPages, totalElements: $totalElements)';
}


}

/// @nodoc
abstract mixin class _$RouteContributionPageDataCopyWith<$Res> implements $RouteContributionPageDataCopyWith<$Res> {
  factory _$RouteContributionPageDataCopyWith(_RouteContributionPageData value, $Res Function(_RouteContributionPageData) _then) = __$RouteContributionPageDataCopyWithImpl;
@override @useResult
$Res call({
@JsonKey(name: 'content') List<RouteContribution> contributions,@JsonKey(name: 'pageIndex') int pageIndex,@JsonKey(name: 'totalPages') int totalPages,@JsonKey(name: 'totalElements') int totalElements
});




}
/// @nodoc
class __$RouteContributionPageDataCopyWithImpl<$Res>
    implements _$RouteContributionPageDataCopyWith<$Res> {
  __$RouteContributionPageDataCopyWithImpl(this._self, this._then);

  final _RouteContributionPageData _self;
  final $Res Function(_RouteContributionPageData) _then;

/// Create a copy of RouteContributionPageData
/// with the given fields replaced by the non-null parameter values.
@override @pragma('vm:prefer-inline') $Res call({Object? contributions = null,Object? pageIndex = null,Object? totalPages = null,Object? totalElements = null,}) {
  return _then(_RouteContributionPageData(
contributions: null == contributions ? _self._contributions : contributions // ignore: cast_nullable_to_non_nullable
as List<RouteContribution>,pageIndex: null == pageIndex ? _self.pageIndex : pageIndex // ignore: cast_nullable_to_non_nullable
as int,totalPages: null == totalPages ? _self.totalPages : totalPages // ignore: cast_nullable_to_non_nullable
as int,totalElements: null == totalElements ? _self.totalElements : totalElements // ignore: cast_nullable_to_non_nullable
as int,
  ));
}


}

// dart format on
