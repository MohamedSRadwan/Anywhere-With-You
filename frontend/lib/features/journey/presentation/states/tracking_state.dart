import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/features/journey/domain/services/journey_progress_calculator.dart';

/// What the live follow-along is doing. Anything other than [TrackingLocating],
/// [TrackingActive] and [TrackingArrived] means the screen shows the static view.
sealed class TrackingState {
  const TrackingState();
}

/// Not following. The static view.
final class TrackingIdle extends TrackingState {
  const TrackingIdle();
}

/// Waiting for the first position fix.
final class TrackingLocating extends TrackingState {
  const TrackingLocating();
}

final class TrackingActive extends TrackingState {
  const TrackingActive(this.progress);

  final JourneyProgress progress;
}

final class TrackingArrived extends TrackingState {
  const TrackingArrived(this.progress);

  final JourneyProgress progress;
}

/// Live mode could not start or broke down. The screen falls back to the static
/// view and tells the user why once.
final class TrackingFailed extends TrackingState {
  const TrackingFailed(this.failure);

  final Failure failure;
}

extension TrackingStateX on TrackingState {
  /// Null unless the rider is being followed or has just arrived.
  JourneyProgress? get progress => switch (this) {
    TrackingActive(:final progress) => progress,
    TrackingArrived(:final progress) => progress,
    _ => null,
  };

  /// True while the screen should behave as a live follow-along.
  bool get isLive => this is TrackingLocating || this is TrackingActive;
}
