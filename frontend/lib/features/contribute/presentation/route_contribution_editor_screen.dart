import 'dart:async';

import 'package:anywhere_with_you/features/contribute/data/route_editor_repository.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:dio/dio.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

class RouteContributionEditorScreen extends ConsumerStatefulWidget {
  const RouteContributionEditorScreen({super.key});

  @override
  ConsumerState<RouteContributionEditorScreen> createState() =>
      _RouteContributionEditorScreenState();
}

class _RouteContributionEditorScreenState
    extends ConsumerState<RouteContributionEditorScreen> {
  static const _initialCenter = LatLng(31.206494942391885, 29.925076386251106);

  final _mapController = MapController();
  final _formKey = GlobalKey<FormState>();
  final _titleEnController = TextEditingController();
  final _titleArController = TextEditingController();
  final _descriptionEnController = TextEditingController();
  final _descriptionArController = TextEditingController();
  final _fareController = TextEditingController();
  final _durationController = TextEditingController(text: '20');
  final _controlPoints = <LatLng>[];

  List<LatLng> _previewPoints = const [];
  String _vehicleCode = 'MICROBUS';
  int _previewRequest = 0;
  int _distanceMeters = 0;
  bool _isSnapping = false;
  bool _isFallback = false;
  bool _isSubmitting = false;
  bool _durationManuallyChanged = false;

  @override
  void dispose() {
    _mapController.dispose();
    _titleEnController.dispose();
    _titleArController.dispose();
    _descriptionEnController.dispose();
    _descriptionArController.dispose();
    _fareController.dispose();
    _durationController.dispose();
    super.dispose();
  }

  void _addPoint(LatLng point) {
    setState(() {
      _controlPoints.add(point);
      _previewPoints = List.of(_controlPoints);
      _isFallback = false;
    });
    unawaited(_refreshPreview());
  }

  void _removePoint(int index) {
    setState(() {
      _controlPoints.removeAt(index);
      _previewPoints = List.of(_controlPoints);
      _isFallback = false;
    });
    unawaited(_refreshPreview());
  }

  void _clearPoints() {
    ++_previewRequest;
    setState(() {
      _controlPoints.clear();
      _previewPoints = const [];
      _distanceMeters = 0;
      _isSnapping = false;
      _isFallback = false;
    });
  }

  Future<void> _refreshPreview() async {
    final requestId = ++_previewRequest;
    final points = List<LatLng>.of(_controlPoints);
    if (points.length < 2) {
      setState(() {
        _previewPoints = points;
        _isSnapping = false;
        _distanceMeters = 0;
      });
      return;
    }

    setState(() => _isSnapping = true);
    try {
      final preview = await ref
          .read(routeEditorRepositoryProvider)
          .snap(points);
      if (!mounted || requestId != _previewRequest) {
        return;
      }
      setState(() {
        _previewPoints = preview.points;
        _distanceMeters = preview.distanceMeters;
        _isFallback = preview.fallback;
        _isSnapping = false;
        if (!_durationManuallyChanged && preview.durationMinutes > 0) {
          _durationController.text = preview.durationMinutes.toString();
        }
      });
    } on DioException {
      _useStraightLineFallback(requestId);
    } on FormatException {
      _useStraightLineFallback(requestId);
    }
  }

  void _useStraightLineFallback(int requestId) {
    if (!mounted || requestId != _previewRequest) {
      return;
    }
    setState(() {
      _previewPoints = List.of(_controlPoints);
      _distanceMeters = 0;
      _isFallback = true;
      _isSnapping = false;
    });
  }

  Future<void> _submit() async {
    final l10n = AppLocalizations.of(context)!;
    if (!_formKey.currentState!.validate()) {
      return;
    }
    if (_controlPoints.length < 2 || _previewPoints.length < 2) {
      _showMessage(l10n.validationMinRoutePoints);
      return;
    }

    setState(() => _isSubmitting = true);
    try {
      final routeId = await ref
          .read(routeEditorRepositoryProvider)
          .submit(
            titleEn: _optionalText(_titleEnController),
            titleAr: _optionalText(_titleArController),
            descriptionEn: _optionalText(_descriptionEnController),
            descriptionAr: _optionalText(_descriptionArController),
            vehicleCode: _vehicleCode,
            fare: double.parse(_fareController.text.trim()),
            durationMinutes: int.parse(_durationController.text.trim()),
            path: _previewPoints,
          );
      if (mounted) {
        context.pop(routeId);
      }
    } on DioException {
      _showMessage(l10n.unexpectedFailure);
    } on FormatException {
      _showMessage(l10n.unexpectedFailure);
    } finally {
      if (mounted) {
        setState(() => _isSubmitting = false);
      }
    }
  }

  String? _optionalText(TextEditingController controller) {
    final value = controller.text.trim();
    return value.isEmpty ? null : value;
  }

  void _showMessage(String message) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(message)));
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);

    return Scaffold(
      appBar: AppBar(title: Text(l10n.routeContributionTitle)),
      body: SafeArea(
        top: false,
        child: Column(
          children: [
            Expanded(
              flex: 5,
              child: FlutterMap(
                mapController: _mapController,
                options: MapOptions(
                  initialCenter: _initialCenter,
                  initialZoom: 14,
                  onTap: (_, point) => _addPoint(point),
                ),
                children: [
                  TileLayer(
                    urlTemplate:
                        'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                    userAgentPackageName: 'com.sweet_potato.anywhere_with_you',
                  ),
                  if (_previewPoints.length >= 2)
                    PolylineLayer(
                      polylines: [
                        Polyline(
                          points: _previewPoints,
                          color: theme.colorScheme.primary,
                          strokeWidth: 6,
                        ),
                      ],
                    ),
                  MarkerLayer(
                    markers: [
                      for (
                        var index = 0;
                        index < _controlPoints.length;
                        index++
                      )
                        Marker(
                          point: _controlPoints[index],
                          width: 44,
                          height: 44,
                          child: IconButton.filled(
                            tooltip: l10n.routeRemoveControlPoint(index + 1),
                            onPressed: () => _removePoint(index),
                            icon: Text('${index + 1}'),
                          ),
                        ),
                    ],
                  ),
                  RichAttributionWidget(
                    attributions: [
                      TextSourceAttribution(
                        l10n.osmContributors,
                        onTap: () => launchUrl(
                          Uri.parse('https://openstreetmap.org/copyright'),
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
              child: Column(
                children: [
                  Text(l10n.tapMapToAddPoint),
                  const SizedBox(height: 4),
                  Row(
                    children: [
                      Expanded(
                        child: Text(
                          '${l10n.mapPointsLabel}: ${_controlPoints.length}',
                        ),
                      ),
                      if (_isSnapping) ...[
                        const SizedBox(
                          width: 16,
                          height: 16,
                          child: CircularProgressIndicator(strokeWidth: 2),
                        ),
                        const SizedBox(width: 8),
                        Text(l10n.routeSnapping),
                      ] else if (_distanceMeters > 0) ...[
                        Text(
                          '${l10n.routeDistanceLabel}: '
                          '${(_distanceMeters / 1000).toStringAsFixed(1)} '
                          '${l10n.unitKm}',
                        ),
                      ],
                    ],
                  ),
                  if (_isFallback)
                    Padding(
                      padding: const EdgeInsets.only(top: 6),
                      child: Text(
                        l10n.routeFallbackWarning,
                        style: TextStyle(color: theme.colorScheme.error),
                      ),
                    ),
                  Row(
                    children: [
                      TextButton.icon(
                        onPressed: _controlPoints.isEmpty
                            ? null
                            : () => _removePoint(_controlPoints.length - 1),
                        icon: const Icon(Icons.undo),
                        label: Text(l10n.actionUndo),
                      ),
                      const Spacer(),
                      TextButton.icon(
                        onPressed: _controlPoints.isEmpty ? null : _clearPoints,
                        icon: const Icon(Icons.clear),
                        label: Text(l10n.actionClear),
                      ),
                      IconButton(
                        tooltip: _controlPoints.length >= 2
                            ? l10n.routeSnapAgainAction
                            : l10n.routeSnapAction,
                        onPressed: _controlPoints.length < 2 || _isSnapping
                            ? null
                            : () => unawaited(_refreshPreview()),
                        icon: const Icon(Icons.alt_route),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            Expanded(
              flex: 5,
              child: Form(
                key: _formKey,
                child: ListView(
                  padding: const EdgeInsets.fromLTRB(16, 8, 16, 16),
                  children: [
                    DropdownButtonFormField<String>(
                      initialValue: _vehicleCode,
                      decoration: InputDecoration(
                        labelText: l10n.routeVehicleTypeLabel,
                      ),
                      items: [
                        DropdownMenuItem(
                          value: 'MICROBUS',
                          child: Text(l10n.vehicleMicrobus),
                        ),
                        DropdownMenuItem(
                          value: 'MINIVAN',
                          child: Text(l10n.vehicleMinivan),
                        ),
                        DropdownMenuItem(
                          value: 'BUS',
                          child: Text(l10n.vehicleBus),
                        ),
                      ],
                      onChanged: _isSubmitting
                          ? null
                          : (value) {
                              if (value != null) {
                                setState(() => _vehicleCode = value);
                              }
                            },
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _titleEnController,
                      maxLength: 200,
                      textCapitalization: TextCapitalization.sentences,
                      decoration: InputDecoration(
                        labelText: l10n.routeTitleEnglish,
                      ),
                      validator: (_) =>
                          (_titleEnController.text.trim().isEmpty &&
                              _titleArController.text.trim().isEmpty)
                          ? l10n.routeTitleRequired
                          : null,
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _titleArController,
                      maxLength: 200,
                      textDirection: TextDirection.rtl,
                      textCapitalization: TextCapitalization.sentences,
                      decoration: InputDecoration(
                        labelText: l10n.routeTitleArabic,
                      ),
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _descriptionEnController,
                      maxLines: 2,
                      decoration: InputDecoration(
                        labelText: l10n.routeDescriptionEnglish,
                      ),
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _descriptionArController,
                      maxLines: 2,
                      textDirection: TextDirection.rtl,
                      decoration: InputDecoration(
                        labelText: l10n.routeDescriptionArabic,
                      ),
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _fareController,
                      keyboardType: const TextInputType.numberWithOptions(
                        decimal: true,
                      ),
                      decoration: InputDecoration(
                        labelText: l10n.routeFareLabel,
                      ),
                      validator: (value) {
                        final fareText = value?.trim() ?? '';
                        final fare = double.tryParse(fareText);
                        return fare == null ||
                                !fare.isFinite ||
                                fare <= 0 ||
                                !RegExp(r'^\d{1,6}(\.\d{1,2})?$')
                                    .hasMatch(fareText)
                            ? l10n.validationValidFare
                            : null;
                      },
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _durationController,
                      keyboardType: TextInputType.number,
                      onChanged: (_) => _durationManuallyChanged = true,
                      decoration: InputDecoration(
                        labelText: l10n.routeDurationLabel,
                        suffixText: l10n.routeMinutes,
                      ),
                      validator: (value) {
                        final duration = int.tryParse(value?.trim() ?? '');
                        return duration == null || duration <= 0
                            ? l10n.validationRequiredField
                            : null;
                      },
                    ),
                    const SizedBox(height: 16),
                    FilledButton.icon(
                      onPressed:
                          _isSubmitting ||
                              _isSnapping ||
                              _isFallback ||
                              _controlPoints.length < 2
                          ? null
                          : _submit,
                      icon: _isSubmitting
                          ? const SizedBox(
                              width: 18,
                              height: 18,
                              child: CircularProgressIndicator(strokeWidth: 2),
                            )
                          : const Icon(Icons.send),
                      label: Text(
                        _isSubmitting
                            ? l10n.routeSubmitting
                            : l10n.routeSubmitAction,
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
