import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/services/geo_math.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter/foundation.dart' show debugPrint;
import 'package:material_ui/material_ui.dart';

enum LegStatus { upcoming, current, done }

/// One row of the step list. Looks the same for every kind of journey.
class JourneyLegTile extends StatelessWidget {
  const JourneyLegTile({super.key, required this.leg, required this.status});

  final JourneyLeg leg;
  final LegStatus status;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final locale = Localizations.localeOf(context);

    final (icon, color, title, details) = switch (leg) {
      WalkLeg walk => (
        Icons.directions_walk,
        theme.colorScheme.outline,
        l10n.walkLegTitle,
        [
          formatDistance(distanceMeters(walk.from, walk.to), l10n),
          formatMinutes(walk.minutes, l10n),
        ],
      ),
      RideLeg ride => (
        Icons.directions_bus_filled,
        parseHexColor(ride.vehicle.color, theme.colorScheme.primary),
        l10n.rideLegTitle(vehicleName(ride.vehicle, locale)),
        [
          l10n.waitAbout(formatMinutes(ride.waitMinutes, l10n)),
          l10n.rideFor(formatMinutes(ride.minutes, l10n)),
          if (ride.fare != null) formatFare(ride.fare!, l10n),
        ],
      ),
    };

    final routeTitle = switch (leg) {
      RideLeg ride => localizedText(ride.titleEn, ride.titleAr, locale),
      WalkLeg() => null,
    };

    final boardName = switch (leg) {
      RideLeg ride => landmarkName(ride.boardLandmark, locale),
      WalkLeg() => null,
    };
    final alightName = switch (leg) {
      RideLeg ride => landmarkName(ride.alightLandmark, locale),
      WalkLeg() => null,
    };
    final gestureAssetId = switch (leg) {
      RideLeg ride => ride.gestureAssetId,
      WalkLeg() => null,
    };

    final dimmed = status == LegStatus.done;
    final isCurrent = status == LegStatus.current;

    return Opacity(
      opacity: dimmed ? 0.5 : 1,
      child: Container(
        margin: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
        padding: const EdgeInsets.all(12),
        decoration: BoxDecoration(
          color: isCurrent
              ? theme.colorScheme.primaryContainer.withValues(alpha: 0.5)
              : null,
          borderRadius: BorderRadius.circular(12),
          border: isCurrent
              ? Border.all(color: theme.colorScheme.primary, width: 1.5)
              : null,
        ),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            CircleAvatar(
              radius: 18,
              backgroundColor: color,
              child: Icon(
                dimmed ? Icons.check : icon,
                size: 20,
                color: Colors.white,
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    children: [
                      Flexible(
                        child: Text(
                          title,
                          style: theme.textTheme.titleMedium,
                        ),
                      ),
                      if (isCurrent) ...[
                        const SizedBox(width: 8),
                        Chip(
                          label: Text(l10n.journeyNow),
                          visualDensity: VisualDensity.compact,
                        ),
                      ],
                    ],
                  ),
                  if (routeTitle != null)
                    Text(routeTitle, style: theme.textTheme.bodyMedium),
                  if (boardName != null)
                    Text(
                      l10n.rideBoardAt(boardName),
                      style: theme.textTheme.bodyMedium,
                    ),
                  if (alightName != null)
                    Text(
                      l10n.rideAlightAt(alightName),
                      style: theme.textTheme.bodyMedium,
                    ),
                  const SizedBox(height: 2),
                  Text(
                    details.join(' · '),
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ),
            ),
            if (gestureAssetId != null) ...[
              const SizedBox(width: 12),
              _GestureImage(assetId: gestureAssetId),
            ],
          ],
        ),
      ),
    );
  }
}

/// The hand signal for a ride. If the picture cannot be loaded it takes no space,
/// so a missing or broken asset never breaks the step list.
class _GestureImage extends StatelessWidget {
  const _GestureImage({required this.assetId});

  final int assetId;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;

    return ClipRRect(
      borderRadius: BorderRadius.circular(8),
      child: Image.network(
        gestureImageUrl(assetId),
        width: 64,
        height: 64,
        fit: BoxFit.cover,
        semanticLabel: l10n.rideGestureLabel,
        errorBuilder: (context, error, stackTrace) {
          debugPrint('Could not load gesture asset $assetId: $error');
          return const SizedBox.shrink();
        },
      ),
    );
  }
}
