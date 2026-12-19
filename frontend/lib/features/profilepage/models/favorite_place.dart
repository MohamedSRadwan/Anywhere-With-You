import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

class FavoritePlace {
  const FavoritePlace({
    required this.id,
    required this.name,
    required this.location,
  });

  final String id;
  final String name;
  final GeoPoint location;

  factory FavoritePlace.fromJson(Map<String, dynamic> json) {
    final id = json['id'];
    final name = json['name'];
    final location = json['location'];

    if (id is! String ||
        name is! String ||
        location is! Map ||
        location['x'] is! num ||
        location['y'] is! num) {
      throw const FormatException('Invalid favorite-place response');
    }

    final longitude = (location['x'] as num).toDouble();
    final latitude = (location['y'] as num).toDouble();
    if (!longitude.isFinite ||
        !latitude.isFinite ||
        longitude < -180 ||
        longitude > 180 ||
        latitude < -90 ||
        latitude > 90) {
      throw const FormatException('Invalid favorite-place coordinates');
    }

    return FavoritePlace(
      id: id,
      name: name,
      location: GeoPoint(latitude: latitude, longitude: longitude),
    );
  }

  Map<String, dynamic> toRequestJson() => {
    'name': name,
    'location': {'x': location.longitude, 'y': location.latitude},
  };
}
