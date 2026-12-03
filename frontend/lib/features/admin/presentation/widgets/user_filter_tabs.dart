import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/admin_repository.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

/// Filter tab bar (All / Active / Deactivated / Moderators) with counts.
class UserFilterTabs extends StatelessWidget {
  const UserFilterTabs({
    super.key,
    required this.selected,
    required this.counts,
    required this.onChanged,
  });

  final UserFilterTab selected;
  final UserFilterCounts counts;
  final ValueChanged<UserFilterTab> onChanged;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;

    final tabs = [
      (UserFilterTab.all, l10n.filterAll, counts.all),
      (UserFilterTab.active, l10n.filterActive, counts.active),
      (UserFilterTab.deactivated, l10n.filterDeactivated, counts.deactivated),
      (UserFilterTab.moderators, l10n.filterModerators, counts.moderators),
      (UserFilterTab.admins, l10n.filterAdmins, counts.admins),
    ];

    return Container(
      decoration: BoxDecoration(
        border: Border(
          bottom: BorderSide(color: colors.inputBorder),
        ),
      ),
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.symmetric(horizontal: 20),
        child: Row(
          children: [
            for (final (tab, label, count) in tabs)
              _FilterTabItem(
                label: label,
                count: count,
                selected: selected == tab,
                onTap: () => onChanged(tab),
              ),
          ],
        ),
      ),
    );
  }
}

class _FilterTabItem extends StatelessWidget {
  const _FilterTabItem({
    required this.label,
    required this.count,
    required this.selected,
    required this.onTap,
  });

  final String label;
  final int count;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;

    return InkWell(
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 12),
        decoration: BoxDecoration(
          border: Border(
            bottom: BorderSide(
              color: selected ? colors.accent : Colors.transparent,
              width: 2.5,
            ),
          ),
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(
              label,
              style: TextStyle(
                fontSize: 13,
                fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
                color: selected ? colors.primaryText : colors.secondaryText,
              ),
            ),
            const SizedBox(width: 5),
            Text(
              '$count',
              style: TextStyle(
                fontSize: 12,
                fontWeight: FontWeight.w600,
                color: colors.secondaryText,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
