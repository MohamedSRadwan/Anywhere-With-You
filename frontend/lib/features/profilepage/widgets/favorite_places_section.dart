import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../presentation/profile_view_model.dart';
import 'favorite_place_tile.dart';

class FavoritePlacesSection extends ConsumerWidget {
  const FavoritePlacesSection({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final state = ref.watch(profileViewModelProvider);
    final viewModel = ref.read(profileViewModelProvider.notifier);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          l10n.favoritePlaces,
          textAlign: TextAlign.start,
          style: theme.textTheme.titleLarge?.copyWith(
            color: colors.primaryText,
            fontWeight: FontWeight.w700,
          ),
        ),
        const SizedBox(height: 12),
        for (final place in state.favoritePlaces) ...[
          FavoritePlaceTile(
            place: place,
            onEdit: () => viewModel.openEditPlace(place),
            onDelete: () => viewModel.deletePlace(place),
          ),
          const SizedBox(height: 12),
        ],
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: viewModel.openAddPlace,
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
