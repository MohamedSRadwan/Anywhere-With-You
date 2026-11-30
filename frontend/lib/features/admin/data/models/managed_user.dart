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
class ManagedUser {
  const ManagedUser({
    required this.id,
    required this.name,
    required this.email,
    required this.role,
    required this.status,
    required this.contributions,
    required this.reports,
  });

  final String id;
  final String name;
  final String email;
  final ManagedUserRole role;
  final ManagedUserStatus status;
  final int contributions;
  final int reports;

  bool get isActive => status == ManagedUserStatus.active;
  bool get isModerator => role == ManagedUserRole.moderator;
  bool get isAdmin => role == ManagedUserRole.admin;

  String get initial {
    final trimmed = name.trim();
    if (trimmed.isEmpty) return '?';
    return String.fromCharCode(trimmed.runes.first).toUpperCase();
  }

  ManagedUser copyWith({
    String? id,
    String? name,
    String? email,
    ManagedUserRole? role,
    ManagedUserStatus? status,
    int? contributions,
    int? reports,
  }) {
    return ManagedUser(
      id: id ?? this.id,
      name: name ?? this.name,
      email: email ?? this.email,
      role: role ?? this.role,
      status: status ?? this.status,
      contributions: contributions ?? this.contributions,
      reports: reports ?? this.reports,
    );
  }
}
