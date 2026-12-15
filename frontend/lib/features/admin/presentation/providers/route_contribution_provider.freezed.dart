// GENERATED CODE - DO NOT MODIFY BY HAND
// coverage:ignore-file
// ignore_for_file: type=lint, type=warning, deprecated_member_use, deprecated_member_use_from_same_package
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'route_contribution_provider.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// dart format off
T _$identity<T>(T value) => value;
/// @nodoc
mixin _$RouteContributionReviewState {

 List<RouteContribution> get contributions; int get pageIndex; int get totalPages; int get totalElements; RouteContributionSort get sort; Set<String> get processingIds;
/// Create a copy of RouteContributionReviewState
/// with the given fields replaced by the non-null parameter values.
@JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
$RouteContributionReviewStateCopyWith<RouteContributionReviewState> get copyWith => _$RouteContributionReviewStateCopyWithImpl<RouteContributionReviewState>(this as RouteContributionReviewState, _$identity);



@override
bool operator ==(Object other) {
  final _this = this as RouteContributionReviewState;
  return identical(this, other) || (other.runtimeType == runtimeType&&other is RouteContributionReviewState&&const DeepCollectionEquality().equals(other.contributions, _this.contributions)&&(identical(other.pageIndex, _this.pageIndex) || other.pageIndex == _this.pageIndex)&&(identical(other.totalPages, _this.totalPages) || other.totalPages == _this.totalPages)&&(identical(other.totalElements, _this.totalElements) || other.totalElements == _this.totalElements)&&(identical(other.sort, _this.sort) || other.sort == _this.sort)&&const DeepCollectionEquality().equals(other.processingIds, _this.processingIds));
}


@override
int get hashCode {
  final _this = this as RouteContributionReviewState;
  return Object.hash(runtimeType,const DeepCollectionEquality().hash(_this.contributions),_this.pageIndex,_this.totalPages,_this.totalElements,_this.sort,const DeepCollectionEquality().hash(_this.processingIds));
}

@override
String toString() {
  final _this = this as RouteContributionReviewState;
  return 'RouteContributionReviewState(contributions: ${_this.contributions}, pageIndex: ${_this.pageIndex}, totalPages: ${_this.totalPages}, totalElements: ${_this.totalElements}, sort: ${_this.sort}, processingIds: ${_this.processingIds})';
}


}

/// @nodoc
abstract mixin class $RouteContributionReviewStateCopyWith<$Res>  {
  factory $RouteContributionReviewStateCopyWith(RouteContributionReviewState value, $Res Function(RouteContributionReviewState) _then) = _$RouteContributionReviewStateCopyWithImpl;
@useResult
$Res call({
 List<RouteContribution> contributions, int pageIndex, int totalPages, int totalElements, RouteContributionSort sort, Set<String> processingIds
});




}
/// @nodoc
class _$RouteContributionReviewStateCopyWithImpl<$Res>
    implements $RouteContributionReviewStateCopyWith<$Res> {
  _$RouteContributionReviewStateCopyWithImpl(this._self, this._then);

  final RouteContributionReviewState _self;
  final $Res Function(RouteContributionReviewState) _then;

/// Create a copy of RouteContributionReviewState
/// with the given fields replaced by the non-null parameter values.
@pragma('vm:prefer-inline') @override $Res call({Object? contributions = null,Object? pageIndex = null,Object? totalPages = null,Object? totalElements = null,Object? sort = null,Object? processingIds = null,}) {
  return _then(RouteContributionReviewState(
contributions: null == contributions ? _self.contributions : contributions // ignore: cast_nullable_to_non_nullable
as List<RouteContribution>,pageIndex: null == pageIndex ? _self.pageIndex : pageIndex // ignore: cast_nullable_to_non_nullable
as int,totalPages: null == totalPages ? _self.totalPages : totalPages // ignore: cast_nullable_to_non_nullable
as int,totalElements: null == totalElements ? _self.totalElements : totalElements // ignore: cast_nullable_to_non_nullable
as int,sort: null == sort ? _self.sort : sort // ignore: cast_nullable_to_non_nullable
as RouteContributionSort,processingIds: null == processingIds ? _self.processingIds : processingIds // ignore: cast_nullable_to_non_nullable
as Set<String>,
  ));
}

}


