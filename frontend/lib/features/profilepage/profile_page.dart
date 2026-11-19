import 'package:material_ui/material_ui.dart';
import 'models/favorite_place.dart';
import 'widgets/favorite_places_section.dart';
import 'widgets/profile_header.dart';
import 'widgets/profile_menu_card.dart';
import 'widgets/user_info_card.dart';
import 'package:go_router/go_router.dart';
import 'package:frontend/localization/app_localizations.dart';

class ProfilePage extends StatefulWidget {
  const ProfilePage({super.key});

  @override
  State<ProfilePage> createState() => _ProfilePageState();
}

class _ProfilePageState extends State<ProfilePage> {
  // TODO: replace with real user + places from your data layer.
  final String _name = 'محمد أحمد';
  final String _email = 'mohamed@email.com';

  final List<FavoritePlace> _places = [
    const FavoritePlace(
      id: '1',
      title: 'البيت',
      subtitle: 'سموحة، الإسكندرية',
      type: FavoritePlaceType.home,
    ),
    const FavoritePlace(
      id: '2',
      title: 'الشغل',
      subtitle: 'محطة الرمل، الإسكندرية',
      type: FavoritePlaceType.work,
    ),
    const FavoritePlace(
      id: '3',
      title: 'الكلية',
      subtitle: 'الشاطبي، الإسكندرية',
      type: FavoritePlaceType.other,
    ),
  ];

  void _onSettingsTap() {
    context.go('/settings');
  }

  void _onContributionsTap() {
    // TODO: navigate to contributions
  }

  void _onLogoutTap() {
    // TODO: sign out
  }

  void _onAddPlace() {
    // TODO: open add-place flow
  }

  void _onEditPlace(FavoritePlace place) {
    // TODO: open edit-place flow
  }

  void _onDeletePlace(FavoritePlace place) {
    setState(() => _places.removeWhere((p) => p.id == place.id));
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final textDirection = Localizations.localeOf(context).languageCode == 'ar'
        ? TextDirection.rtl
        : TextDirection.ltr;

    return Directionality(
      textDirection: textDirection,
      child: Scaffold(
        body: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                ProfileHeader(
                  title: l10n.profileTitle,
                  onSettingsTap: _onSettingsTap,
                ),
                const SizedBox(height: 16),
                UserInfoCard(name: _name, email: _email),
                const SizedBox(height: 24),
                FavoritePlacesSection(
                  places: _places,
                  onAdd: _onAddPlace,
                  onEdit: _onEditPlace,
                  onDelete: _onDeletePlace,
                ),
                const SizedBox(height: 16),
                ProfileMenuCard(
                  onContributionsTap: _onContributionsTap,
                  onSettingsTap: _onSettingsTap,
                  onLogoutTap: _onLogoutTap,
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
