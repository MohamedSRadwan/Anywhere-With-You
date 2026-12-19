import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/widgets/app_svg_icon.dart';
import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/journey_search_sheet.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

/// Bottom-docked card on [HomeScreen] for choosing or changing origin and
/// destination, swapping endpoints, hiding the card, and launching `/journeys`.
class JourneyPlannerCard extends StatelessWidget {
  const JourneyPlannerCard({
    super.key,
    required this.origin,
    required this.destination,
    this.activeField,
    required this.onTapOrigin,
    required this.onTapDestination,
    required this.onPickOriginFromMap,
    required this.onPickDestinationFromMap,
    required this.onClearOrigin,
    required this.onClearDestination,
    required this.onSwap,
    required this.onSearch,
    this.onHide,
  });

  final JourneyEndpoint? origin;
  final JourneyEndpoint? destination;
  final ActiveEndpointField? activeField;
  final VoidCallback onTapOrigin;
  final VoidCallback onTapDestination;
  final VoidCallback onPickOriginFromMap;
  final VoidCallback onPickDestinationFromMap;
  final VoidCallback onClearOrigin;
  final VoidCallback onClearDestination;
  final VoidCallback onSwap;
  final VoidCallback onSearch;
  final VoidCallback? onHide;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final appColors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;
    final canSearch = origin != null && destination != null;
    final canSwap = origin != null || destination != null;

