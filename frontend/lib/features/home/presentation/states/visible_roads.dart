import 'package:freezed_annotation/freezed_annotation.dart';
import 'package:frontend/features/home/domain/entities/road.dart';

part 'visible_roads.freezed.dart';

@freezed
class const VisibleRoads({required final List<Road> roads}) with _$VisibleRoads;
