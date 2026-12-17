import 'package:anywhere_with_you/features/home/domain/entities/district.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/district_providers.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

/// Searchable bottom sheet letting the rider pick a district as their
/// origin or destination (SCRUM-83).
class DistrictPickerSheet extends ConsumerStatefulWidget {
  const DistrictPickerSheet({super.key, required this.title});

  final String title;

  static Future<District?> show(BuildContext context, {required String title}) {
    return showModalBottomSheet<District>(
      context: context,
      isScrollControlled: true,
      useSafeArea: true,
      builder: (_) => DistrictPickerSheet(title: title),
    );
  }

  @override
  ConsumerState<DistrictPickerSheet> createState() =>
      _DistrictPickerSheetState();
}

class _DistrictPickerSheetState extends ConsumerState<DistrictPickerSheet> {
  final _searchController = TextEditingController();
  String _query = '';

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final languageCode = Localizations.localeOf(context).languageCode;
    final districtsAsync = ref.watch(districtsProvider);

    return DraggableScrollableSheet(
      expand: false,
      initialChildSize: 0.65,
      minChildSize: 0.4,
      maxChildSize: 0.9,
      builder: (context, scrollController) {
        return Padding(
          padding: EdgeInsets.only(
            left: 16,
            right: 16,
            top: 16,
            bottom: MediaQuery.viewInsetsOf(context).bottom + 16,
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(widget.title, style: theme.textTheme.titleLarge),
              const SizedBox(height: 12),
              TextField(
                key: const Key('district-search-input'),
                controller: _searchController,
                decoration: const InputDecoration(
                  prefixIcon: Icon(Icons.search),
                  hintText: 'Search districts...',
                  border: OutlineInputBorder(),
                  isDense: true,
                ),
                onChanged: (value) =>
                    setState(() => _query = value.trim().toLowerCase()),
              ),
              const SizedBox(height: 12),
              Expanded(
                child: districtsAsync.when(
                  loading: () =>
                      const Center(child: CircularProgressIndicator()),
                  error: (_, _) => Center(
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        const Text('Could not load districts.'),
                        const SizedBox(height: 8),
                        FilledButton(
                          onPressed: () => ref.invalidate(districtsProvider),
                          child: const Text('Retry'),
                        ),
                      ],
                    ),
                  ),
                  data: (districts) {
                    final filtered = _query.isEmpty
                        ? districts
                        : districts.where((d) {
                            return d.nameEn.toLowerCase().contains(_query) ||
                                d.nameAr.toLowerCase().contains(_query);
                          }).toList(growable: false);

                    if (filtered.isEmpty) {
                      return const Center(
                        child: Text('No matching districts found.'),
                      );
                    }

                    return ListView.separated(
                      controller: scrollController,
                      itemCount: filtered.length,
                      separatorBuilder: (_, _) => const Divider(height: 1),
                      itemBuilder: (context, index) {
                        final district = filtered[index];
                        return ListTile(
                          key: Key('district-item-${district.code}'),
                          leading: const Icon(Icons.location_city_outlined),
                          title: Text(district.localizedName(languageCode)),
                          subtitle: languageCode == 'ar'
                              ? Text(district.nameEn)
                              : Text(district.nameAr),
                          onTap: () => Navigator.of(context).pop(district),
                        );
                      },
                    );
                  },
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}
