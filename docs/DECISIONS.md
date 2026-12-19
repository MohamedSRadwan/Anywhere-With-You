# Architecture Decision Records — Anywhere With You

Format: context → decision → consequences.

## ADR-001: Flutter instead of a course-listed web frontend
- **Context:** Course lists React / React Native / Angular / JavaFX; team has 4/6
  members fluent in Flutter, 2 with production L10n experience; primary use case
  is people *on the street*.
- **Decision:** Flutter mobile app is the primary client. The backend exposes a
  clean REST API so a React web client can be added later without backend change.

## ADR-002: OpenStreetMap instead of Google Maps
- **Context:** Google Maps Platform requires billing account + API keys and its
  coverage of informal transit is the very gap we're solving; OSM is free,
  keyless for raster tiles, and aligns with the crowdsourced ethos.
- **Decision:** `flutter_map` + OSM raster tiles; Nominatim-style geocoding only
  via our own district list (no external geocoder dependency in v1).
- **Consequences:** No per-load cost; tile usage policy must be respected
  (caching, user-agent). Turn-by-turn navigation is out of scope anyway.

## ADR-003: Segment = atomic contribution unit
- **Context:** Alternative was contributors adding complete door-to-door routes
  ("recipes"). That duplicates data and stales quickly.
- **Decision:** Contributors add exactly one transportation means per
  contribution (start, end, traced path, fare, duration, gesture photo).
  Journeys are *composed* by the system.
- **Consequences:** Requires a routing/composition engine (M3) — accepted as the
  project's core engineering challenge. Each contribution is small (< 2 min),
  raising data volume and freshness.

## ADR-004: Transfer points computed by the system, not contributors
- **Context:** Riders shouldn't need to know interchange topology; contributors
  only know their own line.
- **Decision:** Transfer points are derived from segment path geometry
  (sampled points within ~150 m across segments). v1 without PostGIS: bbox
  prefilter + haversine; M3 evaluates PostGIS LineString intersection.
- **Consequences:** Accuracy bounded by traced-path quality → confirmation &
  suggest-a-change features become load-bearing (ADR-006).

## ADR-005: Hand gesture = photo, not enum or text
- **Context:** Gestures are visual and varied; a dropdown can't capture them and
  text descriptions like "raise two fingers" are ambiguous across lines.
- **Decision:** Gesture is a camera/gallery photo attached to the segment,
  displayed as a thumbnail in journey steps.
- **Consequences:** Media pipeline (validation, resize, storage) needed from M1;
  moderation must include photos.

## ADR-006: Lightweight trust model (comments + confirmations + suggest-a-change)
- **Context:** Fares change with fuel prices; informal lines shift. Full
  reputation system is out of scope for a course project.
- **Decision:** One-confirmation-per-user counts + last-confirmed date displayed;
  field-level change suggestions routed to admin queue.
- **Consequences:** Admin workload is the bottleneck → keep moderation UI
  extremely fast (queue + one-tap actions) in M2.

## ADR-007: No ride-hailing integration (Uber/Careem)
- **Context:** Target rider can't afford/choose ride-hailing; no public API for
  live drivers/prices (Careem merged into Uber in Egypt, leaving one provider).
- **Decision:** Out of scope, permanently. Product remains purely informational
  about public means.
- **Consequences:** No third-party dependency or ToS risk; keeps the domain
  story coherent ("public transport only").

## ADR-008: PostGIS deferred to M3 evaluation
- **Context:** Team knows PostgreSQL, not PostGIS; geo workload in v1–v2 is
  modest (Alexandria-scale).
- **Decision:** Store lat/lng doubles + ordered path points; haversine + bbox in
  Java. Re-evaluate at M3 when transfer-point queries land.
- **Consequences:** Zero learning-blocker risk early; possible M3 migration of
  path storage (isolated behind PathService).

## ADR-009: Stateless JWT sessions
- **Context:** Stateless API eases horizontal scaling and matches mobile clients.
- **Decision:** 15-min access tokens + 30-day rotating refresh tokens stored in
  secure device storage; reuse detection revokes token family.
- **Consequences:** No server-side session store; logout = refresh-token
  invalidation.

## ADR-010: Monolith, single deployable
- **Context:** Team size 6, 3 sprints, course scale.
- **Decision:** One Spring Boot deployable behind Docker Compose.
- **Consequences:** Fastest iteration; service boundaries inside the monolith
  (per package) keep a future split possible.

## ADR-011: Free-text fallback for map-shy contributors
- **Context:** Many locals can't use maps but hold key route knowledge.
- **Decision:** Contribution flow accepts named districts + description text
  with no path; such segments enter NEEDS_PATH status until a path is traced
  (admin or any user via suggest-a-change with map).
- **Consequences:** Search excludes NEEDS_PATH segments from journey composition
  (no geometry) but shows them in browse listings.

## ADR-012: Riverpod as the single Flutter state-management choice
- **Context:** Flutter offers many options; consistency beats taste.
- **Decision:** Riverpod everywhere; feature-first folder structure.
- **Consequences:** One pattern to learn/review; no mixed-provider codebase.

## ADR-013: Arabic-first localization
- **Context:** Market is Alexandria; two members have L10n experience.
- **Decision:** ARB files from day one, Arabic default with full RTL; server
  messages carry stable codes, not translated strings.
- **Consequences:** Zero retrofit cost; doubles as a differentiator vs. imported apps.
