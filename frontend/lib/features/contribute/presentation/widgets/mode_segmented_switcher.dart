import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

enum ContributeMapMode { route, terminal }

/// Segmented switcher between Draw Route and Suggest Terminal modes.
class ModeSegmentedSwitcher extends StatelessWidget {
  const ModeSegmentedSwitcher({
    super.key,
    required this.selectedMode,
    required this.onChanged,
  });

  final ContributeMapMode selectedMode;
  final ValueChanged<ContributeMapMode> onChanged;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;

    return Container(
      padding: const EdgeInsets.all(4),
      decoration: BoxDecoration(
        color: colors.surfaceVariant,
        borderRadius: BorderRadius.circular(16),
      ),
      child: Row(
        children: [
          Expanded(
            child: _ModeTab(
              icon: Icons.alt_route_rounded,
              label: l10n.tabDrawRoute,
              selected: selectedMode == ContributeMapMode.route,
              onTap: () => onChanged(ContributeMapMode.route),
            ),
          ),
          Expanded(
            child: _ModeTab(
              icon: Icons.location_on_outlined,
              label: l10n.tabSuggestTerminal,
              selected: selectedMode == ContributeMapMode.terminal,
              onTap: () => onChanged(ContributeMapMode.terminal),
            ),
          ),
        ],
      ),
    );
  }
}

class _ModeTab extends StatelessWidget {
  const _ModeTab({
    required this.icon,
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final isDark = theme.brightness == Brightness.dark;

    return GestureDetector(
      onTap: onTap,
      behavior: HitTestBehavior.opaque,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        height: 44,
        alignment: Alignment.center,
        decoration: BoxDecoration(
          color: selected ? colors.surface : Colors.transparent,
          borderRadius: BorderRadius.circular(12),
          boxShadow: selected && !isDark
              ? const [
                  BoxShadow(
                    color: Color(0x0F000000),
                    blurRadius: 8,
                    offset: Offset(0, 2),
                  ),
                ]
              : null,
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(
              icon,
              size: 18,
              color: selected ? colors.primaryText : colors.secondaryText,
            ),
            const SizedBox(width: 6),
            Flexible(
              child: Text(
                label,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  fontSize: 14,
                  fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
                  color: selected ? colors.primaryText : colors.secondaryText,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
