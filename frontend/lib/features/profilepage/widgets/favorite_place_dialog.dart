import 'package:material_ui/material_ui.dart';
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
  late final TextEditingController _titleController;
  late final TextEditingController _subtitleController;
  late FavoritePlaceType _type;

  @override
  void initState() {
    super.initState();
    _titleController = TextEditingController(
      text: widget.initialPlace?.title ?? '',
    );
    _subtitleController = TextEditingController(
      text: widget.initialPlace?.subtitle ?? '',
    );
    _type = widget.initialPlace?.type ?? FavoritePlaceType.other;
  }

  @override
  void dispose() {
    _titleController.dispose();
    _subtitleController.dispose();
    super.dispose();
  }

  void _save() {
    if (!_formKey.currentState!.validate()) return;
    Navigator.of(context).pop(
      FavoritePlace(
        id: widget.initialPlace?.id ?? '',
        title: _titleController.text.trim(),
        subtitle: _subtitleController.text.trim(),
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
              controller: _titleController,
              autofocus: true,
              maxLength: 80,
              textCapitalization: TextCapitalization.sentences,
              validator: (value) => (value ?? '').trim().isEmpty
                  ? l10n.favoritePlaceNameRequired
                  : null,
              decoration: InputDecoration(labelText: l10n.favoritePlaceName),
            ),
            TextFormField(
              controller: _subtitleController,
              maxLength: 160,
              textCapitalization: TextCapitalization.sentences,
              validator: (value) => (value ?? '').trim().isEmpty
                  ? l10n.favoritePlaceAddressRequired
                  : null,
              decoration: InputDecoration(labelText: l10n.favoritePlaceAddress),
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
