import 'package:freezed_annotation/freezed_annotation.dart';

part 'gesture.freezed.dart';
part 'gesture.g.dart';

@freezed
abstract class Gesture with _$Gesture {
  const factory Gesture({
    required int id,
    String? url,
    @JsonKey(name: 'contentType') String? contentType,
    @JsonKey(name: 'sizeBytes') int? sizeBytes,
  }) = _Gesture;

  factory Gesture.fromJson(Map<String, dynamic> json) =>
      _$GestureFromJson(json);
}
