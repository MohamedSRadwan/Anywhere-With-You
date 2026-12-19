import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/failure_messages.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/admin_dashboard_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/manage_users_provider.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

/// Modal bottom sheet for inspecting a user, toggling active status, and
/// (for ADMIN only) promoting/demoting moderator privileges.
class UserDetailSheet extends ConsumerStatefulWidget {
  const UserDetailSheet({super.key, required this.user});

  final ManagedUser user;

  static Future<void> show(BuildContext context, ManagedUser user) {
    return showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      useSafeArea: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (_) => UserDetailSheet(user: user),
    );
  }

  @override
  ConsumerState<UserDetailSheet> createState() => _UserDetailSheetState();
}

class _UserDetailSheetState extends ConsumerState<UserDetailSheet> {
  late ManagedUser _user = widget.user;
  bool _busy = false;

  bool get _isSelf {
    final currentEmail = ref
        .read(storedAuthDataProvider)
        .value
        ?.email
        .trim()
        .toLowerCase();
    return currentEmail != null &&
        _user.email.trim().toLowerCase() == currentEmail;
  }

  Future<void> _toggleActive() async {
    final isAdmin = ref.read(isAdminProvider);
    if (_busy || _isSelf || (!isAdmin && _user.isAdmin)) return;
    setState(() => _busy = true);
    try {
      final updated = await ref
          .read(manageUsersProvider.notifier)
          .toggleUserActive(_user.id);
      if (!mounted) return;
      if (updated != null) {
        setState(() {
          _user = updated;
          _busy = false;
        });
        final l10n = AppLocalizations.of(context)!;
        ScaffoldMessenger.of(context)
          ..hideCurrentSnackBar()
          ..showSnackBar(
            SnackBar(
              content: Text(
                updated.isActive
                    ? l10n.accountActivatedSnackbar(updated.name)
                    : l10n.accountDeactivatedSnackbar(updated.name),
              ),
            ),
          );
      } else {
        setState(() => _busy = false);
      }
    } on Failure catch (failure) {
      if (!mounted) return;
      setState(() => _busy = false);
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            content: Text(
              failureMessage(failure, AppLocalizations.of(context)!),
            ),
          ),
        );
    } catch (_) {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _toggleModeratorRole() async {
    if (_busy || _isSelf || _user.isAdmin || !ref.read(isAdminProvider)) return;
    setState(() => _busy = true);
    final nextRole = _user.isModerator
        ? ManagedUserRole.user
        : ManagedUserRole.moderator;
    try {
      final updated = await ref
          .read(manageUsersProvider.notifier)
          .setUserRole(_user.id, nextRole);
      if (!mounted) return;
      if (updated != null) {
        setState(() {
          _user = updated;
          _busy = false;
        });
        final l10n = AppLocalizations.of(context)!;
        ScaffoldMessenger.of(context)
          ..hideCurrentSnackBar()
          ..showSnackBar(
            SnackBar(
              content: Text(
                updated.isModerator
                    ? l10n.userPromotedSnackbar(updated.name)
                    : l10n.userDemotedSnackbar(updated.name),
              ),
            ),
          );
      } else {
        setState(() => _busy = false);
      }
    } on Failure catch (failure) {
      if (!mounted) return;
      setState(() => _busy = false);
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(
            content: Text(
              failureMessage(failure, AppLocalizations.of(context)!),
            ),
          ),
        );
    } catch (_) {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final isDark = theme.brightness == Brightness.dark;
    final isAdmin = ref.watch(isAdminProvider);
    final currentEmail = ref
        .watch(storedAuthDataProvider)
        .value
        ?.email
        .trim()
        .toLowerCase();
    final isSelf =
        currentEmail != null &&
        _user.email.trim().toLowerCase() == currentEmail;
    final canEditTarget = !isSelf && (isAdmin || !_user.isAdmin);

    final avatarBg = _user.isAdmin
        ? theme.colorScheme.primary
        : _user.isModerator
        ? colors.secondary
        : (isDark ? colors.surfaceVariant : const Color(0xFFE8EDF5));
    final avatarFg = _user.isAdmin
        ? theme.colorScheme.onPrimary
        : _user.isModerator
        ? Colors.white
        : theme.colorScheme.primary;

    final roleBg = (_user.isAdmin || _user.isModerator)
        ? (isDark ? const Color(0xFF1E2D45) : const Color(0xFFE8EEF7))
        : (isDark ? const Color(0xFF15343A) : const Color(0xFFE0F4F6));
    final roleFg = (_user.isAdmin || _user.isModerator)
        ? theme.colorScheme.primary
        : colors.secondary;

    final tealBannerBg = isDark
        ? const Color(0xFF15343A)
        : const Color(0xFFE0F4F6);

    return Container(
      decoration: BoxDecoration(
        color: colors.surface,
        borderRadius: const BorderRadius.vertical(top: Radius.circular(28)),
      ),
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 24),
      child: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Stack(
              alignment: Alignment.center,
              children: [
                Container(
                  width: 40,
                  height: 4,
                  decoration: BoxDecoration(
                    color: colors.inputBorder,
                    borderRadius: BorderRadius.circular(999),
                  ),
                ),
                Align(
                  alignment: AlignmentDirectional.centerEnd,
                  child: Container(
                    width: 36,
                    height: 36,
                    decoration: BoxDecoration(
                      color: colors.surfaceVariant,
                      shape: BoxShape.circle,
                    ),
                    child: IconButton(
                      padding: EdgeInsets.zero,
                      onPressed: () => Navigator.of(context).pop(),
                      icon: Icon(
                        Icons.close_rounded,
                        size: 20,
                        color: colors.secondaryText,
                      ),
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 8),
            Container(
              width: 72,
              height: 72,
              decoration: BoxDecoration(
                color: avatarBg,
                shape: BoxShape.circle,
              ),
              child: Center(
                child: Text(
                  _user.initial,
                  style: TextStyle(
                    fontSize: 26,
                    fontWeight: FontWeight.w700,
                    color: avatarFg,
                  ),
                ),
              ),
            ),
            const SizedBox(height: 14),
            Text(
              _user.name,
              textAlign: TextAlign.center,
              style: theme.textTheme.headlineSmall?.copyWith(
                fontSize: 22,
                fontWeight: FontWeight.w700,
                color: colors.primaryText,
              ),
            ),
            const SizedBox(height: 4),
            Directionality(
              textDirection: TextDirection.ltr,
              child: Text(
                _user.email,
                textAlign: TextAlign.center,
                style: TextStyle(fontSize: 13, color: colors.secondaryText),
              ),
            ),
            const SizedBox(height: 10),
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                _BadgePill(
                  label: _user.isActive
                      ? l10n.statusActive
                      : l10n.statusDeactivated,
                  background: _user.isActive
                      ? colors.successContainer
                      : colors.errorContainer,
                  foreground: _user.isActive
                      ? colors.success
                      : theme.colorScheme.error,
                ),
                const SizedBox(width: 8),
                _BadgePill(
                  label: _user.isAdmin
                      ? l10n.roleAdmin
                      : _user.isModerator
                      ? l10n.roleModerator
                      : l10n.roleUser,
                  background: roleBg,
                  foreground: roleFg,
                ),
              ],
            ),
            const SizedBox(height: 20),
            Container(
              width: double.infinity,
              padding: const EdgeInsets.symmetric(vertical: 16),
              decoration: BoxDecoration(
                color: colors.surfaceVariant,
                borderRadius: BorderRadius.circular(16),
              ),
              child: IntrinsicHeight(
                child: Row(
                  children: [
                    Expanded(
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            '${_user.contributions}',
                            style: TextStyle(
                              fontSize: 22,
                              fontWeight: FontWeight.w800,
                              color: colors.primaryText,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            l10n.contributionsLabel,
                            style: TextStyle(
                              fontSize: 12,
                              color: colors.secondaryText,
                            ),
                          ),
                        ],
                      ),
                    ),
                    VerticalDivider(
                      color: colors.inputBorder,
                      width: 1,
                      thickness: 1,
                    ),
                    Expanded(
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            '${_user.reports}',
                            style: TextStyle(
                              fontSize: 22,
                              fontWeight: FontWeight.w800,
                              color: _user.reports >= 5
                                  ? theme.colorScheme.error
                                  : colors.primaryText,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            l10n.reportsLabel,
                            style: TextStyle(
                              fontSize: 12,
                              color: colors.secondaryText,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
            if (isSelf) ...[
              const SizedBox(height: 14),
              Container(
                width: double.infinity,
                padding: const EdgeInsets.symmetric(
                  vertical: 14,
                  horizontal: 16,
                ),
                decoration: BoxDecoration(
                  color: tealBannerBg,
                  borderRadius: BorderRadius.circular(14),
                ),
                child: Text(
                  l10n.cannotEditOwnAccountMessage,
                  textAlign: TextAlign.center,
                  style: TextStyle(
                    fontSize: 14,
                    fontWeight: FontWeight.w600,
                    color: colors.secondary,
                  ),
                ),
              ),
            ] else if (canEditTarget) ...[
              const SizedBox(height: 14),
              Container(
                width: double.infinity,
                padding: const EdgeInsets.symmetric(
                  horizontal: 16,
                  vertical: 14,
                ),
                decoration: BoxDecoration(
                  color: colors.surface,
                  borderRadius: BorderRadius.circular(16),
                  border: Border.all(color: colors.inputBorder),
                ),
                child: Row(
                  children: [
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            l10n.accountActiveLabel,
                            textAlign: TextAlign.start,
                            style: TextStyle(
                              fontSize: 15,
                              fontWeight: FontWeight.w700,
                              color: colors.primaryText,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            _user.isActive
                                ? l10n.accountActiveSubtitle
                                : l10n.accountDeactivatedSubtitle,
                            textAlign: TextAlign.start,
                            style: TextStyle(
                              fontSize: 12,
                              color: colors.secondaryText,
                            ),
                          ),
                        ],
                      ),
                    ),
                    Switch(
                      value: _user.isActive,
                      onChanged: _busy ? null : (_) => _toggleActive(),
                      activeThumbColor: theme.colorScheme.onPrimary,
                      activeTrackColor: theme.colorScheme.primary,
                      inactiveTrackColor: colors.surfaceVariant,
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              if (isAdmin && !_user.isAdmin)
                SizedBox(
                  width: double.infinity,
                  height: 52,
                  child: _user.isModerator
                      ? OutlinedButton.icon(
                          onPressed: _busy ? null : _toggleModeratorRole,
                          style: OutlinedButton.styleFrom(
                            foregroundColor: theme.colorScheme.primary,
                            side: BorderSide(
                              color: theme.colorScheme.primary,
                              width: 1.5,
                            ),
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(14),
                            ),
                            textStyle: const TextStyle(
                              fontSize: 15,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          icon: const Icon(
                            Icons.remove_moderator_outlined,
                            size: 20,
                          ),
                          label: Text(l10n.removeModeratorButton),
                        )
                      : FilledButton.icon(
                          onPressed: _busy ? null : _toggleModeratorRole,
                          style: FilledButton.styleFrom(
                            backgroundColor: theme.colorScheme.primary,
                            foregroundColor: theme.colorScheme.onPrimary,
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(14),
                            ),
                            textStyle: const TextStyle(
                              fontSize: 15,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          icon: const Icon(
                            Icons.verified_user_outlined,
                            size: 20,
                          ),
                          label: Text(l10n.promoteToModeratorButton),
                        ),
                )
              else if (!isAdmin)
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.symmetric(
                    vertical: 14,
                    horizontal: 16,
                  ),
                  decoration: BoxDecoration(
                    color: tealBannerBg,
                    borderRadius: BorderRadius.circular(14),
                  ),
                  child: Text(
                    l10n.onlyAdminCanPromoteMessage,
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      fontSize: 14,
                      fontWeight: FontWeight.w600,
                      color: colors.secondary,
                    ),
                  ),
                ),
              const SizedBox(height: 12),
              SizedBox(
                width: double.infinity,
                height: 52,
                child: _user.isActive
                    ? FilledButton.icon(
                        onPressed: _busy ? null : _toggleActive,
                        style: FilledButton.styleFrom(
                          backgroundColor: colors.errorContainer,
                          foregroundColor: theme.colorScheme.error,
                          elevation: 0,
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(14),
                          ),
                          textStyle: const TextStyle(
                            fontSize: 15,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        icon: const Icon(Icons.person_off_outlined, size: 20),
                        label: Text(l10n.deactivateAccountButton),
                      )
                    : FilledButton.icon(
                        onPressed: _busy ? null : _toggleActive,
                        style: FilledButton.styleFrom(
                          backgroundColor: colors.accent,
                          foregroundColor: colors.onAccent,
                          elevation: 0,
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(14),
                          ),
                          textStyle: const TextStyle(
                            fontSize: 15,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        icon: const Icon(
                          Icons.person_add_alt_1_outlined,
                          size: 20,
                        ),
                        label: Text(l10n.activateAccountButton),
                      ),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _BadgePill extends StatelessWidget {
  const _BadgePill({
    required this.label,
    required this.background,
    required this.foreground,
  });

  final String label;
  final Color background;
  final Color foreground;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 5),
      decoration: BoxDecoration(
        color: background,
        borderRadius: BorderRadius.circular(999),
      ),
      child: Text(
        label,
        style: TextStyle(
          fontSize: 12,
          fontWeight: FontWeight.w600,
          color: foreground,
        ),
      ),
    );
  }
}
