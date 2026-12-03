import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

import '../models/favorite_place.dart';
import 'profile_card.dart';

class FavoritePlaceTile extends StatelessWidget {
  const FavoritePlaceTile({
    super.key,
    required this.place,
    required this.onEdit,
    required this.onDelete,
  });

  final FavoritePlace place;
  final VoidCallback? onEdit;
  final VoidCallback? onDelete;

  IconData get _icon => switch (place.type) {
    FavoritePlaceType.home => Icons.home_outlined,
    FavoritePlaceType.work => Icons.work_outline,
    FavoritePlaceType.other => Icons.star_outline,
  };

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final coordinates =
        '${place.location.latitude.toStringAsFixed(6)}, '
        '${place.location.longitude.toStringAsFixed(6)}';

    return ProfileCard(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
      child: Row(
        children: [
          _CircleIcon(
            icon: _icon,
            iconColor: theme.colorScheme.primary,
            backgroundColor: theme.colorScheme.primary.withValues(alpha: 0.12),
            size: 44,
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  place.name,
                  textAlign: TextAlign.start,
                  style: theme.textTheme.titleSmall?.copyWith(
                    color: colors.primaryText,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 2),
                Text(
                  '${l10n.locationLabel}: $coordinates',
                  textAlign: TextAlign.start,
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: colors.secondaryText,
                  ),
                ),
              ],
            ),
          ),
          _CircleIcon(
            icon: Icons.edit_outlined,
            iconColor: colors.secondaryText,
            backgroundColor: theme.colorScheme.surfaceContainerHighest,
            size: 38,
            onTap: onEdit,
          ),
          const SizedBox(width: 8),
          _CircleIcon(
            icon: Icons.delete_outline,
            iconColor: theme.colorScheme.error,
            backgroundColor: theme.colorScheme.error.withValues(alpha: 0.12),
            size: 38,
            onTap: onDelete,
          ),
        ],
      ),
    );
  }
}

class _CircleIcon extends StatelessWidget {
  const _CircleIcon({
    required this.icon,
    required this.iconColor,
    required this.backgroundColor,
    required this.size,
    this.onTap,
  });

  final IconData icon;
  final Color iconColor;
  final Color backgroundColor;
  final double size;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: backgroundColor,
      shape: const CircleBorder(),
      child: InkWell(
        customBorder: const CircleBorder(),
        onTap: onTap,
        child: SizedBox(
          width: size,
          height: size,
          child: Icon(icon, size: size * 0.5, color: iconColor),
        ),
      ),
    );
  }
}
