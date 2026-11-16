# Product Specification — Anywhere With You

Detailed specifications for each feature. Story IDs reference USER-STORIES.md.

---

## F1. Authentication & Onboarding (Epic E1)

**Stories:** WS-1, WS-2, WS-3, WS-4, WS-5

### Sign Up (basic)
- Fields: username (unique, 3–20 chars), email (unique), password (≥ 8 chars,
  must contain letter + digit), confirm password, display name.
- Client-side validation with inline errors in the active UI language.
- On success: account created (role USER), JWT issued, land on home map.

### Google Sign-In
- One-tap / button → Google OAuth consent → backend verifies `id_token`
  (audience = our client IDs) → find-or-create user (email as identity key).
- If a username/password account exists with the same email, accounts are linked.

### Login
- Username or email + password; error message must not reveal which field failed.
- Token refresh transparent; logout invalidates refresh token.

### Admin login
- Same login form; the hardcoded admin (`admin@awy.local`) has role ADMIN.
- Admin lands on the moderation dashboard instead of the map.

**Acceptance criteria:** All three auth paths work end-to-end; unauthorized
access to `/api/admin/**` returns 403; expired access token triggers silent
refresh.

---

## F2. Home & Map (Epic E2)

**Stories:** WS-6, WS-7

- OSM-based map centered on Alexandria (fallback default: 31.20°N, 29.92°E).
- Approved segments rendered as colored polylines (color per vehicle type).
- "Locate me" FAB: requests permission, pans to GPS position, shows accuracy ring.
- Map cards: tapping a segment opens its detail sheet.

---

## F3. Contribute a Segment (Epic E3)

**Stories:** WS-8, WS-9, WS-10, WS-11

### Map-based flow (primary)
1. Choose vehicle type (microbus, shared taxi, tram, metro, public bus, ferry).
2. Tap start point on map (or use current location).
3. Tap end point on map.
4. **Trace the path** by tapping along the road the vehicle takes
   (simplification of drawing; points snap-tolerant).
5. Enter fare (EGP, decimal allowed), expected duration (minutes).
6. Attach gesture photo (camera capture preferred — gestures are hard to
   describe in words).
7. Preview → Submit → segment saved as `UNDER_REVIEW`.

### Free-text fallback flow
- For users uncomfortable with maps: named start district, named end district,
  description text ("passes by X, stops before the bridge"), fare, duration,
  optional gesture photo. Path is null; segment is usable for search only after
  an admin or trusted user traces it (marked `NEEDS_PATH`).

**Acceptance criteria:** A 6-person team member who has never seen the app
completes the map flow in < 2 minutes after one demonstration.

---

## F4. Search & Journey Suggestions (Epic E4)

**Stories:** WS-12, WS-13, WS-14, WS-15, WS-16

### Input
- Origin/destination by: current GPS, map tap, or district name autocomplete.
- Filters: vehicle types multi-select, max total fare.

### Output (result listing)
- Ranked journey cards: total time, total fare, number of transfers, segments
  summary. Sort: fastest, then cheapest.
- Journey detail view: ordered segment steps —
  `SegmentCard(vehicle icon, from → to, fare, duration, gesture thumbnail)`,
  plus computed transfer points ("Get off at X, walk 150 m, take...").

### v1 (Milestone 3, first iteration)
- Direct journeys only: one segment whose path's start is near origin and end
  near destination (or passing within threshold of both).

### v2 (Milestone 3, second iteration)
- Multi-segment: server-side composition of 2–3 segments; transfer points
  computed from path geometry proximity (sampled points within ~150 m).
- Fallback: if no full journey found, return nearest partial options ("Get to
  station X, then no data — yet. Contribute!").

**Acceptance criteria:** Searching Raml → Agami returns at least the known
shared-taxi journey when data exists; results appear < 3 s; zero-result screen
invites contribution.

---

## F5. Trip Mode (Epic E5)

**Stories:** WS-17, WS-18

- Start from journey detail → fullscreen map, current position live.
- Off-route tolerance: warn ("You seem off the planned path") but never
  re-plan (per product decision FR-T3).
- Proximity alerts: vibration + banner when within ~300 m of transfer point or
  destination ("Get off at the next stop").
- Screen stays awake; low-power mode optional.

---

## F6. Community & Trust (Epic E6)

**Stories:** WS-19 … WS-24

- **Comments:** plain text on a segment; newest first; author + time; own
  comments deletable; admin can remove any.
- **Confirmation ("still accurate"):** one per user per segment; segment detail
  shows count and last-confirmed date.
- **Suggest-a-change:** pick field → propose new value → optional note → queued
  for admin. Contributor of the segment is notified in-app.
- **Report:** reason dropdown (wrong info / inappropriate / duplicate / other)
  + optional note → admin queue.
- **Favorites:** save segment or journey plan snapshot; favorites listing with
  quick actions (view, start trip, remove).

---

## F7. Admin Moderation (Epic E7)

**Stories:** WS-25 … WS-29

- Dashboard: counts (pending segments, pending suggestions, open reports,
  active users).
- Review queues as listings with filters; approve/reject with mandatory reason
  on reject (shown to contributor).
- User management listing: search, activate/deactivate, promote/demote role.
- All moderation actions audit-logged (actor, action, target, timestamp).

---

## F8. Localization (cross-cutting)

- Every string externalized from day one (Flutter `l10n`); Arabic default.
- Full RTL layout mirroring; numerals follow locale; EGP amounts formatted
  per locale.
