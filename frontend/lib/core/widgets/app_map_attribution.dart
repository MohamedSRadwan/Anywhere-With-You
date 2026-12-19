import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

/// Shared OpenStreetMap attribution layer for `FlutterMap` instances.
class AppMapAttribution extends StatelessWidget {
  const AppMapAttribution({super.key});

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;

    return ExpandableAttributionLayer(
      expandedBuilder: (context) => GestureDetector(
        onTap: () => launchUrl(
          Uri.parse('https://openstreetmap.org/copyright'),
        ),
        child: Text(
          l10n.osmContributors,
          style: Theme.of(context).textTheme.bodySmall?.copyWith(
            decoration: TextDecoration.underline,
          ),
        ),
      ),
    );
  }
}
