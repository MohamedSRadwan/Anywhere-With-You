import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../data/profile_repository.dart';
import '../models/favorite_place.dart';
import '../presentation/profile_view_model.dart';
import 'favorite_place_dialog.dart';
import 'favorite_place_tile.dart';

class FavoritePlacesSection extends ConsumerWidget {
  const FavoritePlacesSection({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final places = ref.watch(profileViewModelProvider);
    final profileState = places.asData?.value;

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
        places.when(
          loading: () => const Center(child: CircularProgressIndicator()),
          error: (error, stackTrace) => Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(l10n.favoritePlacesLoadFailed),
              TextButton(
                onPressed: () => ref.invalidate(profileViewModelProvider),
                child: Text(l10n.retry),
              ),
            ],
          ),
          data: (state) => Column(
            children: [
              for (final place in state.favoritePlaces) ...[
                FavoritePlaceTile(
                  place: place,
                  onEdit: state.isMutating
                      ? null
                      : () => _editPlace(context, ref, place),
                  onDelete: state.isMutating
                      ? null
                      : () => _deletePlace(context, ref, place),
                ),
                const SizedBox(height: 12),
              ],
              if (state.totalPages > 1)
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    IconButton(
                      tooltip: MaterialLocalizations.of(context)
                          .previousPageTooltip,
                      onPressed: state.isMutating || state.page == 0
                          ? null
                          : () => ref
                                .read(profileViewModelProvider.notifier)
                                .previousPage(),
                      icon: const Icon(Icons.chevron_left),
                    ),
                    Text(l10n.pageOfTotal(state.page + 1, state.totalPages)),
                    IconButton(
                      tooltip: MaterialLocalizations.of(context)
                          .nextPageTooltip,
                      onPressed:
                          state.isMutating || state.page + 1 >= state.totalPages
                          ? null
                          : () => ref
                                .read(profileViewModelProvider.notifier)
                                .nextPage(),
                      icon: const Icon(Icons.chevron_right),
                    ),
                  ],
                ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        SizedBox(
          width: double.infinity,
          child: OutlinedButton.icon(
            onPressed: profileState == null || profileState.isMutating
                ? null
                : () => _addPlace(context, ref),
            icon: const Icon(Icons.add, size: 20),
            label: profileState?.isMutating ?? false
                ? const SizedBox(
                    width: 18,
                    height: 18,
                    child: CircularProgressIndicator(strokeWidth: 2),
                  )
                : Text(
                    l10n.addPlace,
                    style: const TextStyle(fontWeight: FontWeight.w700),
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

  Future<void> _addPlace(BuildContext context, WidgetRef ref) async {
    final place = await FavoritePlaceDialog.show(context);
    if (place == null) return;
    try {
      await ref.read(profileViewModelProvider.notifier).addPlace(place);
    } on ProfileUnauthorizedException {
      return;
    } catch (_) {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            content: Text(
              AppLocalizations.of(context)!.favoritePlacesUpdateFailed,
            ),
          ),
        );
    }
  }

  Future<void> _editPlace(
    BuildContext context,
    WidgetRef ref,
    FavoritePlace place,
  ) async {
    final updatedPlace = await FavoritePlaceDialog.show(
      context,
      initialPlace: place,
    );
    if (updatedPlace == null) return;
    try {
      await ref.read(profileViewModelProvider.notifier).editPlace(updatedPlace);
    } on ProfileUnauthorizedException {
      return;
    } catch (_) {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            content: Text(
              AppLocalizations.of(context)!.favoritePlacesUpdateFailed,
            ),
          ),
        );
    }
  }

  Future<void> _deletePlace(
    BuildContext context,
    WidgetRef ref,
    FavoritePlace place,
  ) async {
    try {
      await ref.read(profileViewModelProvider.notifier).deletePlace(place);
    } on ProfileUnauthorizedException {
      return;
    } catch (_) {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            content: Text(
              AppLocalizations.of(context)!.favoritePlacesUpdateFailed,
            ),
          ),
        );
    }
  }
}
