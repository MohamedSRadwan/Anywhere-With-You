# Architecture — Anywhere With You

## 1. Overview

Classic 3-tier, monolith-first architecture. The backend is a single Spring
Boot deployable exposing a REST API consumed by the Flutter app on Android and
Web. Both clients share the same Dart codebase and REST contract.

```
┌──────────────────────┐         ┌────────────────────────────────────────┐
│ Flutter Android/Web  │  HTTPS  │            Spring Boot monolith        │
│ flutter_map (OSM)    │ ◄─────► │  ┌─────────┐  ┌──────────┐  ┌────────┐ │
│ Google Sign-In       │  JSON   │  │ Web/REST│─►│ Services │─►│JPA/Repo│ │
│ geolocator (GPS)     │         │  │ Controllers  │ (business) │ (data)  │ │
│ secure storage (JWT) │         │  └─────────┘  └──────────┘  └───┬────┘ │
└──────────────────────┘         │  Security (JWT/OAuth/RBAC)        │      │
                                 │  Media service (gesture photos)   │      │
                                 └────────────────┬──────────────────┘      │
                                                  ▼                         │
                                          ┌──────────────┐                  │
                                          │  PostgreSQL  │                  │
                                          └──────────────┘                  │
```

## 2. Main Components

| Component | Responsibility |
|---|---|
| **AuthController / AuthService** | Signup/login (basic + Google id_token), token issue/refresh, account linking |
| **UserService** | Profile management, language preference, admin user operations |
| **SegmentController / SegmentService** | Segment CRUD, ownership, status transitions, nearby query |
| **PathService** | Polyline storage/retrieval; path simplification (Douglas–Peucker) |
| **MediaService** | Gesture photo validation, resize, storage, retrieval |
| **SearchController / RouteComposer** | Journey search: direct match (v1), multi-segment composition & transfer-point computation (v2) |
| **GeoMath** | Haversine distance, bounding-box prefilter, point-on-path proximity |
| **CommunityService** | Comments, confirmations, change suggestions, reports, favorites |
| **AdminService** | Review queues, moderation transitions (with audit log), role management |
| **AuditService** | Append-only moderation/action log |

## 3. Key Interaction Flows

### 3.1 Contribute a segment
Client → `POST /api/segments` (multipart) → Auth filter (JWT) → Bean Validation
→ SegmentService.save() (status UNDER_REVIEW, path points persisted, photo via
MediaService) → 201 + segment DTO. Admin later reviews via queue.

### 3.2 Search journey (v2)
Client → `GET /api/routes/search?from=...&to=...` → GeoMath resolves
origin/destination points → SegmentRepository fetch candidates (bbox prefilter)
→ RouteComposer: graph of segments; nodes = segment endpoints & computed
transfer points (path-proximity ≤ 150 m); BFS/Dijkstra with cost = time + fare
penalty → ranked journey DTOs (steps, totals, transfer points) → 200.

### 3.3 Trip mode (live position)
Position stays **on the device**; client matches GPS to the planned path
client-side and triggers proximity alerts locally. No location trail is sent to
the server (privacy requirement). Journey plan fetched once, cached locally.

### 3.4 Suggest-a-change
Client → `POST /api/segments/{id}/suggestions` → queued (status PENDING) →
AdminService reviews → apply (updates segment, bumps version, notifies
contributor) or reject with reason.

## 4. Backend Package Structure

```
com.backend
├── config          (SecurityConfig, JwtConfig, OpenApiConfig, WebConfig)
├── auth            (controllers, dto, GoogleTokenVerifier, JwtService)
├── users           (User entity, UserService, AdminUserController)
├── segments        (Segment, PathPoint, MediaAsset, SegmentService, controllers)
├── routing         (RouteComposer, TransferPointFinder, GeoMath, dto)
├── community       (Comment, Confirmation, ChangeSuggestion, Report, Favorite)
├── admin           (AdminController, ModerationService, AuditLog)
└── common          (exceptions, pagination, i18n, validation)
```

## 5. Cross-Cutting Concerns

- **Security:** stateless JWT filter; `@PreAuthorize` for admin/ownership; rate
  limiting on auth endpoints.
- **I18n:** server messages carry stable `code`s; client maps to AR/EN strings.
- **Transactions:** service-layer `@Transactional`; optimistic locking
  (`@Version`) on Segment.
- **Consistency:** moderation transitions are state machines
  (UNDER_REVIEW → ACTIVE → FLAGGED/REJECTED); illegal transitions rejected.
- **Observability:** Spring Actuator health endpoints; structured logs for
  moderation actions.

## 6. Client Architecture (Flutter: Android + Web)

- Presentation / application / domain / data layers (feature-first folders:
  auth, map, contribute, search, trip, community, favorites, admin).
- State management: Riverpod (single choice for the whole team — see
  DECISIONS.md #12).
- Local cache: drift/SQLite for favorites & last journey (offline resilience
  of the trip view).
- OSM tiles via `flutter_map`; location via `geolocator`; background alerts via
  foreground service (Android) — evaluated in M3.
- Google sign-in uses platform-specific widgets via conditional imports:
  a native themed button on Android, and Google Identity Services' rendered
  button on Web. The local web client must run on `http://localhost:45569`
  because that origin is registered on the OAuth client.
- Runtime configuration (API URL and Google client IDs) comes from `env.dev`,
  loaded with `flutter_dotenv` at startup. `env.dev` is git-ignored; use
  `env.example` as the template.

## 7. Scalability Notes (design-level, not implemented)

- Stateless API → horizontal scaling trivial; DB is the single writer.
- Read-heavy workloads (search) → candidate caching of district→segment
  indexes in M3 if needed.
- Media offload → object storage swap is interface-only change (MediaService).
