enum FavoritePlaceType { home, work, other }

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
    'type': type.name,
  };
}
