import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/services/geo_math.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter/foundation.dart' show debugPrint;
import 'package:material_ui/material_ui.dart';

enum LegStatus { upcoming, current, done }

/// Returns a vehicle icon matching the vehicle code or name.
IconData vehicleIconFor(Vehicle vehicle) {
  final key = '${vehicle.code} ${vehicle.nameEn ?? ''}'.toLowerCase();
  if (key.contains('tram') || key.contains('train') || key.contains('metro')) {
    return Icons.tram;
  }
  if (key.contains('taxi') || key.contains('car')) {
    return Icons.local_taxi;
  }
  if (key.contains('micro') || key.contains('van')) {
    return Icons.airport_shuttle;
  }
  return Icons.directions_bus_filled;
}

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

    final (icon, color, badgeTitle, description, durationText, fareText) =
        switch (leg) {
          WalkLeg walk => (
            Icons.directions_walk,
            theme.colorScheme.outline,
            l10n.walkLegTitle,
            formatDistance(distanceMeters(walk.from, walk.to), l10n),
            formatMinutes(walk.minutes, l10n),
            null as String?,
          ),
          RideLeg ride => (
            vehicleIconFor(ride.vehicle),
            parseHexColor(ride.vehicle.color, theme.colorScheme.primary),
            vehicleName(ride.vehicle, locale),
            localizedText(ride.titleEn, ride.titleAr, locale) ??
                l10n.rideLegTitle(vehicleName(ride.vehicle, locale)),
            formatMinutes(ride.minutes, l10n),
            ride.fare == null ? null : formatFare(ride.fare!, l10n),
          ),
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
    final rideLeg = leg is RideLeg ? leg as RideLeg : null;
    final stopSignLabel = locale.languageCode == 'ar'
        ? 'إشارة الإيقاف'
        : 'Stop sign';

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
            // Step card
            Expanded(
              child: Material(
                elevation: isCurrent ? 2 : 1,
                color: theme.colorScheme.surface,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(16),
                  side: BorderSide(
                    color: isCurrent
                        ? theme.colorScheme.primary
                        : theme.colorScheme.outlineVariant.withValues(
                            alpha: 0.6,
                          ),
                    width: isCurrent ? 1.5 : 1,
                  ),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(14),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  children: [
                                    Expanded(
                                      child: Text(
                                        badgeTitle,
                                        style: theme.textTheme.labelLarge
                                            ?.copyWith(
                                              color: color,
                                              fontWeight: FontWeight.w700,
                                            ),
                                      ),
                                    ),
                                    if (isCurrent)
                                      Chip(
                                        label: Text(l10n.journeyNow),
                                        visualDensity: VisualDensity.compact,
                                      ),
                                  ],
                                ),
                                const SizedBox(height: 6),
                                Text(
                                  description,
                                  style: theme.textTheme.bodyMedium?.copyWith(
                                    fontWeight: FontWeight.w500,
                                  ),
                                ),
                              ],
                            ),
                          ),
                          if (rideLeg != null) ...[
                            const SizedBox(width: 12),
                            _GestureImageThumbnail(
                              imageUrl: rideLeg.gestureImageUrl,
                              accentColor: color,
                            ),
                          ],
                        ],
                      ),
                      const SizedBox(height: 10),
                      Divider(
                        height: 1,
                        color: theme.colorScheme.outlineVariant.withValues(
                          alpha: 0.5,
                        ),
                      ),
                      const SizedBox(height: 10),
                      Row(
                        children: [
                          Icon(
                            Icons.schedule,
                            size: 15,
                            color: theme.colorScheme.onSurfaceVariant,
                          ),
                          const SizedBox(width: 4),
                          Text(
                            durationText,
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: theme.colorScheme.onSurfaceVariant,
                            ),
                          ),
                          if (fareText != null) ...[
                            const SizedBox(width: 14),
                            Icon(
                              Icons.account_balance_wallet_outlined,
                              size: 15,
                              color: theme.colorScheme.onSurfaceVariant,
                            ),
                            const SizedBox(width: 4),
                            Text(
                              fareText,
                              style: theme.textTheme.bodySmall?.copyWith(
                                color: theme.colorScheme.onSurfaceVariant,
                              ),
                            ),
                          ],
                          if (rideLeg != null) ...[
                            const Spacer(),
                            Icon(
                              Icons.front_hand_outlined,
                              size: 15,
                              color: theme.colorScheme.onSurfaceVariant,
                            ),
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
                  const SizedBox(width: 4),
                            Text(
                              stopSignLabel,
                              style: theme.textTheme.bodySmall?.copyWith(
                                color: theme.colorScheme.onSurfaceVariant,
                              ),
                            ),
                          ],
                        ],
                      ),
                    ],
                  ),
                ),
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
