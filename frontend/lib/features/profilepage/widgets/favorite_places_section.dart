import 'package:material_ui/material_ui.dart';
import 'package:frontend/core/themes/app_theme_colors.dart';
import 'package:frontend/localization/app_localizations.dart';
import '../models/favorite_place.dart';
import 'favorite_place_tile.dart';

class FavoritePlacesSection extends StatelessWidget {
  const FavoritePlacesSection({
    super.key,
    required this.places,
    required this.onAdd,
    required this.onEdit,
    required this.onDelete,
  });

  final List<FavoritePlace> places;
  final VoidCallback onAdd;
  final ValueChanged<FavoritePlace> onEdit;
  final ValueChanged<FavoritePlace> onDelete;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          l10n.favoritePlaces,
          textAlign: TextAlign.right,
          style: theme.textTheme.titleLarge?.copyWith(
            color: colors.primaryText,
            fontWeight: FontWeight.w700,
          ),
        ),
        const SizedBox(height: 12),
        for (final place in places) ...[
          FavoritePlaceTile(
            place: place,
            onEdit: () => onEdit(place),
            onDelete: () => onDelete(place),
          ),
          const SizedBox(height: 12),
        ],
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: onAdd,
            icon: const Icon(Icons.add, size: 20),
            label: Text(
              l10n.addPlace,
              style: TextStyle(fontWeight: FontWeight.w700),
            ),
            style: OutlinedButton.styleFrom(
              padding: const EdgeInsets.symmetric(vertical: 16),
              side: BorderSide(color: colors.outlinedButtonBorder),
              foregroundColor: colors.outlinedButtonForeground,
            ),
          ),
        ),
      ],
    );
  }
}
