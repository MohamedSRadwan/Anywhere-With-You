import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

enum VehicleType {
  microbus,
  minivan,
  bus;

  String get api => switch (this) {
    VehicleType.microbus => 'MICROBUS',
    VehicleType.minivan => 'MINIVAN',
    VehicleType.bus => 'BUS',
  };

  String displayName(AppLocalizations l10n) => switch (this) {
    VehicleType.microbus => l10n.vehicleMicrobus,
    VehicleType.minivan => l10n.vehicleMinivan,
    VehicleType.bus => l10n.vehicleBus,
  };

  Color get color => switch (this) {
    VehicleType.microbus => const Color(0xFFF4B400),
    VehicleType.minivan => const Color(0xFF34A853),
    VehicleType.bus => const Color(0xFF4285F4),
  };

  static VehicleType fromApi(String value) => switch (value) {
    'MICROBUS' => VehicleType.microbus,
    'MINIVAN' => VehicleType.minivan,
    'BUS' => VehicleType.bus,
    _ => throw FormatException('Unknown vehicle type: $value'),
  };
}
