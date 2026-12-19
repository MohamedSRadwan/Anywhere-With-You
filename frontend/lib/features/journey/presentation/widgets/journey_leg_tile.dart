import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/services/geo_math.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/features/vehicle/domain/vehicle_type.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

enum LegStatus { upcoming, current, done }

IconData vehicleIconFor(VehicleType vehicleType) => switch (vehicleType) {
  VehicleType.microbus || VehicleType.minivan => Icons.airport_shuttle,
  VehicleType.bus => Icons.directions_bus_filled,
  VehicleType.train => Icons.tram,
};

/// One timeline step card in the "Journey steps" sheet.
class JourneyLegTile extends StatelessWidget {
  const JourneyLegTile({
    super.key,
    required this.leg,
    required this.status,
    this.isLast = false,
  });

  final JourneyLeg leg;
  final LegStatus status;
  final bool isLast;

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
        vehicleIconFor(ride.vehicleType),
        ride.vehicleType.color,
        l10n.rideLegTitle(vehicleName(ride.vehicleType, l10n)),
        [
          l10n.waitAbout(formatMinutes(ride.waitMinutes, l10n)),
          l10n.rideFor(formatMinutes(ride.minutes, l10n)),
          if (ride.fare != null) formatFare(ride.fare!, l10n),
        ],
      ),
    };
    final dimmed = status == LegStatus.done;
    final isCurrent = status == LegStatus.current;
    final rideLeg = leg is RideLeg ? leg as RideLeg : null;
    final routeTitle = rideLeg == null
      ? null
      : localizedText(rideLeg.titleEn, rideLeg.titleAr, locale);
    final alightName = rideLeg == null
      ? null
      : landmarkName(rideLeg.alightLandmark, locale);

    return Opacity(
      opacity: dimmed ? 0.55 : 1,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 6),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Timeline icon + vertical connector rail
            SizedBox(
              width: 40,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  CircleAvatar(
                    radius: 19,
                    backgroundColor: color.withValues(alpha: 0.16),
                    child: Icon(
                      dimmed ? Icons.check : icon,
                      size: 20,
                      color: color,
                    ),
                  ),
                  if (!isLast)
                    Container(
                      width: 2,
                      height: 64,
                      margin: const EdgeInsets.only(top: 6),
                      color: theme.colorScheme.outlineVariant,
                    ),
                ],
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
                  const SizedBox(height: 2),
                  Text(
                    details.join(' · '),
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: theme.colorScheme.onSurfaceVariant,
                    ),
                  ),
                  if (alightName != null) ...[
                    const SizedBox(height: 4),
                    Text(alightName, style: theme.textTheme.bodySmall),
                  ],
                  if (rideLeg?.gesture != null) ...[
                    const SizedBox(height: 8),
                    _GestureImageThumbnail(
                      imageUrl: rideLeg!.gesture!.url,
                      accentColor: color,
                    ),
                  ],
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _GestureImageThumbnail extends StatelessWidget {
  const _GestureImageThumbnail({
    required this.imageUrl,
    required this.accentColor,
  });

  final String? imageUrl;
  final Color accentColor;

  static const double _size = 72;

  @override
  Widget build(BuildContext context) {
    final trimmedUrl = imageUrl?.trim();
    final hasImage = trimmedUrl != null && trimmedUrl.isNotEmpty;

    return SizedBox(
      width: _size,
      height: _size,
      child: ClipRRect(
        borderRadius: BorderRadius.circular(14),
        child: hasImage
            ? Image.network(
                trimmedUrl,
                key: const Key('gesture-network-image'),
                width: _size,
                height: _size,
                fit: BoxFit.cover,
                loadingBuilder: (context, child, loadingProgress) {
                  if (loadingProgress == null) {
                    return child;
                  }
                  return _buildFallback();
                },
                errorBuilder: (context, error, stackTrace) => _buildFallback(),
              )
            : _buildFallback(),
      ),
    );
  }

  Widget _buildFallback() {
    return Container(
      key: const Key('gesture-image-fallback'),
      width: _size,
      height: _size,
      color: accentColor.withValues(alpha: 0.12),
      child: Stack(
        children: [
          Center(
            child: Icon(
              Icons.front_hand_outlined,
              size: 32,
              color: accentColor,
            ),
          ),
          PositionedDirectional(
            bottom: 5,
            end: 5,
            child: Container(
              width: 22,
              height: 22,
              decoration: BoxDecoration(
                color: accentColor,
                shape: BoxShape.circle,
              ),
              child: const Icon(
                Icons.camera_alt_outlined,
                size: 13,
                color: Colors.white,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

