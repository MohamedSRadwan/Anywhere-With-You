import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/contribute/data/models/fare_change_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/route_suggestion_draft.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/contribute_providers.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

/// Modal bottom sheet for suggesting an updated fare for a route.
class SuggestFareChangeSheet extends ConsumerStatefulWidget {
  const SuggestFareChangeSheet({super.key});

  static Future<bool?> show(BuildContext context) {
    return showModalBottomSheet<bool>(
      context: context,
      isScrollControlled: true,
      useSafeArea: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (_) => const SuggestFareChangeSheet(),
    );
  }

  @override
  ConsumerState<SuggestFareChangeSheet> createState() =>
      _SuggestFareChangeSheetState();
}

class _SuggestFareChangeSheetState
    extends ConsumerState<SuggestFareChangeSheet> {
  final _formKey = GlobalKey<FormState>();
  final _routeController = TextEditingController();
  final _fareController = TextEditingController();
  final _noteController = TextEditingController();
  VehicleType _vehicleType = VehicleType.microbus;
  bool _submitting = false;

  @override
  void dispose() {
    _routeController.dispose();
    _fareController.dispose();
    _noteController.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (!(_formKey.currentState?.validate() ?? false)) return;
    final parsedFare = double.tryParse(_fareController.text.trim()) ?? 0;

    setState(() => _submitting = true);
    await ref
        .read(myContributionsProvider.notifier)
        .submitFareChange(
          FareChangeDraft(
            routeOrRoadName: _routeController.text.trim(),
            vehicleType: _vehicleType,
            newFareEgp: parsedFare,
            note: _noteController.text.trim().isEmpty
                ? null
                : _noteController.text.trim(),
          ),
        );

    if (mounted) {
      Navigator.of(context).pop(true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final bottomInset = MediaQuery.viewInsetsOf(context).bottom;

    final vehicles = [
      (VehicleType.microbus, l10n.vehicleMicrobus),
      (VehicleType.minivan, l10n.vehicleMinivan),
      (VehicleType.bus, l10n.vehicleBus),
    ];

    return Container(
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: const BorderRadius.vertical(top: Radius.circular(24)),
      ),
      padding: EdgeInsets.fromLTRB(20, 12, 20, 24 + bottomInset),
      child: SingleChildScrollView(
        child: Form(
          key: _formKey,
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Center(
                child: Container(
                  width: 40,
                  height: 4,
                  decoration: BoxDecoration(
                    color: colors.inputBorder,
                    borderRadius: BorderRadius.circular(999),
                  ),
                ),
              ),
              const SizedBox(height: 18),
              Text(
                l10n.suggestFareTitle,
                textAlign: TextAlign.start,
                style: theme.textTheme.headlineSmall?.copyWith(
                  fontSize: 20,
                  fontWeight: FontWeight.w700,
                  color: colors.primaryText,
                ),
              ),
              const SizedBox(height: 16),
              _SheetLabel(label: l10n.routeOrRoadLabel),
              const SizedBox(height: 8),
              TextFormField(
                controller: _routeController,
                textInputAction: TextInputAction.next,
                decoration: InputDecoration(hintText: l10n.routeOrRoadHint),
                validator: (value) => value == null || value.trim().isEmpty
                    ? l10n.validationRequiredField
                    : null,
              ),
              const SizedBox(height: 16),
              Wrap(
                spacing: 10,
                runSpacing: 10,
                children: [
                  for (final (vehicle, label) in vehicles)
                    _VehicleChip(
                      label: label,
                      selected: _vehicleType == vehicle,
                      onTap: () => setState(() => _vehicleType = vehicle),
                    ),
                ],
              ),
              const SizedBox(height: 16),
              _SheetLabel(label: l10n.newFareEgpLabel),
              const SizedBox(height: 8),
              TextFormField(
                controller: _fareController,
                keyboardType: const TextInputType.numberWithOptions(
                  decimal: true,
                ),
                textInputAction: TextInputAction.next,
                decoration: const InputDecoration(hintText: '7'),
                validator: (value) {
                  final parsed = double.tryParse((value ?? '').trim());
                  if (parsed == null || parsed <= 0) {
                    return l10n.validationValidFare;
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),
              _SheetLabel(label: l10n.optionalNoteLabel),
              const SizedBox(height: 8),
              TextFormField(
                controller: _noteController,
                minLines: 2,
                maxLines: 3,
                decoration: InputDecoration(hintText: l10n.optionalNoteHint),
              ),
              const SizedBox(height: 20),
              SizedBox(
                height: 54,
                child: FilledButton(
                  onPressed: _submitting ? null : _submit,
                  style: FilledButton.styleFrom(
                    backgroundColor: colors.accent,
                    foregroundColor: colors.onAccent,
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(14),
                    ),
                  ),
                  child: _submitting
                      ? SizedBox(
                          width: 22,
                          height: 22,
                          child: CircularProgressIndicator(
                            strokeWidth: 2.2,
                            color: colors.onAccent,
                          ),
                        )
                      : Text(l10n.submitFareChangeButton),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _SheetLabel extends StatelessWidget {
  const _SheetLabel({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Text(
      label,
      textAlign: TextAlign.start,
      style: TextStyle(
        fontSize: 14,
        fontWeight: FontWeight.w600,
        color: colors.primaryText,
      ),
    );
  }
}

class _VehicleChip extends StatelessWidget {
  const _VehicleChip({
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;

    return Material(
      color: selected ? theme.colorScheme.primary : colors.surface,
      borderRadius: BorderRadius.circular(999),
      child: InkWell(
        borderRadius: BorderRadius.circular(999),
        onTap: onTap,
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(999),
            border: selected ? null : Border.all(color: colors.inputBorder),
          ),
          child: Text(
            label,
            style: TextStyle(
              fontSize: 13,
              fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
              color: selected
                  ? theme.colorScheme.onPrimary
                  : colors.primaryText,
            ),
          ),
        ),
      ),
    );
  }
}
