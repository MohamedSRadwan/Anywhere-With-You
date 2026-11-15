# Product Requirements — Anywhere With You

## 1. Problem Statement

Alexandria, like most Egyptian cities, depends heavily on informal public
transportation: microbuses, shared taxis, and semi-fixed lines that have no
published routes, timetables, or official fares. Google Maps covers only the
metro, tram, and major roads, leaving the majority of daily journeys invisible
to any digital tool. As a result, planning a trip that combines several informal
lines requires knowledge that is passed orally and is inaccessible to visitors,
students, and residents traveling to unfamiliar neighborhoods. Fares change
with fuel prices, lines shift with road works and seasonal demand, and even the
hand gesture used to hail a specific microbus varies from line to line. There is
no single platform where this collective knowledge can be captured, structured,
kept up to date, and turned into actionable route suggestions. Anywhere With You addresses
exactly this gap: it lets the community itself map the informal transit network
of Alexandria, segment by segment, and gives every rider a clear, priced,
step-by-step journey plan built from that community data.

## 2. Goals

- G1: Enable any resident to find a working public-transport journey between two
  points in Alexandria, including transfers between informal lines.
- G2: Make contributing a transit segment take **under two minutes** for a
  smartphone-comfortable user.
- G3: Keep data trustworthy through lightweight community mechanisms
  (comments, confirmations, suggest-a-change) plus admin moderation.
- G4: Work fully in Arabic and English, with Arabic as the default.

## 3. Non-Goals (Out of Scope)

- No driver/provider role, ride booking, or dispatching. Anywhere With You is **purely
  informational** — it never connects riders with drivers.
- No ride-hailing integration (Uber/Careem). The target user is a public
  transport rider; Uber has no public API for listing live drivers/prices.
- No real-time vehicle tracking crowdsourced from drivers.
- No payment processing.
- Offline mode is a stretch goal, not a commitment.

## 4. Personas

| Persona | Description |
|---|---|
| **Rider — "Sara"** | A university student who commutes from Agami to the Faculty campus. Needs reliable multi-line journeys with fares and transfer points. |
| **Contributor — "Hassan"** | A microbus-line regular who knows his line's path, fare, and gesture. Wants to help others and gain community recognition. |
| **Admin — "Moderator"** | Course-mandated role; reviews flagged/queued contributions, approves or rejects change suggestions, promotes trusted users, manages accounts. |
| **Map-shy contributor — "Om Mahmoud"** | Knows her line perfectly but cannot use maps. Uses the free-text fallback contribution flow. |

## 5. Functional Requirements

### 5.1 Authentication & User Management
- FR-A1: Sign up with username + password (email verification optional, deferred).
- FR-A2: Sign up / sign in with Google (OAuth 2.0, Google Sign-In).
- FR-A3: Admin signs in with basic auth using a **hardcoded** account
  (`admin@awy.local`, seeded at startup; not registrable).
- FR-A4: Admin can list users, activate/deactivate accounts, and promote users
  to moderator.
- FR-A5: User profile: full name, preferred language (ar/en), avatar (optional).

### 5.2 Contribution
- FR-C1: A signed-in user can create a **segment** (one transportation means):
  vehicle type, start point, end point, fare (EGP), expected duration, optional
  free-text description.
- FR-C2: The segment's road path is specified by tracing points on a map.
- FR-C3: A free-text fallback flow exists for users who cannot use the map
  (description + named start/end districts).
- FR-C4: A **photo of the hand gesture** for hailing the line is attached to the
  segment (camera or gallery).
- FR-C5: Contributors can edit their own segments and see a listing of their
  contributions with status.
- FR-C6: Segments enter an `UNDER_REVIEW` state; admin approves before public
  visibility (Milestone 2 moderation workflow).

### 5.3 Discovery & Search
- FR-D1: Map view of Alexandria with contributed segments rendered as paths.
- FR-D2: "Locate me" using device GPS; listing of nearest segments.
- FR-D3: Search a journey: origin + destination (GPS point, map tap, or district
  name) → suggested journeys with per-segment and total time & fare.
- FR-D4: Filters: vehicle types, max fare.
- FR-D5: Direct journey (one segment) in Milestone 3 first iteration; multi-segment
  journeys with **system-computed transfer points** in the second iteration.

### 5.4 Trip Mode
- FR-T1: During a journey, the user's position is shown live on the map.
- FR-T2: Get-off alert when approaching the transfer point or final destination.
- FR-T3: Route is NOT re-planned dynamically; the plan is static (public
  transport follows fixed roads). Live position is for orientation only.

### 5.5 Community & Trust
- FR-S1: Text comments on segments (any signed-in user).
- FR-S2: "Still accurate" confirmation on a segment (one per user per segment,
  counted; confidence displayed).
- FR-S3: Suggest-a-change request on any field of a segment (queued for admin).
- FR-S4: Report inappropriate content.
- FR-S5: Favorites: save segments and computed journey plans; favorites listing.

### 5.6 Admin Moderation
- FR-M1: Review queue of pending segments and pending change suggestions.
- FR-M2: Approve / reject with reason; flag/remove public content.
- FR-M3: User management (list, activate/deactivate, promote).

## 6. Non-Functional Requirements

| Category | Requirement |
|---|---|
| Performance | Route search p95 ≤ 3 s for direct journeys; ≤ 6 s for multi-segment within Alexandria bounding box. Cold app start ≤ 4 s on mid-range Android. |
| Availability | Target 99% uptime for the demo period; server stateless to allow restart without sessions loss. |
| Scalability | Design supports 10k users / 5k segments without schema changes (Alexandria-scale, not global). |
| Security | Passwords hashed with BCrypt; JWT access tokens (15 min) + refresh tokens (30 days); Google id_token verified server-side; admin endpoints role-guarded; upload MIME/size validation. |
| Privacy | Exact live GPS is processed in trip mode but not persisted as a trail; only last-known coarse location per user, opt-in. |
| Localization | Full Arabic & English UI; Arabic default; correct RTL mirroring; user-generated content stored as entered (either language). |
| Usability | Primary flows (search, contribute) reachable in ≤ 3 taps from home; large touch targets for on-street use; works on 4G and poor connectivity (small payloads, pagination). |
| Data integrity | Soft-delete with audit fields (`created_by`, `created_at`, `updated_at`) on all user-generated tables; optimistic locking via version column on segments. |
| Compatibility | Android 9+ (API 28) and iOS 15+; screen sizes 5"–7". |
| Maintainability | Backend unit-test coverage ≥ 60% (course requirement; team target 70%); API documented in OpenAPI; each PR requires 1 review. |

## 7. Course-Requirement Traceability

| Course requirement | Where satisfied |
|---|---|
| Gmail OAuth sign up/in | FR-A2 |
| Basic auth sign up/in | FR-A1 |
| Admin basic auth + hardcoded admin + promote users | FR-A3, FR-A4 |
| 10 UI forms/listings | TEN-UI-FORMS.md (13 items) |
| Relational DB for site + user data | PostgreSQL; DATA-MODEL.md |
