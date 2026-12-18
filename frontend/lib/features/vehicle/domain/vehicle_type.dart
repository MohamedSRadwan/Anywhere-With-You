import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:material_ui/material_ui.dart';

enum VehicleType {
  microbus,
  minivan,
  bus,
  train;

  String get api => switch (this) {
    VehicleType.microbus => 'MICROBUS',
    VehicleType.minivan => 'MINIVAN',
    VehicleType.bus => 'BUS',
    VehicleType.train => 'TRAIN',
  };

  String displayName(AppLocalizations l10n) => switch (this) {
    VehicleType.microbus => l10n.vehicleMicrobus,
    VehicleType.minivan => l10n.vehicleMinivan,
    VehicleType.bus => l10n.vehicleBus,
    VehicleType.train => l10n.vehicleTrain,
  };

  Color get color => switch (this) {
    VehicleType.microbus => const Color(0xFFF4B400),
    VehicleType.minivan => const Color(0xFF34A853),
    VehicleType.bus => const Color(0xFF4285F4),
    VehicleType.train => const Color(0xFF16A34A),
  };

  static VehicleType fromApi(String value) => switch (value) {
    'MICROBUS' => VehicleType.microbus,
    'MINIVAN' => VehicleType.minivan,
    'BUS' => VehicleType.bus,
    'TRAIN' => VehicleType.train,
    _ => throw FormatException('Unknown vehicle type: $value'),
  };
}
