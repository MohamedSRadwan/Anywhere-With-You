import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

import '../models/favorite_place.dart';
import 'favorite_place_map_picker.dart';

class FavoritePlaceDialog extends StatefulWidget {
  const FavoritePlaceDialog({
    super.key,
    this.initialPlace,
    this.locationPicker = pickFavoritePlaceLocation,
  });

  final FavoritePlace? initialPlace;

  /// Opens a map so the user can pin the place instead of typing coordinates.
  final FavoritePlaceLocationPicker locationPicker;

  static Future<FavoritePlace?> show(
    BuildContext context, {
    FavoritePlace? initialPlace,
    FavoritePlaceLocationPicker locationPicker = pickFavoritePlaceLocation,
  }) {
    return showDialog<FavoritePlace>(
      context: context,
      builder: (_) => FavoritePlaceDialog(
        initialPlace: initialPlace,
        locationPicker: locationPicker,
      ),
    );
  }

  @override
  State<FavoritePlaceDialog> createState() => _FavoritePlaceDialogState();
}

class _FavoritePlaceDialogState extends State<FavoritePlaceDialog> {
  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _nameController;
  late GeoPoint? _location;
  var _showLocationError = false;

  @override
  void initState() {
    super.initState();
    _nameController = TextEditingController(
      text: widget.initialPlace?.name ?? '',
    );
    _location = widget.initialPlace?.location;
  }

  @override
  void dispose() {
    _nameController.dispose();
    super.dispose();
  }

  Future<void> _pickLocation() async {
    final picked = await widget.locationPicker(
      context,
      initialLocation: _location,
    );
    if (!mounted || picked == null) return;
    setState(() {
      _location = picked;
      _showLocationError = false;
    });
  }

  void _save() {
    final isNameValid = _formKey.currentState!.validate();
    final isLocationValid = _location != null;
    setState(() => _showLocationError = !isLocationValid);
    if (!isNameValid || !isLocationValid) return;

    Navigator.of(context).pop(
      FavoritePlace(
        id: widget.initialPlace?.id ?? '',
        name: _nameController.text.trim(),
        location: _location!,
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final location = _location;

    return AlertDialog(
      title: Text(
        widget.initialPlace == null ? l10n.addPlace : l10n.editFavoritePlace,
      ),
      scrollable: true,
      content: Form(
        key: _formKey,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            TextFormField(
              controller: _nameController,
              autofocus: true,
              maxLength: 80,
              textCapitalization: TextCapitalization.sentences,
              validator: (value) => (value ?? '').trim().isEmpty
                  ? l10n.favoritePlaceNameRequired
                  : null,
              decoration: InputDecoration(labelText: l10n.favoritePlaceName),
            ),
            const SizedBox(height: 8),
            InputDecorator(
              decoration: InputDecoration(
                labelText: l10n.favoritePlaceLocation,
                errorText: _showLocationError
                    ? l10n.favoritePlaceLocationRequired
                    : null,
                contentPadding: const EdgeInsets.symmetric(
                  horizontal: 12,
                  vertical: 10,
                ),
              ),
              child: Row(
                children: [
                  Icon(
                    Icons.place_outlined,
                    size: 20,
                    color: theme.colorScheme.primary,
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Text(
                      location == null
                          ? l10n.favoritePlaceNoLocationSelected
                          : '${location.latitude.toStringAsFixed(6)}, '
                                '${location.longitude.toStringAsFixed(6)}',
                      style: location == null
                          ? TextStyle(color: theme.hintColor)
                          : null,
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 10),
            OutlinedButton.icon(
              onPressed: _pickLocation,
              icon: const Icon(Icons.map_outlined, size: 20),
              label: Text(
                location == null
                    ? l10n.favoritePlacePickOnMap
                    : l10n.favoritePlaceChangeLocation,
              ),
            ),
          ],
        ),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.of(context).pop(),
          child: Text(l10n.cancel),
        ),
        FilledButton(onPressed: _save, child: Text(l10n.save)),
      ],
    );
  }
}
