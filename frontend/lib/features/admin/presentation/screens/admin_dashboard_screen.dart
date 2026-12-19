import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/failure_messages.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/admin_dashboard_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/widgets/needs_attention_card.dart';
import 'package:anywhere_with_you/features/admin/presentation/widgets/review_queue_card.dart';
import 'package:anywhere_with_you/features/admin/presentation/widgets/total_users_hero_card.dart';
import 'package:anywhere_with_you/features/admin/presentation/widgets/user_detail_sheet.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';

/// Main Admin Panel overview screen for ADMIN and MODERATOR roles.
class AdminDashboardScreen extends ConsumerWidget {
  const AdminDashboardScreen({super.key});

  void _showComingSoon(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(l10n.comingSoon)));
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;
    final statsAsync = ref.watch(adminDashboardProvider);

    return Scaffold(
      body: SafeArea(
        bottom: false,
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(20, 12, 20, 8),
              child: Row(
                children: [
                  Container(
                    width: 40,
                    height: 40,
                    decoration: BoxDecoration(
                      color: colors.surface,
                      shape: BoxShape.circle,
                      border: Border.all(
                        color: colors.inputBorder.withValues(
                          alpha: isDark ? 0.8 : 0.6,
                        ),
                      ),
                      boxShadow: isDark
                          ? null
                          : const [
                              BoxShadow(
                                color: Color(0x0D000000),
                                blurRadius: 8,
                                offset: Offset(0, 2),
                              ),
                            ],
                    ),
                    child: Material(
                      color: Colors.transparent,
                      shape: const CircleBorder(),
                      child: InkWell(
                        customBorder: const CircleBorder(),
                        onTap: () {
                          if (context.canPop()) {
                            context.pop();
                          } else {
                            context.go('/settings');
                          }
                        },
                        child: Icon(
                          Icons.arrow_back_ios_new,
                          size: 18,
                          color: colors.primaryText,
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          l10n.adminPanelTitle,
                          textAlign: TextAlign.start,
                          style: theme.textTheme.headlineSmall?.copyWith(
                            fontSize: 24,
                            fontWeight: FontWeight.w700,
                            color: colors.primaryText,
                          ),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          l10n.communityOverviewSubtitle,
                          textAlign: TextAlign.start,
                          style: TextStyle(
                            fontSize: 13,
                            color: colors.secondaryText,
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            Expanded(
              child: statsAsync.when(
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (error, _) => Center(
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          error is Failure
                              ? failureMessage(error, l10n)
                              : l10n.unexpectedFailure,
                          textAlign: TextAlign.center,
                          style: TextStyle(color: colors.secondaryText),
                        ),
                        const SizedBox(height: 12),
                        FilledButton(
                          onPressed: () =>
                              ref.invalidate(adminDashboardProvider),
                          child: Text(l10n.retry),
                        ),
                      ],
                    ),
                  ),
                ),
                data: (stats) => SingleChildScrollView(
                  padding: const EdgeInsets.fromLTRB(20, 12, 20, 24),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      TotalUsersHeroCard(stats: stats),
                      const SizedBox(height: 24),
                      Text(
                        l10n.reviewQueueTitle,
                        textAlign: TextAlign.start,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontSize: 18,
                          fontWeight: FontWeight.w700,
                          color: colors.primaryText,
                        ),
                      ),
                      const SizedBox(height: 12),
                      Row(
                        children: [
                          Expanded(
                            child: ReviewQueueCard(
                              icon: Icons.inbox_outlined,
                              iconColor: colors.warning,
                              iconBackground: colors.warningContainer,
                              count: stats.pendingContributions,
                              label: l10n.contributionsPendingReview,
                              onTap: () =>
                                  context.push('/admin/suggestions'),
                            ),
                          ),
                          const SizedBox(width: 14),
                          Expanded(
                            child: ReviewQueueCard(
                              icon: Icons.outlined_flag_rounded,
                              iconColor: theme.colorScheme.error,
                              iconBackground: colors.errorContainer,
                              count: stats.abuseReports,
                              label: l10n.abuseReportsLabel,
                              onTap: () => _showComingSoon(context),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 24),
                      Text(
                        l10n.needsAttentionTitle,
                        textAlign: TextAlign.start,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontSize: 18,
                          fontWeight: FontWeight.w700,
                          color: colors.primaryText,
                        ),
                      ),
                      const SizedBox(height: 12),
                      NeedsAttentionCard(
                        users: stats.needsAttentionUsers,
                        onUserTap: (user) =>
                            UserDetailSheet.show(context, user),
                      ),
                    ],
                  ),
                ),
              ),
            ),
            SafeArea(
              top: false,
              child: Padding(
                padding: const EdgeInsets.fromLTRB(20, 8, 20, 16),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    _AdminNavigationButton(
                      icon: Icons.groups_outlined,
                      label: l10n.manageUsersButton,
                      onPressed: () => context.push('/admin/users'),
                    ),
                    const SizedBox(height: 12),
                    _AdminNavigationButton(
                      icon: Icons.rate_review_outlined,
                      label: l10n.suggestionReviewButton,
                      onPressed: () => context.push('/admin/suggestions'),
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

class _AdminNavigationButton extends StatelessWidget {
  const _AdminNavigationButton({
    required this.icon,
    required this.label,
    required this.onPressed,
  });

  final IconData icon;
  final String label;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return SizedBox(
      width: double.infinity,
      height: 56,
      child: FilledButton(
        onPressed: onPressed,
        style: FilledButton.styleFrom(
          backgroundColor: theme.colorScheme.primary,
          foregroundColor: theme.colorScheme.onPrimary,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(16),
          ),
        ),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(icon, size: 22),
                const SizedBox(width: 10),
                Text(
                  label,
                  style: const TextStyle(
                    fontSize: 16,
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ],
            ),
            const Icon(Icons.chevron_right, size: 22),
          ],
        ),
      ),
    );
  }
}
