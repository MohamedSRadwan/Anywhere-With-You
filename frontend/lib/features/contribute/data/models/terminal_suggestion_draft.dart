import 'package:latlong2/latlong.dart';

/// Transit terminal category for a suggested stop.
enum TerminalType {
  microbusStop,
  minivanStop,
  tuktukStop,
}

/// Payload submitted when suggesting a new transit terminal.
class TerminalSuggestionDraft {
  const TerminalSuggestionDraft({
    required this.terminalType,
    required this.location,
    required this.terminalName,
    this.notes,
  });

  final TerminalType terminalType;
  final LatLng location;
  final String terminalName;
  final String? notes;
}
