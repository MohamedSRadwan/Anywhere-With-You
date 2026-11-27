import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/features/contribute/data/models/terminal_suggestion_draft.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/contribute_providers.dart';
import 'package:latlong2/latlong.dart';

class SuggestTerminalState {
  const SuggestTerminalState({
    this.terminalType = TerminalType.microbusStop,
    this.selectedLocation,
    this.isSubmitting = false,
  });

  final TerminalType terminalType;
  final LatLng? selectedLocation;
  final bool isSubmitting;

  SuggestTerminalState copyWith({
    TerminalType? terminalType,
    LatLng? selectedLocation,
    bool clearLocation = false,
    bool? isSubmitting,
  }) {
    return SuggestTerminalState(
      terminalType: terminalType ?? this.terminalType,
      selectedLocation: clearLocation
          ? null
          : (selectedLocation ?? this.selectedLocation),
      isSubmitting: isSubmitting ?? this.isSubmitting,
    );
  }
}

final suggestTerminalProvider =
    NotifierProvider<SuggestTerminalNotifier, SuggestTerminalState>(
      SuggestTerminalNotifier.new,
    );

class SuggestTerminalNotifier extends Notifier<SuggestTerminalState> {
  @override
  SuggestTerminalState build() => const SuggestTerminalState();

  void setTerminalType(TerminalType type) {
    state = state.copyWith(terminalType: type);
  }

  void setLocation(LatLng? location) {
    if (location == null) {
      state = state.copyWith(clearLocation: true);
    } else {
      state = state.copyWith(selectedLocation: location);
    }
  }

  Future<bool> submit({
    required String terminalName,
    String? notes,
  }) async {
    final location = state.selectedLocation;
    if (state.isSubmitting || location == null) return false;
    state = state.copyWith(isSubmitting: true);
    try {
      await ref
          .read(contributeRepositoryProvider)
          .submitTerminalSuggestion(
            TerminalSuggestionDraft(
              terminalType: state.terminalType,
              location: location,
              terminalName: terminalName,
              notes: notes,
            ),
          );
      await ref.read(myContributionsProvider.notifier).refreshFirstPage();
      reset();
      return true;
    } catch (_) {
      state = state.copyWith(isSubmitting: false);
      return false;
    }
  }

  void reset() {
    state = const SuggestTerminalState();
  }
}
