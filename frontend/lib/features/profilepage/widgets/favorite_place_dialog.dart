import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

import '../models/favorite_place.dart';

class FavoritePlaceDialog extends StatefulWidget {
  const FavoritePlaceDialog({super.key, this.initialPlace});

  final FavoritePlace? initialPlace;

  static Future<FavoritePlace?> show(
    BuildContext context, {
    FavoritePlace? initialPlace,
  }) {
    return showDialog<FavoritePlace>(
      context: context,
      builder: (_) => FavoritePlaceDialog(initialPlace: initialPlace),
    );
  }

  @override
  State<FavoritePlaceDialog> createState() => _FavoritePlaceDialogState();
}

class _FavoritePlaceDialogState extends State<FavoritePlaceDialog> {
  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _nameController;
  late final TextEditingController _latitudeController;
  late final TextEditingController _longitudeController;
  late FavoritePlaceType _type;

  @override
  void initState() {
    super.initState();
    _nameController = TextEditingController(
      text: widget.initialPlace?.name ?? '',
    );
    _latitudeController = TextEditingController(
      text: widget.initialPlace?.location.latitude.toString() ?? '',
    );
    _longitudeController = TextEditingController(
      text: widget.initialPlace?.location.longitude.toString() ?? '',
    );
    _type = widget.initialPlace?.type ?? FavoritePlaceType.other;
  }

  @override
  void dispose() {
    _nameController.dispose();
    _latitudeController.dispose();
    _longitudeController.dispose();
    super.dispose();
  }

  void _save() {
    if (!_formKey.currentState!.validate()) return;
    Navigator.of(context).pop(
      FavoritePlace(
        id: widget.initialPlace?.id ?? '',
        name: _nameController.text.trim(),
        location: GeoPoint(
          latitude: double.parse(_latitudeController.text.trim()),
          longitude: double.parse(_longitudeController.text.trim()),
        ),
        type: _type,
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;

    return AlertDialog(
      title: Text(
        widget.initialPlace == null ? l10n.addPlace : l10n.editFavoritePlace,
      ),
      scrollable: true,
      content: Form(
        key: _formKey,
        child: Column(
          mainAxisSize: MainAxisSize.min,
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
            TextFormField(
              controller: _latitudeController,
              keyboardType: const TextInputType.numberWithOptions(
                decimal: true,
                signed: true,
              ),
              validator: (value) {
                final text = (value ?? '').trim();
                if (text.isEmpty) return l10n.favoritePlaceLatitudeRequired;
                final latitude = double.tryParse(text);
                if (latitude == null ||
                    !latitude.isFinite ||
                    latitude < -90 ||
                    latitude > 90) {
                  return l10n.favoritePlaceLatitudeInvalid;
                }
                return null;
              },
              decoration: InputDecoration(
                labelText: l10n.favoritePlaceLatitude,
              ),
            ),
            TextFormField(
              controller: _longitudeController,
              keyboardType: const TextInputType.numberWithOptions(
                decimal: true,
                signed: true,
              ),
              validator: (value) {
                final text = (value ?? '').trim();
                if (text.isEmpty) return l10n.favoritePlaceLongitudeRequired;
                final longitude = double.tryParse(text);
                if (longitude == null ||
                    !longitude.isFinite ||
                    longitude < -180 ||
                    longitude > 180) {
                  return l10n.favoritePlaceLongitudeInvalid;
                }
                return null;
              },
              decoration: InputDecoration(
                labelText: l10n.favoritePlaceLongitude,
              ),
            ),
            DropdownButtonFormField<FavoritePlaceType>(
              initialValue: _type,
              decoration: InputDecoration(labelText: l10n.favoritePlaceType),
              items: [
                for (final type in FavoritePlaceType.values)
                  DropdownMenuItem(
                    value: type,
                    child: Text(switch (type) {
                      FavoritePlaceType.home => l10n.home,
                      FavoritePlaceType.work => l10n.favoritePlaceWork,
                      FavoritePlaceType.other => l10n.favoritePlaceOther,
                    }),
                  ),
              ],
              onChanged: (type) {
                if (type != null) setState(() => _type = type);
              },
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