/// Adds pattern-matching-related methods to [RouteContributionReviewState].
extension RouteContributionReviewStatePatterns on RouteContributionReviewState {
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

@optionalTypeArgs TResult maybeMap<TResult extends Object?>(TResult Function( _RouteContributionReviewState value)?  $default,{required TResult orElse(),}){
final _that = this;
switch (_that) {
case _RouteContributionReviewState() when $default != null:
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

@optionalTypeArgs TResult map<TResult extends Object?>(TResult Function( _RouteContributionReviewState value)  $default,){
final _that = this;
switch (_that) {
case _RouteContributionReviewState():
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

@optionalTypeArgs TResult? mapOrNull<TResult extends Object?>(TResult? Function( _RouteContributionReviewState value)?  $default,){
final _that = this;
switch (_that) {
case _RouteContributionReviewState() when $default != null:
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

@optionalTypeArgs TResult maybeWhen<TResult extends Object?>(TResult Function( List<RouteContribution> contributions,  int pageIndex,  int totalPages,  int totalElements,  RouteContributionSort sort,  Set<String> processingIds)?  $default,{required TResult orElse(),}) {final _that = this;
switch (_that) {
case _RouteContributionReviewState() when $default != null:
return $default(_that.contributions,_that.pageIndex,_that.totalPages,_that.totalElements,_that.sort,_that.processingIds);case _:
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

@optionalTypeArgs TResult when<TResult extends Object?>(TResult Function( List<RouteContribution> contributions,  int pageIndex,  int totalPages,  int totalElements,  RouteContributionSort sort,  Set<String> processingIds)  $default,) {final _that = this;
switch (_that) {
case _RouteContributionReviewState():
return $default(_that.contributions,_that.pageIndex,_that.totalPages,_that.totalElements,_that.sort,_that.processingIds);case _:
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

@optionalTypeArgs TResult? whenOrNull<TResult extends Object?>(TResult? Function( List<RouteContribution> contributions,  int pageIndex,  int totalPages,  int totalElements,  RouteContributionSort sort,  Set<String> processingIds)?  $default,) {final _that = this;
switch (_that) {
case _RouteContributionReviewState() when $default != null:
return $default(_that.contributions,_that.pageIndex,_that.totalPages,_that.totalElements,_that.sort,_that.processingIds);case _:
  return null;

}
}

}

/// @nodoc


class _RouteContributionReviewState implements RouteContributionReviewState {
  const _RouteContributionReviewState({required  List<RouteContribution> contributions, required this.pageIndex, required this.totalPages, required this.totalElements, this.sort = RouteContributionSort.newest,  Set<String> processingIds = const <String>{}}): _contributions = contributions,_processingIds = processingIds;
  

 final  List<RouteContribution> _contributions;
@override List<RouteContribution> get contributions {
  if (_contributions is EqualUnmodifiableListView) return _contributions;
  // ignore: implicit_dynamic_type
  return EqualUnmodifiableListView(_contributions);
}

@override final  int pageIndex;
@override final  int totalPages;
@override final  int totalElements;
@override@JsonKey() final  RouteContributionSort sort;
 final  Set<String> _processingIds;
@override@JsonKey() Set<String> get processingIds {
  if (_processingIds is EqualUnmodifiableSetView) return _processingIds;
  // ignore: implicit_dynamic_type
  return EqualUnmodifiableSetView(_processingIds);
}


/// Create a copy of RouteContributionReviewState
/// with the given fields replaced by the non-null parameter values.
@override @JsonKey(includeFromJson: false, includeToJson: false)
@pragma('vm:prefer-inline')
_$RouteContributionReviewStateCopyWith<_RouteContributionReviewState> get copyWith => __$RouteContributionReviewStateCopyWithImpl<_RouteContributionReviewState>(this, _$identity);



@override
bool operator ==(Object other) {
    return identical(this, other) || (other.runtimeType == runtimeType&&other is _RouteContributionReviewState&&const DeepCollectionEquality().equals(other.contributions, _contributions)&&(identical(other.pageIndex, pageIndex) || other.pageIndex == pageIndex)&&(identical(other.totalPages, totalPages) || other.totalPages == totalPages)&&(identical(other.totalElements, totalElements) || other.totalElements == totalElements)&&(identical(other.sort, sort) || other.sort == sort)&&const DeepCollectionEquality().equals(other.processingIds, _processingIds));
}


@override
int get hashCode {
    return Object.hash(runtimeType,const DeepCollectionEquality().hash(_contributions),pageIndex,totalPages,totalElements,sort,const DeepCollectionEquality().hash(_processingIds));
}

@override
String toString() {
    return 'RouteContributionReviewState(contributions: $contributions, pageIndex: $pageIndex, totalPages: $totalPages, totalElements: $totalElements, sort: $sort, processingIds: $processingIds)';
}


}

/// @nodoc
abstract mixin class _$RouteContributionReviewStateCopyWith<$Res> implements $RouteContributionReviewStateCopyWith<$Res> {
  factory _$RouteContributionReviewStateCopyWith(_RouteContributionReviewState value, $Res Function(_RouteContributionReviewState) _then) = __$RouteContributionReviewStateCopyWithImpl;
@override @useResult
$Res call({
 List<RouteContribution> contributions, int pageIndex, int totalPages, int totalElements, RouteContributionSort sort, Set<String> processingIds
});




}
/// @nodoc
class __$RouteContributionReviewStateCopyWithImpl<$Res>
    implements _$RouteContributionReviewStateCopyWith<$Res> {
  __$RouteContributionReviewStateCopyWithImpl(this._self, this._then);

  final _RouteContributionReviewState _self;
  final $Res Function(_RouteContributionReviewState) _then;

/// Create a copy of RouteContributionReviewState
/// with the given fields replaced by the non-null parameter values.
@override @pragma('vm:prefer-inline') $Res call({Object? contributions = null,Object? pageIndex = null,Object? totalPages = null,Object? totalElements = null,Object? sort = null,Object? processingIds = null,}) {
  return _then(_RouteContributionReviewState(
contributions: null == contributions ? _self._contributions : contributions // ignore: cast_nullable_to_non_nullable
as List<RouteContribution>,pageIndex: null == pageIndex ? _self.pageIndex : pageIndex // ignore: cast_nullable_to_non_nullable
as int,totalPages: null == totalPages ? _self.totalPages : totalPages // ignore: cast_nullable_to_non_nullable
as int,totalElements: null == totalElements ? _self.totalElements : totalElements // ignore: cast_nullable_to_non_nullable
as int,sort: null == sort ? _self.sort : sort // ignore: cast_nullable_to_non_nullable
as RouteContributionSort,processingIds: null == processingIds ? _self._processingIds : processingIds // ignore: cast_nullable_to_non_nullable
as Set<String>,
  ));
}


}

// dart format on
