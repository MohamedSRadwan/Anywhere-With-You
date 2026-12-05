// lib/features/profilepage/widgets/edit_username_dialog.dart
import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

import '../data/profile_repository.dart';
import '../presentation/user_profile_provider.dart';

enum EditUsernameResult { saved, sessionExpired }

class EditUsernameDialog extends ConsumerStatefulWidget {
  const EditUsernameDialog({super.key, required this.initialUsername});

  final String initialUsername;

  /// Resolves to null when the user cancels.
  static Future<EditUsernameResult?> show(
    BuildContext context,
    String initialUsername,
  ) {
    return showDialog<EditUsernameResult>(
      context: context,
      barrierDismissible: false,
      builder: (_) => EditUsernameDialog(initialUsername: initialUsername),
    );
  }

  @override
  ConsumerState<EditUsernameDialog> createState() => _EditUsernameDialogState();
}

class _EditUsernameDialogState extends ConsumerState<EditUsernameDialog> {
  late final TextEditingController _controller = TextEditingController(
    text: widget.initialUsername,
  );
  final _formKey = GlobalKey<FormState>();
  bool _saving = false;
  bool _failed = false;

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  String? _validate(String? value) {
    if ((value ?? '').trim().isEmpty) {
      return AppLocalizations.of(context)!.enterUsername;
    }
    return null;
  }

  Future<void> _save() async {
    if (_saving || !_formKey.currentState!.validate()) return;

    final username = _controller.text.trim();
    if (username == widget.initialUsername) {
      Navigator.of(context).pop();
      return;
    }

    setState(() {
      _saving = true;
      _failed = false;
    });

    try {
      await ref.read(userProfileProvider.notifier).updateUsername(username);
      if (mounted) Navigator.of(context).pop(EditUsernameResult.saved);
    } on ProfileUnauthorizedException {
      if (mounted) {
        Navigator.of(context).pop(EditUsernameResult.sessionExpired);
      }
    } catch (_) {
      if (mounted) {
        setState(() {
          _saving = false;
          _failed = true;
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;

    return AlertDialog(
      title: Text(l10n.editProfile),
      content: Form(
        key: _formKey,
        child: TextFormField(
          controller: _controller,
          autofocus: true,
          enabled: !_saving,
          maxLength: 100,
          textInputAction: TextInputAction.done,
          validator: _validate,
          onFieldSubmitted: (_) => _save(),
          decoration: InputDecoration(
            labelText: l10n.username,
            errorText: _failed ? l10n.profileUpdateFailed : null,
          ),
        ),
      ),
      actions: [
        TextButton(
          onPressed: _saving ? null : () => Navigator.of(context).pop(),
          child: Text(l10n.cancel),
        ),
        FilledButton(
          onPressed: _saving ? null : _save,
          child: _saving
              ? const SizedBox(
                  width: 18,
                  height: 18,
                  child: CircularProgressIndicator(strokeWidth: 2),
                )
              : Text(l10n.save),
        ),
      ],
    );
  }
}
