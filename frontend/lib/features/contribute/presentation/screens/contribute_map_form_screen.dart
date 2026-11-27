import 'dart:typed_data';

import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/contribute/data/models/route_suggestion_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/terminal_suggestion_draft.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/suggest_route_notifier.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/suggest_terminal_notifier.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/mode_segmented_switcher.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/route_drawing_map_card.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/selectable_type_card.dart';
import 'package:anywhere_with_you/features/contribute/presentation/widgets/terminal_picker_map_card.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';
import 'package:image_picker/image_picker.dart';

/// Unified form screen hosting Draw Route and Suggest Terminal modes.
class ContributeMapFormScreen extends ConsumerStatefulWidget {
  const ContributeMapFormScreen({
    super.key,
    this.initialMode = ContributeMapMode.route,
  });

  final ContributeMapMode initialMode;

  @override
  ConsumerState<ContributeMapFormScreen> createState() =>
      _ContributeMapFormScreenState();
}

class _ContributeMapFormScreenState
    extends ConsumerState<ContributeMapFormScreen> {
  late ContributeMapMode _mode = widget.initialMode;

  // Route form controllers (preserved across tab switches).
  final _routeFormKey = GlobalKey<FormState>();
  final _routeNameController = TextEditingController();
  final _mainRoadController = TextEditingController();
  final _fareController = TextEditingController();
  final _gestureDescController = TextEditingController();
  final _routeNotesController = TextEditingController();
  Uint8List? _gestureImageBytes;
  String? _gestureImageName;

  // Terminal form controllers (preserved across tab switches).
  final _terminalFormKey = GlobalKey<FormState>();
  final _terminalNameController = TextEditingController();
  final _terminalNotesController = TextEditingController();

  @override
  void dispose() {
    _routeNameController.dispose();
    _mainRoadController.dispose();
    _fareController.dispose();
    _gestureDescController.dispose();
    _routeNotesController.dispose();
    _terminalNameController.dispose();
    _terminalNotesController.dispose();
    super.dispose();
  }

  Future<void> _pickHandGesturePhoto() async {
    final picker = ImagePicker();
    final picked = await picker.pickImage(source: ImageSource.gallery);
    if (picked == null || !mounted) return;
    final bytes = await picked.readAsBytes();
    if (!mounted) return;

    ref.read(suggestRouteProvider.notifier).setHandGestureImagePath(picked.path);
    setState(() {
      _gestureImageBytes = bytes;
      _gestureImageName = picked.name;
    });
  }

  void _removeHandGesturePhoto() {
    ref.read(suggestRouteProvider.notifier).setHandGestureImagePath(null);
    setState(() {
      _gestureImageBytes = null;
      _gestureImageName = null;
    });
  }

  Future<void> _saveRoute() async {
    final l10n = AppLocalizations.of(context)!;
    final routeState = ref.read(suggestRouteProvider);

    if (routeState.points.length < 2) {
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(SnackBar(content: Text(l10n.validationMinRoutePoints)));
      return;
    }

    if (!(_routeFormKey.currentState?.validate() ?? false)) return;

    final fare = double.tryParse(_fareController.text.trim()) ?? 0;
    final success = await ref
        .read(suggestRouteProvider.notifier)
        .submit(
          routeName: _routeNameController.text.trim(),
          mainRoad: _mainRoadController.text.trim(),
          fareEgp: fare,
          handGestureDescription: _gestureDescController.text.trim().isEmpty
              ? null
              : _gestureDescController.text.trim(),
          notes: _routeNotesController.text.trim().isEmpty
              ? null
              : _routeNotesController.text.trim(),
        );

    if (success && mounted) {
      context.pushReplacement('/contribute/success');
    }
  }

  Future<void> _saveTerminal() async {
    final l10n = AppLocalizations.of(context)!;
    final terminalState = ref.read(suggestTerminalProvider);

    if (terminalState.selectedLocation == null) {
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(content: Text(l10n.validationPinTerminalRequired)),
        );
      return;
    }

    if (!(_terminalFormKey.currentState?.validate() ?? false)) return;

    final success = await ref
        .read(suggestTerminalProvider.notifier)
        .submit(
          terminalName: _terminalNameController.text.trim(),
          notes: _terminalNotesController.text.trim().isEmpty
              ? null
              : _terminalNotesController.text.trim(),
        );

    if (success && mounted) {
      context.pushReplacement('/contribute/success');
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;

    final isRouteMode = _mode == ContributeMapMode.route;
    final routeSubmitting = ref.watch(
      suggestRouteProvider.select((s) => s.isSubmitting),
    );
    final terminalSubmitting = ref.watch(
      suggestTerminalProvider.select((s) => s.isSubmitting),
    );
    final isSubmitting = isRouteMode ? routeSubmitting : terminalSubmitting;

    return Scaffold(
      body: SafeArea(
        bottom: false,
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
              child: Row(
                children: [
                  Container(
                    width: 40,
                    height: 40,
                    decoration: BoxDecoration(
                      color: colors.surface,
                      shape: BoxShape.circle,
                      border: Border.all(
                        color: colors.inputBorder.withValues(
                          alpha: isDark ? 0.8 : 0.6,
                        ),
                      ),
                      boxShadow: isDark
                          ? null
                          : const [
                              BoxShadow(
                                color: Color(0x0D000000),
                                blurRadius: 8,
                                offset: Offset(0, 2),
                              ),
                            ],
                    ),
                    child: Material(
                      color: Colors.transparent,
                      shape: const CircleBorder(),
                      child: InkWell(
                        customBorder: const CircleBorder(),
                        onTap: () => context.pop(),
                        child: Icon(
                          Icons.arrow_back_ios_new,
                          size: 18,
                          color: colors.primaryText,
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      isRouteMode
                          ? l10n.suggestNewRouteTitle
                          : l10n.suggestTerminalHeader,
                      textAlign: TextAlign.start,
                      style: theme.textTheme.titleLarge?.copyWith(
                        fontSize: 20,
                        fontWeight: FontWeight.w700,
                        color: colors.primaryText,
                      ),
                    ),
                  ),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 20),
              child: ModeSegmentedSwitcher(
                selectedMode: _mode,
                onChanged: (mode) => setState(() => _mode = mode),
              ),
            ),
            const SizedBox(height: 16),
            Expanded(
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(20, 0, 20, 24),
                child: isRouteMode
                    ? _RouteFormBody(
                        formKey: _routeFormKey,
                        routeNameController: _routeNameController,
                        mainRoadController: _mainRoadController,
                        fareController: _fareController,
                        gestureDescController: _gestureDescController,
                        notesController: _routeNotesController,
                        gestureImageBytes: _gestureImageBytes,
                        gestureImageName: _gestureImageName,
                        onPickPhoto: _pickHandGesturePhoto,
                        onRemovePhoto: _removeHandGesturePhoto,
                      )
                    : _TerminalFormBody(
                        formKey: _terminalFormKey,
                        terminalNameController: _terminalNameController,
                        notesController: _terminalNotesController,
                      ),
              ),
            ),
            Container(
              padding: const EdgeInsets.fromLTRB(20, 12, 20, 16),
              decoration: BoxDecoration(
                color: colors.surface,
                border: Border(
                  top: BorderSide(
                    color: colors.inputBorder.withValues(alpha: 0.6),
                  ),
                ),
                boxShadow: isDark
                    ? null
                    : const [
                        BoxShadow(
                          color: Color(0x0A000000),
                          blurRadius: 12,
                          offset: Offset(0, -4),
                        ),
                      ],
              ),
              child: SafeArea(
                top: false,
                child: SizedBox(
                  width: double.infinity,
                  height: 54,
                  child: FilledButton.icon(
                    onPressed: isSubmitting
                        ? null
                        : (isRouteMode ? _saveRoute : _saveTerminal),
                    icon: isSubmitting
                        ? SizedBox(
                            width: 20,
                            height: 20,
                            child: CircularProgressIndicator(
                              strokeWidth: 2.2,
                              color: theme.colorScheme.onPrimary,
                            ),
                          )
                        : const Icon(Icons.save_outlined, size: 20),
                    label: Text(
                      isRouteMode
                          ? l10n.saveRouteButton
                          : l10n.saveTerminalButton,
                    ),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _RouteFormBody extends ConsumerWidget {
  const _RouteFormBody({
    required this.formKey,
    required this.routeNameController,
    required this.mainRoadController,
    required this.fareController,
    required this.gestureDescController,
    required this.notesController,
    required this.gestureImageBytes,
    required this.gestureImageName,
    required this.onPickPhoto,
    required this.onRemovePhoto,
  });

  final GlobalKey<FormState> formKey;
  final TextEditingController routeNameController;
  final TextEditingController mainRoadController;
  final TextEditingController fareController;
  final TextEditingController gestureDescController;
  final TextEditingController notesController;
  final Uint8List? gestureImageBytes;
  final String? gestureImageName;
  final VoidCallback onPickPhoto;
  final VoidCallback onRemovePhoto;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final state = ref.watch(suggestRouteProvider);
    final notifier = ref.read(suggestRouteProvider.notifier);

    final (vehicleName, routeColor) = switch (state.vehicleType) {
      VehicleType.microbus => (l10n.vehicleMicrobus, colors.success),
      VehicleType.minivan => (l10n.vehicleMinivan, colors.warning),
      VehicleType.bus => (l10n.vehicleBus, colors.info),
    };

    return Form(
      key: formKey,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          _SectionHeading(title: l10n.stepVehicleType),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                child: SelectableTypeCard(
                  icon: Icons.directions_bus_outlined,
                  label: l10n.vehicleMicrobus,
                  selected: state.vehicleType == VehicleType.microbus,
                  activeColor: colors.success,
                  activeFill: colors.successContainer,
                  onTap: () => notifier.setVehicleType(VehicleType.microbus),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: SelectableTypeCard(
                  icon: Icons.directions_car_outlined,
                  label: l10n.vehicleMinivan,
                  selected: state.vehicleType == VehicleType.minivan,
                  activeColor: colors.warning,
                  activeFill: colors.warningContainer,
                  onTap: () => notifier.setVehicleType(VehicleType.minivan),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: SelectableTypeCard(
                  icon: Icons.directions_bus_filled_outlined,
                  label: l10n.vehicleBus,
                  selected: state.vehicleType == VehicleType.bus,
                  activeColor: colors.info,
                  activeFill: colors.infoContainer,
                  onTap: () => notifier.setVehicleType(VehicleType.bus),
                ),
              ),
            ],
          ),
          const SizedBox(height: 22),
          _SectionHeading(title: l10n.stepDrawRouteOnMap),
          const SizedBox(height: 12),
          RouteDrawingMapCard(
            points: state.points,
            distanceKm: state.distanceKm,
            routeColor: routeColor,
            onTapPoint: notifier.addPoint,
            onUndo: notifier.undoLastPoint,
            onReverse: notifier.reversePoints,
            onClear: notifier.clearPoints,
          ),
          const SizedBox(height: 22),
          _SectionHeading(title: l10n.stepRouteDetails),
          const SizedBox(height: 12),
          _InputLabel(label: '${l10n.routeNameLabel} *'),
          const SizedBox(height: 8),
          TextFormField(
            controller: routeNameController,
            textInputAction: TextInputAction.next,
            decoration: InputDecoration(hintText: l10n.routeNameHint),
            validator: (value) => value == null || value.trim().isEmpty
                ? l10n.validationRequiredField
                : null,
          ),
          const SizedBox(height: 14),
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                flex: 3,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _InputLabel(label: '${l10n.mainRoadLabel} *'),
                    const SizedBox(height: 8),
                    TextFormField(
                      controller: mainRoadController,
                      textInputAction: TextInputAction.next,
                      decoration: InputDecoration(hintText: l10n.mainRoadHint),
                      validator: (value) =>
                          value == null || value.trim().isEmpty
                          ? l10n.validationRequiredField
                          : null,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                flex: 2,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _InputLabel(label: '${l10n.fareEgpLabel} *'),
                    const SizedBox(height: 8),
                    TextFormField(
                      controller: fareController,
                      keyboardType: const TextInputType.numberWithOptions(
                        decimal: true,
                      ),
                      textInputAction: TextInputAction.next,
                      decoration: const InputDecoration(hintText: '5'),
                      validator: (value) {
                        final parsed = double.tryParse((value ?? '').trim());
                        if (parsed == null || parsed <= 0) {
                          return l10n.validationValidFare;
                        }
                        return null;
                      },
                    ),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 14),
          _InputLabel(label: l10n.howToFlagLabel(vehicleName)),
          const SizedBox(height: 8),
          TextFormField(
            controller: gestureDescController,
            textInputAction: TextInputAction.next,
            decoration: InputDecoration(hintText: l10n.howToFlagHint),
          ),
          const SizedBox(height: 14),
          if (gestureImageBytes == null)
            SizedBox(
              height: 50,
              child: OutlinedButton.icon(
                onPressed: onPickPhoto,
                style: OutlinedButton.styleFrom(
                  backgroundColor: colors.surface,
                  foregroundColor: colors.primaryText,
                  side: BorderSide(color: colors.inputBorder),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
                icon: Icon(
                  Icons.camera_alt_outlined,
                  size: 20,
                  color: colors.secondaryText,
                ),
                label: Text(l10n.uploadHandGesturePhoto),
              ),
            )
          else
            Container(
              padding: const EdgeInsets.all(10),
              decoration: BoxDecoration(
                color: colors.surface,
                borderRadius: BorderRadius.circular(14),
                border: Border.all(color: colors.inputBorder),
              ),
              child: Row(
                children: [
                  ClipRRect(
                    borderRadius: BorderRadius.circular(10),
                    child: Image.memory(
                      gestureImageBytes!,
                      width: 64,
                      height: 64,
                      fit: BoxFit.cover,
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      gestureImageName ?? l10n.photoAttached,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(
                        fontSize: 13,
                        fontWeight: FontWeight.w600,
                        color: colors.primaryText,
                      ),
                    ),
                  ),
                  IconButton(
                    tooltip: l10n.removePhoto,
                    onPressed: onRemovePhoto,
                    icon: Icon(Icons.close, color: colors.secondaryText),
                  ),
                ],
              ),
            ),
          const SizedBox(height: 14),
          _InputLabel(label: l10n.notesPeakHoursLabel),
          const SizedBox(height: 8),
          TextFormField(
            controller: notesController,
            minLines: 2,
            maxLines: 3,
            decoration: InputDecoration(hintText: l10n.notesPeakHoursHint),
          ),
        ],
      ),
    );
  }
}

class _TerminalFormBody extends ConsumerWidget {
  const _TerminalFormBody({
    required this.formKey,
    required this.terminalNameController,
    required this.notesController,
  });

  final GlobalKey<FormState> formKey;
  final TextEditingController terminalNameController;
  final TextEditingController notesController;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final state = ref.watch(suggestTerminalProvider);
    final notifier = ref.read(suggestTerminalProvider.notifier);

    final pinColor = switch (state.terminalType) {
      TerminalType.microbusStop => colors.success,
      TerminalType.minivanStop => colors.warning,
      TerminalType.tuktukStop => colors.tuktuk,
    };

    return Form(
      key: formKey,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          _SectionHeading(title: l10n.stepTerminalType),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                child: SelectableTypeCard(
                  icon: Icons.directions_bus_outlined,
                  label: l10n.terminalMicrobusStop,
                  selected: state.terminalType == TerminalType.microbusStop,
                  activeColor: colors.success,
                  activeFill: colors.successContainer,
                  onTap: () =>
                      notifier.setTerminalType(TerminalType.microbusStop),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: SelectableTypeCard(
                  icon: Icons.directions_car_outlined,
                  label: l10n.terminalMinivanStop,
                  selected: state.terminalType == TerminalType.minivanStop,
                  activeColor: colors.warning,
                  activeFill: colors.warningContainer,
                  onTap: () =>
                      notifier.setTerminalType(TerminalType.minivanStop),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: SelectableTypeCard(
                  icon: Icons.electric_rickshaw_outlined,
                  label: l10n.terminalTuktukStop,
                  selected: state.terminalType == TerminalType.tuktukStop,
                  activeColor: colors.tuktuk,
                  activeFill: colors.tuktukContainer,
                  onTap: () =>
                      notifier.setTerminalType(TerminalType.tuktukStop),
                ),
              ),
            ],
          ),
          const SizedBox(height: 22),
          _SectionHeading(title: l10n.stepPinTerminalOnMap),
          const SizedBox(height: 12),
          TerminalPickerMapCard(
            selectedLocation: state.selectedLocation,
            pinColor: pinColor,
            onSelectLocation: notifier.setLocation,
            onClearLocation: () => notifier.setLocation(null),
          ),
          const SizedBox(height: 22),
          _SectionHeading(title: l10n.stepTerminalDetails),
          const SizedBox(height: 12),
          _InputLabel(label: '${l10n.terminalNameLabel} *'),
          const SizedBox(height: 8),
          TextFormField(
            controller: terminalNameController,
            textInputAction: TextInputAction.next,
            decoration: InputDecoration(hintText: l10n.terminalNameHint),
            validator: (value) => value == null || value.trim().isEmpty
                ? l10n.validationRequiredField
                : null,
          ),
          const SizedBox(height: 14),
          _InputLabel(label: l10n.terminalNotesRoutesLabel),
          const SizedBox(height: 8),
          TextFormField(
            controller: notesController,
            minLines: 2,
            maxLines: 3,
            decoration: InputDecoration(
              hintText: l10n.terminalNotesRoutesHint,
            ),
          ),
        ],
      ),
    );
  }
}

class _SectionHeading extends StatelessWidget {
  const _SectionHeading({required this.title});

  final String title;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Text(
      title,
      textAlign: TextAlign.start,
      style: TextStyle(
        fontSize: 16,
        fontWeight: FontWeight.w700,
        color: colors.primaryText,
      ),
    );
  }
}

class _InputLabel extends StatelessWidget {
  const _InputLabel({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    return Text(
      label,
      textAlign: TextAlign.start,
      style: TextStyle(
        fontSize: 14,
        fontWeight: FontWeight.w500,
        color: colors.primaryText,
      ),
    );
  }
}
