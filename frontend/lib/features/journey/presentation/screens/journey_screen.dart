import 'dart:math';

import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/failure_messages.dart';
import 'package:anywhere_with_you/features/home/domain/errors/location_failure.dart';
import 'package:anywhere_with_you/features/home/presentation/location_failure_messages.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/journey/presentation/providers/journey_providers.dart';
import 'package:anywhere_with_you/features/journey/presentation/states/tracking_state.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/journey_completed_sheet.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/journey_map.dart';
import 'package:anywhere_with_you/features/journey/presentation/widgets/journey_sheet.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:geolocator/geolocator.dart';
import 'package:go_router/go_router.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';

/// Shows the journeys for [query] and lets the rider follow one of them.
///
/// Opens in the static view. "Follow my journey" starts the live view; if live
/// cannot run (permission, GPS off) the screen explains why and stays static.
class JourneyScreen extends ConsumerStatefulWidget {
  const JourneyScreen({super.key, required this.query});

  final JourneyQuery query;

  @override
  ConsumerState<JourneyScreen> createState() => _JourneyScreenState();
}

class _JourneyScreenState extends ConsumerState<JourneyScreen> {
  static const _followZoom = 16.0;

  final _controller = MapController();
  int _selected = 0;
  bool _showingSteps = false;
  bool _following = true;

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  EdgeInsets _fitPadding(BuildContext context) => EdgeInsets.fromLTRB(
    48,
    96,
    48,
    MediaQuery.sizeOf(context).height * JourneySheet.initialSize + 32,
  );

  void _onTrackingChanged(TrackingState? previous, TrackingState next) {
    if (next is TrackingFailed && previous is! TrackingFailed) {
      _showFailure(next.failure);
      return;
    }

    final progress = next.progress;
    if (next is TrackingActive && _following && progress != null) {
      final target = LatLng(
        progress.position.latitude,
        progress.position.longitude,
      );
      _controller.move(target, max(_controller.camera.zoom, _followZoom));
    }
  }

