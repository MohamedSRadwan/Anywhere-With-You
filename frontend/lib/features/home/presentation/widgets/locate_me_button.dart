import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/location_providers.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

class LocateMeButton extends ConsumerWidget {
  const LocateMeButton({super.key, required this.onPressed});

  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final isLocating = ref.watch(
      currentLocationProvider.select((state) => state.isLoading),
    );

    return FloatingActionButton(
      heroTag: 'locate_me',
      tooltip: AppLocalizations.of(context)!.locateMe,
      onPressed: isLocating ? null : onPressed,
      child: isLocating
          ? const SizedBox(
              width: 24,
              height: 24,
              child: CircularProgressIndicator(strokeWidth: 2.5),
            )
          : const Icon(Icons.my_location),
    );
  }
}
