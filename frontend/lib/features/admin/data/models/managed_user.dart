import 'package:freezed_annotation/freezed_annotation.dart';

part 'managed_user.freezed.dart';

/// Role assigned to a user in the community management list.
enum ManagedUserRole {
  user,
  moderator,
  admin,
}

/// Account activation state of a managed user.
enum ManagedUserStatus {
  active,
  deactivated,
}

/// User record displayed in Admin Panel & Manage Users.
@freezed
abstract class ManagedUser with _$ManagedUser {
  const ManagedUser._();

  const factory ManagedUser({
    required String id,
    required String name,
    required String email,
    required ManagedUserRole role,
    required ManagedUserStatus status,
    required int contributions,
    required int reports,
  }) = _ManagedUser;

  bool get isActive => status == ManagedUserStatus.active;
  bool get isModerator => role == ManagedUserRole.moderator;
  bool get isAdmin => role == ManagedUserRole.admin;

  String get initial {
    final trimmed = name.trim();
    if (trimmed.isEmpty) return '?';
    return String.fromCharCode(trimmed.runes.first).toUpperCase();
  }
}