  void _showFailure(Failure failure) {
    final l10n = AppLocalizations.of(context)!;

    final message = switch (failure) {
      final LocationFailure location => locationFailureMessage(location, l10n),
      _ => failureMessage(failure, l10n),
    };

    final VoidCallback? openSettings = kIsWeb
        ? null
        : switch (failure) {
            LocationServicesDisabled() => Geolocator.openLocationSettings,
            LocationPermissionDeniedForever() => Geolocator.openAppSettings,
            _ => null,
          };

    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(message),
          action: openSettings == null
              ? null
              : SnackBarAction(
                  label: l10n.openSettings,
                  onPressed: openSettings,
                ),
        ),
      );
  }

  void _select(int index, List<Journey> journeys) {
    if (index == _selected) {
      return;
    }

    ref.read(journeyTrackerProvider.notifier).stop();

    setState(() {
      _selected = index;
      _following = true;
    });

    _controller.fitCamera(
      JourneyMap.cameraFit(journeys[index], _fitPadding(context)),
    );
  }

  void _follow(Journey journey) {
    setState(() => _following = true);
    ref.read(journeyTrackerProvider.notifier).start(journey);
  }

  void _stop(Journey journey) {
    ref.read(journeyTrackerProvider.notifier).stop();

    _controller.fitCamera(JourneyMap.cameraFit(journey, _fitPadding(context)));
  }

  void _recenter(TrackingState tracking) {
    final progress = tracking.progress;
    if (progress == null) {
      return;
    }

    setState(() => _following = true);
    _controller.move(
      LatLng(progress.position.latitude, progress.position.longitude),
      max(_controller.camera.zoom, _followZoom),
    );
  }

  Future<void> _showCompletedSheet(Journey journey) async {
    ref.read(journeyTrackerProvider.notifier).stop();

    final completed = await showModalBottomSheet<bool>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Theme.of(context).colorScheme.surface,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (sheetContext) => JourneyCompletedSheet(
        journey: journey,
        onReport: () {
          Navigator.of(sheetContext).pop(false);
          if (!mounted) return;
          final isAr = Localizations.localeOf(context).languageCode == 'ar';
          ScaffoldMessenger.of(context)
            ..hideCurrentSnackBar()
            ..showSnackBar(
              SnackBar(
                content: Text(
                  isAr
                      ? 'شكراً لإبلاغنا، سنراجع المسار قريباً.'
                      : 'Thanks for letting us know. We will review this route.',
                ),
              ),
            );
        },
        onConfirm: (_) => Navigator.of(sheetContext).pop(true),
      ),
    );

    if (completed == true && mounted) {
      context.pop();
    }
  }

  @override
  Widget build(BuildContext context) {
    ref.listen(journeyTrackerProvider, _onTrackingChanged);

    final l10n = AppLocalizations.of(context)!;
    final tracking = ref.watch(journeyTrackerProvider);
    final result = ref.watch(journeysProvider(widget.query));

    return Scaffold(
      body: result.when(
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (error, _) => _ErrorView(
          message: error is Failure
              ? failureMessage(error, l10n)
              : l10n.unexpectedFailure,
          onRetry: () => ref.invalidate(journeysProvider(widget.query)),
        ),
        data: (journeys) {
          if (journeys.isEmpty) {
            return _EmptyView(
              message: l10n.journeyNoResults,
              hint: l10n.journeyNoResultsHint,
            );
          }

          final selected = min(_selected, journeys.length - 1);
          final journey = journeys[selected];

          return Stack(
            children: [
              JourneyMap(
                controller: _controller,
                journey: journey,
                progress: tracking.progress,
                fitPadding: _fitPadding(context),
                onUserGesture: () {
                  if (_following && tracking.isLive) {
                    setState(() => _following = false);
                  }
                },
              ),
              PositionedDirectional(
                top: MediaQuery.paddingOf(context).top + 8,
                start: 12,
                child: IconButton.filledTonal(
                  icon: const BackButtonIcon(),
                  onPressed: () {
                    if (_showingSteps) {
                      ref.read(journeyTrackerProvider.notifier).stop();
                      setState(() => _showingSteps = false);
                    } else {
                      context.pop();
                    }
                  },
                ),
              ),
              if (tracking.isLive && !_following)
                PositionedDirectional(
                  top: MediaQuery.paddingOf(context).top + 8,
                  end: 12,
                  child: IconButton.filledTonal(
                    icon: const Icon(Icons.my_location),
                    onPressed: () => _recenter(tracking),
                  ),
                ),
              JourneySheet(
                journeys: journeys,
                selected: selected,
                showingSteps: _showingSteps,
                tracking: tracking,
                onSelected: (index) => _select(index, journeys),
                onOpenSteps: (index) {
                  _select(index, journeys);
                  setState(() => _showingSteps = true);
                },
                onFollow: () => _follow(journey),
                onStop: () => _stop(journey),
                onDone: () => _showCompletedSheet(journey),
              ),
            ],
          );
        },
      ),
    );
  }
}

class _ErrorView extends StatelessWidget {
  const _ErrorView({required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;

    return SafeArea(
      child: Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(message, textAlign: TextAlign.center),
              const SizedBox(height: 16),
              FilledButton(onPressed: onRetry, child: Text(l10n.retry)),
              TextButton(
                onPressed: () => context.pop(),
                child: Text(MaterialLocalizations.of(context).backButtonTooltip),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _EmptyView extends StatelessWidget {
  const _EmptyView({required this.message, required this.hint});

  final String message;
  final String hint;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return SafeArea(
      child: Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(message, style: theme.textTheme.titleMedium, textAlign: TextAlign.center),
              const SizedBox(height: 8),
              Text(hint, textAlign: TextAlign.center),
              const SizedBox(height: 16),
              TextButton(
                onPressed: () => context.pop(),
                child: Text(MaterialLocalizations.of(context).backButtonTooltip),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
