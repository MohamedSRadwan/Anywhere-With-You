// import 'package:flutter_riverpod/flutter_riverpod.dart';
// import 'package:flutter_test/flutter_test.dart';
// import 'package:anywhere_with_you/features/contribute/data/models/contribution_item.dart';
// import 'package:anywhere_with_you/features/contribute/data/models/route_suggestion_draft.dart';
// import 'package:anywhere_with_you/features/contribute/data/repositories/mock_contribute_repository.dart';
// import 'package:anywhere_with_you/features/contribute/presentation/providers/suggest_route_notifier.dart';
// import 'package:latlong2/latlong.dart';

// void main() {
//   group('SuggestRouteNotifier', () {
//     test('adds points, calculates Haversine distance, undoes, reverses, clears', () {
//       final container = ProviderContainer();
//       addTearDown(container.dispose);

//       final notifier = container.read(suggestRouteProvider.notifier);

//       expect(container.read(suggestRouteProvider).points, isEmpty);
//       expect(container.read(suggestRouteProvider).distanceKm, 0);

//       const p1 = LatLng(31.2001, 29.9187);
//       const p2 = LatLng(31.2156, 29.9553);
//       const p3 = LatLng(31.2400, 29.9700);

//       notifier.addPoint(p1);
//       expect(container.read(suggestRouteProvider).points, [p1]);
//       expect(container.read(suggestRouteProvider).distanceKm, 0);

//       notifier.addPoint(p2);
//       final d12 = container.read(suggestRouteProvider).distanceKm;
//       expect(d12, greaterThan(3.0));
//       expect(d12, lessThan(5.0));

//       notifier.addPoint(p3);
//       final d123 = container.read(suggestRouteProvider).distanceKm;
//       expect(d123, greaterThan(d12));

//       notifier.reversePoints();
//       expect(container.read(suggestRouteProvider).points, [p3, p2, p1]);
//       expect(container.read(suggestRouteProvider).distanceKm, closeTo(d123, 0.0001));

//       notifier.undoLastPoint();
//       expect(container.read(suggestRouteProvider).points, [p3, p2]);

//       notifier.clearPoints();
//       expect(container.read(suggestRouteProvider).points, isEmpty);
//       expect(container.read(suggestRouteProvider).distanceKm, 0);
//     });
//   });

//   group('MockContributeRepository', () {
//     test('paginates 8 seeded items into 3 pages of size 3 and prepends new items', () async {
//       final repo = MockContributeRepository(now: DateTime(2026, 11, 27));

//       final page1 = await repo.getMyContributions(page: 1, pageSize: 3);
//       expect(page1.totalItems, 8);
//       expect(page1.totalPages, 3);
//       expect(page1.items.length, 3);

//       final page2 = await repo.getMyContributions(page: 2, pageSize: 3);
//       expect(page2.items.length, 3);

//       final page3 = await repo.getMyContributions(page: 3, pageSize: 3);
//       expect(page3.items.length, 2);

//       await repo.submitRouteSuggestion(
//         const RouteSuggestionDraft(
//           vehicleType: VehicleType.microbus,
//           points: [LatLng(31.2001, 29.9187), LatLng(31.2156, 29.9553)],
//           distanceKm: 3.88,
//           routeName: 'سيدي جابر – محطة الرمل',
//           mainRoad: 'الكورنيش',
//           fareEgp: 6,
//         ),
//       );

//       final updatedPage1 = await repo.getMyContributions(page: 1, pageSize: 3);
//       expect(updatedPage1.totalItems, 9);
//       expect(updatedPage1.items.first.title, 'سيدي جابر – محطة الرمل');
//       expect(updatedPage1.items.first.status, ContributionStatus.pending);
//     });
//   });
// }
