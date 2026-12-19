import 'dart:async';

import 'package:flutter/services.dart';

/// Plays a repeating alert sound + haptic pulse when the rider arrives at
/// their destination, until [stop] is called or the pulse limit is reached.
class ArrivalAlarm {
  Timer? _timer;
  int _pulses = 0;

  static const _maxPulses = 5;
  static const _interval = Duration(milliseconds: 1500);

  void start() {
    stop();
    _pulses = 0;
    _triggerOnce();
    _timer = Timer.periodic(_interval, (_) {
      if (_pulses >= _maxPulses) {
        stop();
        return;
      }
      _triggerOnce();
    });
  }

  void stop() {
    _timer?.cancel();
    _timer = null;
  }

  void _triggerOnce() {
    _pulses++;
    SystemSound.play(SystemSoundType.alert);
    HapticFeedback.heavyImpact();
  }
}
