enum FavoritePlaceType {
  home,
  work,
  other;

  String get apiValue => name.toUpperCase();

  static FavoritePlaceType fromApiValue(String value) {
    return FavoritePlaceType.values.firstWhere(
      (type) => type.apiValue == value,
      orElse: () => FavoritePlaceType.other,
    );
  }
}

class FavoritePlace {
  const FavoritePlace({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.type,
  });

  final String id;
  final String title;
  final String subtitle;
  final FavoritePlaceType type;

  Map<String, dynamic> toRequestJson() => {
    'title': title,
    'subtitle': subtitle,
    'type': type.apiValue,
  };
}