    return Container(
      key: const Key('journey-planner-card'),
      decoration: BoxDecoration(
        color: theme.colorScheme.surface,
        borderRadius: BorderRadius.circular(24),
        border: Border.all(color: appColors.inputBorder, width: 1),
        boxShadow: isDark
            ? null
            : [
                BoxShadow(
                  color: Colors.black.withValues(alpha: 0.08),
                  blurRadius: 20,
                  offset: const Offset(0, 6),
                ),
              ],
      ),
      padding: const EdgeInsetsDirectional.all(16),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          GestureDetector(
            behavior: HitTestBehavior.opaque,
            onVerticalDragEnd: onHide == null
                ? null
                : (details) {
                    if ((details.primaryVelocity ?? 0) > 150) {
                      onHide!();
                    }
                  },
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Center(
                  child: Container(
                    width: 36,
                    height: 4,
                    decoration: BoxDecoration(
                      color: appColors.inputBorder,
                      borderRadius: BorderRadius.circular(999),
                    ),
                  ),
                ),
                const SizedBox(height: 8),
                Row(
                  children: [
                    Expanded(
                      child: Text(
                        l10n.whereTo,
                        style: theme.textTheme.titleMedium?.copyWith(
                          color: appColors.primaryText,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                    if (onHide != null)
                      Material(
                        color: Colors.transparent,
                        child: InkWell(
                          key: const Key('collapse-planner-button'),
                          borderRadius: BorderRadius.circular(12),
                          onTap: onHide,
                          child: Padding(
                            padding: const EdgeInsetsDirectional.all(4),
                            child: AppSvgIcon(
                              'assets/icons/chevron_down.svg',
                              size: 20,
                              color: appColors.secondaryText,
                            ),
                          ),
                        ),
                      ),
                  ],
                ),
              ],
            ),
          ),
          const SizedBox(height: 12),
          Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              SizedBox(
                width: 24,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    AppSvgIcon(
                      'assets/icons/origin_dot.svg',
                      size: 15,
                      color: appColors.secondary,
                    ),
                    _DashedConnector(color: appColors.inputBorder),
                    AppSvgIcon(
                      'assets/icons/destination_pin.svg',
                      size: 21,
                      color: appColors.accent,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    _EndpointInputRow(
                      key: const Key('origin-field-tile'),
                      mapButtonKey: const Key('pick-origin-on-map-button'),
                      placeholder: l10n.chooseOrigin,
                      endpoint: origin,
                      selected: activeField == ActiveEndpointField.origin,
                      onTap: onTapOrigin,
                      onPickOnMap: onPickOriginFromMap,
                      onClear: origin == null ? null : onClearOrigin,
                    ),
                    const SizedBox(height: 8),
                    _EndpointInputRow(
                      key: const Key('destination-field-tile'),
                      mapButtonKey: const Key('pick-destination-on-map-button'),
                      placeholder: l10n.chooseDestination,
                      endpoint: destination,
                      selected: activeField == ActiveEndpointField.destination,
                      onTap: onTapDestination,
                      onPickOnMap: onPickDestinationFromMap,
                      onClear: destination == null ? null : onClearDestination,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 8),
              Tooltip(
                message: l10n.swapEndpointsTooltip,
                child: Material(
                  color: appColors.surfaceVariant,
                  shape: CircleBorder(
                    side: BorderSide(color: appColors.inputBorder, width: 1),
                  ),
                  child: InkWell(
                    key: const Key('swap-endpoints-button'),
                    customBorder: const CircleBorder(),
                    onTap: canSwap ? onSwap : null,
                    child: SizedBox(
                      width: 40,
                      height: 40,
                      child: Center(
                        child: AppSvgIcon(
                          'assets/icons/swap_vertical.svg',
                          size: 18,
                          color: canSwap
                              ? appColors.primaryText
                              : appColors.textHint,
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            ],
          ),
          AnimatedSize(
            duration: const Duration(milliseconds: 200),
            curve: Curves.easeOutCubic,
            child: canSearch
                ? Padding(
                    padding: const EdgeInsetsDirectional.only(top: 12),
                    child: SizedBox(
                      width: double.infinity,
                      height: 50,
                      child: FilledButton(
                        key: const Key('find-journey-button'),
                        style: FilledButton.styleFrom(
                          minimumSize: const Size.fromHeight(50),
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(14),
                          ),
                        ),
                        onPressed: onSearch,
                        child: Text(l10n.searchButton),
                      ),
                    ),
                  )
                : const SizedBox.shrink(),
          ),
        ],
      ),
    );
  }
}

/// Compact floating pill shown when [JourneyPlannerCard] is hidden.
class CollapsedPlannerPill extends StatelessWidget {
  const CollapsedPlannerPill({
    super.key,
    required this.origin,
    required this.destination,
    required this.onExpand,
  });

  final JourneyEndpoint? origin;
  final JourneyEndpoint? destination;
  final VoidCallback onExpand;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final appColors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;

    final label = switch ((origin, destination)) {
      (final o?, final d?) => '${o.label} → ${d.label}',
      (final o?, null) => '${o.label} → ?',
      (null, final d?) => '? → ${d.label}',
      (null, null) => l10n.whereTo,
    };

    return Material(
      key: const Key('expand-planner-pill'),
      color: theme.colorScheme.surface,
      elevation: isDark ? 0 : 4,
      shadowColor: Colors.black.withValues(alpha: 0.14),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(28),
        side: BorderSide(color: appColors.inputBorder, width: 1),
      ),
      child: InkWell(
        borderRadius: BorderRadius.circular(28),
        onTap: onExpand,
        child: Padding(
          padding: const EdgeInsetsDirectional.fromSTEB(16, 12, 18, 12),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              AppSvgIcon(
                'assets/icons/map_pin.svg',
                size: 18,
                color: theme.colorScheme.primary,
              ),
              const SizedBox(width: 10),
              Flexible(
                child: Text(
                  label,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: theme.textTheme.titleSmall?.copyWith(
                    color: appColors.primaryText,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _DashedConnector extends StatelessWidget {
  const _DashedConnector({required this.color});

  final Color color;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 22,
      child: Column(
        mainAxisAlignment: MainAxisAlignment.spaceEvenly,
        children: List.generate(
          3,
          (_) => Container(
            width: 2,
            height: 4,
            decoration: BoxDecoration(
              color: color,
              borderRadius: BorderRadius.circular(1),
            ),
          ),
        ),
      ),
    );
  }
}

class _EndpointInputRow extends StatelessWidget {
  const _EndpointInputRow({
    super.key,
    required this.mapButtonKey,
    required this.placeholder,
    required this.endpoint,
    required this.selected,
    required this.onTap,
    required this.onPickOnMap,
    required this.onClear,
  });

  final Key mapButtonKey;
  final String placeholder;
  final JourneyEndpoint? endpoint;
  final bool selected;
  final VoidCallback onTap;
  final VoidCallback onPickOnMap;
  final VoidCallback? onClear;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final appColors = theme.extension<AppThemeColors>()!;

    return Material(
      color: appColors.surfaceVariant,
      borderRadius: BorderRadius.circular(14),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(14),
        child: Container(
          constraints: const BoxConstraints(minHeight: 48),
          padding: const EdgeInsetsDirectional.fromSTEB(12, 8, 6, 8),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(14),
            border: Border.all(
              color: selected ? theme.colorScheme.primary : Colors.transparent,
              width: 1.5,
            ),
          ),
          child: Row(
            children: [
              Expanded(
                child: Text(
                  endpoint?.label ?? placeholder,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: endpoint == null
                        ? appColors.secondaryText
                        : appColors.primaryText,
                    fontWeight:
                        endpoint == null ? FontWeight.w400 : FontWeight.w500,
                  ),
                ),
              ),
              IconButton(
                key: mapButtonKey,
                onPressed: onPickOnMap,
                visualDensity: VisualDensity.compact,
                constraints: const BoxConstraints(minWidth: 32, minHeight: 32),
                padding: const EdgeInsetsDirectional.all(4),
                icon: AppSvgIcon(
                  'assets/icons/map_pin.svg',
                  size: 16,
                  color: selected
                      ? theme.colorScheme.primary
                      : appColors.secondaryText,
                ),
              ),
              if (onClear != null)
                IconButton(
                  onPressed: onClear,
                  visualDensity: VisualDensity.compact,
                  constraints:
                      const BoxConstraints(minWidth: 32, minHeight: 32),
                  padding: const EdgeInsetsDirectional.all(4),
                  icon: AppSvgIcon(
                    'assets/icons/close.svg',
                    size: 16,
                    color: appColors.secondaryText,
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}
