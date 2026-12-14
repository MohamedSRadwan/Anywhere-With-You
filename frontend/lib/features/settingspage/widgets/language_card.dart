import 'dart:async';

import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

import '../../profilepage/widgets/profile_card.dart';

enum AppLanguage { arabic, english }

class LanguageCard extends StatelessWidget {
  const LanguageCard({
    super.key,
    required this.selected,
    required this.onChanged,
  });

  final AppLanguage selected;
  final FutureOr<void> Function(AppLanguage) onChanged;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;

    return ProfileCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Icon(Icons.language, size: 20, color: colors.primaryText),
              const SizedBox(width: 8),
              Text(
                l10n.language,
                textAlign: TextAlign.start,
                style: theme.textTheme.titleSmall?.copyWith(
                  color: colors.primaryText,
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(width: 6),
              Text(
                l10n.languageAltLabel,
                textAlign: TextAlign.start,
                style: theme.textTheme.bodySmall?.copyWith(
                  color: colors.secondaryText,
                  fontSize: 11,
                ),
              ),
            ],
          ),
          const SizedBox(height: 14),
          Container(
            padding: const EdgeInsets.all(4),
            decoration: BoxDecoration(
              color: theme.colorScheme.surfaceContainerHighest,
              borderRadius: BorderRadius.circular(14),
            ),
            child: Directionality(
              textDirection: TextDirection.ltr,
              child: Row(
                children: [
                  Expanded(
                    child: _LanguageOption(
                      label: l10n.englishLanguageName,
                      isSelected: selected == AppLanguage.english,
                      onTap: () => onChanged(AppLanguage.english),
                    ),
                  ),
                  Expanded(
                    child: _LanguageOption(
                      label: l10n.arabicLanguageName,
                      isSelected: selected == AppLanguage.arabic,
                      onTap: () => onChanged(AppLanguage.arabic),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _LanguageOption extends StatelessWidget {
  const _LanguageOption({
    required this.label,
    required this.isSelected,
    required this.onTap,
  });

  final String label;
  final bool isSelected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).extension<AppThemeColors>()!;

    return GestureDetector(
      onTap: onTap,
      behavior: HitTestBehavior.opaque,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        padding: const EdgeInsets.symmetric(vertical: 12),
        alignment: Alignment.center,
        decoration: BoxDecoration(
          color: isSelected ? colors.inputFill : Colors.transparent,
          borderRadius: BorderRadius.circular(11),
          boxShadow: isSelected
              ? [
                  BoxShadow(
                    color: Colors.black.withValues(alpha: 0.08),
                    blurRadius: 6,
                    offset: const Offset(0, 2),
                  ),
                ]
              : null,
        ),
        child: Text(
          label,
          style: TextStyle(
            fontWeight: FontWeight.w700,
            color: isSelected ? colors.primaryText : colors.secondaryText,
          ),
        ),
      ),
    );
  }
}
