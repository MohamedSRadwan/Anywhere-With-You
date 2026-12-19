# Implementation Plan — Anywhere With You

Agile delivery: each milestone is a complete iteration (requirements → design →
implementation → testing → demo). Working software every sprint; priorities from
the backlog in USER-STORIES.md. Git branching per course model:
`main` ← `milestone_x` ← `milestone_x/feat-[JIRA_ID]-[DESC]`.

Team of 6 — rotating pairs, every member opens ≥ 1 PR and reviews ≥ 1 PR per
milestone (course requirement). Jira stories carry estimates & logged time.

Roles below are *primary* assignments, not silos; pairing crosses roles.

---

## Milestone 1 — Foundation + Contribution Core
**Due: Saturday, 14 November 2026**

**Goal:** A signed-in user can see the Alexandria map, locate themselves, and
contribute a fully-specified segment with gesture photo. Admin can sign in.

| Area | Scope |
|---|---|
| Backend | Project skeleton, Security + JWT (signup/login/refresh), Google id_token login, user entity/profile, vehicle_types seed, Segment CRUD + multipart photo upload, SegmentRepository + nearby query, global error handling (RFC 7807) |
| Mobile | App shell + navigation, AR/EN localization from day one, auth screens (signup/login/Google button), home map (flutter_map/OSM), locate-me, contribute flow (type → start/end tap → path trace → fare/duration → gesture photo), my-contributions listing |
| Infra | Docker Compose (app + Postgres), GitHub Actions: build + unit tests on PR |
| Testing | Unit tests for AuthService, SegmentService, GeoMath; integration tests for auth + segment CRUD; coverage ≥ 60% backend |

**Stories:** WS-1…WS-11 (from USER-STORIES.md).

**Stretch (only if ahead):** segment detail bottom-sheet on map tap.

**M1 Definition of Done:** release APK (not dev run) installable & demoable;
backend executable JAR; all unit + integration tests green in CI; Jira board
updated with logged time; PRs linked to stories.

---

## Milestone 2 — Community, Trust & Moderation
**Due: Saturday, 28 November 2026**

**Goal:** The community layer exists and an admin can keep data clean. Zero
content is public without review.

| Area | Scope |
|---|---|
| Backend | Comments CRUD, confirmations, change-suggestions queue + apply flow, reports, favorites (segments), admin dashboard counts, review queues + moderate endpoints, user management (list/status/promote), audit log |
| Mobile | Comments UI, confirm button, suggest-a-change form, favorites (add/list/remove), admin dashboard + queues + review screens, free-text fallback contribution flow, notifications in-app (contribution accepted/rejected, suggestion applied) |
| Infra | Coverage gate raised toward 70%; seed data script for demo |
| Testing | Service tests for moderation state machine; integration tests for community endpoints; regression suite must stay green |

**Stories:** WS-12…WS-22, WS-25…WS-29.

**Definition of Done:** same as M1 + admin demo path rehearsed (review a segment
end-to-end on stage).

---

## Milestone 3 — Routing Engine, Trip Mode & Polish
**Due: Saturday, 12 December 2026**

**Goal:** The product's core promise — search and get a journey with transfers,
then ride it with live position and get-off alerts.

| Area | Scope |
|---|---|
| Backend | v1 direct-journey search → v2 multi-segment RouteComposer with computed transfer points (≤ 150 m path proximity), journey DTOs (steps, totals, transfer points), journey plan persistence for trip mode, saved-journey favorites; **PostGIS evaluation decision** (ADR #8 close-out) |
| Mobile | Search form (GPS/tap/district), results listing with filters, journey detail (segment cards, gesture thumbnails, transfer steps), trip mode (live position, off-route warning, proximity alerts, screen-on), journey favorites |
| Surprise requirement | Buffer capacity — architecture isolates features behind services so a new domain entity can be added in ~1 week (see CHECKPOINT.md contingency) |
| Infra | Performance check vs NFR targets; end-to-end regression run; final coverage report ≥ 70% |
| Testing | RouteComposer unit tests (graph cases: direct, transfer, no-path, partial), search integration tests, **field test on a real microbus line** |

**Stories:** WS-23, WS-24, WS-30…WS-36 + surprise-requirement story(s).

**Definition of Done:** full demo script (contribute → moderate → search → ride)
runs on release build; all course deliverables compiled in Confluence.

---

## Continuous Practices (all sprints)

- **TDD where it pays:** geo math, route composer, moderation state machine —
  tests written with or before implementation.
- **Code review:** 1 approval required; reviews check i18n strings, validation,
  and tests, not just style.
- **Jira hygiene:** every task has estimate, assignee, logged time; board
  reviewed at each standup; Confluence holds design notes & milestone reports.
- **Weekly regression:** run full suite every Friday; failures block merging.
