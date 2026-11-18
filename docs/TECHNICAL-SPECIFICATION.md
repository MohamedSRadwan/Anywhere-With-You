# Technical Specification — Anywhere With You

## 1. Stack

| Layer | Technology | Version | Notes |
|---|---|---|---|
| Language | Java | 21 (LTS) | |
| Backend framework | Spring Boot | 3.3.x | Web, Validation, Actuator |
| ORM | Hibernate / Spring Data JPA | via Boot BOM | |
| Security | Spring Security + JJWT | via Boot BOM | JWT access + refresh |
| OAuth | Google Sign-In (`id_token` verification) | — | Android + Flutter Web; server-side verification with Google's certs. Web development origins must be registered on the OAuth client. |
| Database | PostgreSQL | 16 | |
| Geo (optional M3) | PostGIS | 3.4 | Deferred; see DECISIONS.md #8 |
| API style | REST + JSON | — | OpenAPI 3 documented |
| Mobile / Web | Flutter (Dart) | Dart 3.12.2+ | Android + Flutter Web from the same codebase; see `frontend/pubspec.yaml` |
| Maps | flutter_map + OpenStreetMap tiles | — | No API key, no billing (ADR #2) |
| Location | geolocator + geocoding | — | Android 9+ / iOS 15+ |
| i18n | Flutter `l10n` (ARB files) | — | ar (default) + en, RTL support |
| Media storage | Local filesystem (Docker volume) | — | M3: consider S3-compatible |
| Build | Gradle (backend), Flutter CLI | | |
| Tests | JUnit 5, Mockito, AssertJ, SpringBootTest | | Coverage target ≥ 70% (course min 60%) |
| VCS/PM | GitHub + Jira + Confluence | | Branching per course model |

The Flutter build requires the Flutter SDK, the Dart version declared in
`frontend/pubspec.yaml`, the target platform SDK (Android SDK or Xcode for
iOS), and the packages resolved by `flutter pub get`. Runtime API and OAuth
values come from the untracked `frontend/env.dev` file; machine-specific IDE
paths are not project dependencies.


## 2. API Conventions

- Base path: `/api/v1` (v1 reserved, may be omitted in code).
- JSON request/response bodies; UTF-8; timestamps ISO-8601 UTC.
- Errors: RFC 7807 `application/problem+json` with `code` field for i18n lookup.
- Pagination: `page`, `size` (max 50), response envelope `{content, page, size, total}`.
- Auth header: `Authorization: Bearer <access_token>`; refresh via
  `POST /api/auth/refresh` with rotating refresh token (httpOnly cookie or
  secure storage on device).
- Idempotency: `Idempotency-Key` header accepted on POST create endpoints.

## 3. Endpoints

### Auth & users

> Current implementation: auth endpoints are served under `/auth/*` (for
> example `POST /auth/google`). The `/api/...` paths below are the target
> contract and may be prefixed in a later refactor.

| Method | Path | Description |
|---|---|---|
| POST | /api/auth/signup | Basic registration |
| POST | /api/auth/login | Username/email + password |
| POST | /api/auth/google | Google id_token login/signup |
| POST | /api/auth/refresh | Rotate refresh token |
| POST | /api/auth/logout | Invalidate refresh token |
| GET | /api/users/me | Current profile |
| PUT | /api/users/me | Update name, language, avatar |

### Segments (the core resource)
| Method | Path | Description |
|---|---|---|
| POST | /api/segments | Create segment (multipart: JSON + gesture photo) |
| GET | /api/segments/{id} | Segment detail incl. path, gesture, stats |
| PUT | /api/segments/{id} | Edit own segment (resets to UNDER_REVIEW) |
| DELETE | /api/segments/{id} | Soft delete (own or admin) |
| GET | /api/segments | Listing: filters (type, district, status=mine), search, pagination |
| GET | /api/segments/nearby | `lat,lng,radius` → nearest segments |

### Journey search & trip
| Method | Path | Description |
|---|---|---|
| GET | /api/routes/search | `from(lat,lng|districtId)`, `to(...)`, `maxFare`, `types` |
| GET | /api/routes/{id} | Journey plan detail (v2: persisted plans for trip mode) |

### Community
| Method | Path | Description |
|---|---|---|
| GET/POST | /api/segments/{id}/comments | List / add comment |
| DELETE | /api/comments/{id} | Delete own (or admin) |
| POST | /api/segments/{id}/confirmations | "Still accurate" |
| POST | /api/segments/{id}/suggestions | Suggest a change |
| POST | /api/reports | Report content |
| GET/POST/DELETE | /api/favorites | List / add / remove (segment or journey snapshot) |

### Admin (`ROLE_ADMIN` only)
| Method | Path | Description |
|---|---|---|
| GET | /api/admin/dashboard | Counts for dashboard |
| GET | /api/admin/segments?status=UNDER_REVIEW | Review queue |
| POST | /api/admin/segments/{id}/moderate | approve / reject(reason) |
| GET | /api/admin/suggestions?status=PENDING | Change-request queue |
| POST | /api/admin/suggestions/{id}/moderate | Apply / reject |
| GET | /api/admin/reports | Reports queue |
| GET | /api/admin/users | User listing (search, filter) |
| POST | /api/admin/users/{id}/status | activate / deactivate |
| POST | /api/admin/users/{id}/role | promote / demote |

## 4. Geo Data Handling

- Points stored as `DOUBLE PRECISION lat, lng` with constraint checks
  (Alexandria bounding box sanity: lat 30.9–31.35, lng 29.7–30.2).
- Paths stored as ordered point lists (`segment_path_points(seq)`).
- v1 nearby queries: bounding-box prefilter + haversine in Java.
- M3 decision point: evaluate PostGIS `geometry(LineString)` for transfer-point
  intersection queries (see DECISIONS.md #8).

## 5. Media

- Gesture photos: JPEG/PNG/WebP ≤ 5 MB, resized server-side to ≤ 1280 px;
  stored under `/uploads/segments/{segmentId}/`; served via authenticated or
  signed URL. MIME sniffing + extension whitelist.

## 6. Security Checklist

- BCrypt (strength 12) for password hashes; unique email & username indexes.
- Google id_token: verify signature (Google certs), `aud`, `exp`, `iss`.
- JWT: HS256 or RS256, 15-min access, 30-day rotating refresh, reuse detection.
- Role-based method security on admin endpoints; ownership checks on mutations.
- Rate limit: 20 req/min/IP on auth endpoints; upload endpoints 10/min/user.
- SQL injection prevented via JPA parameter binding; XSS via JSON-only + client
  escaping; validation via Bean Validation on all DTOs.

## 7. Testing Strategy

- **Unit tests** (JUnit 5 + Mockito): all services, route-composition engine,
  geo math. Coverage gate ≥ 70% lines on backend (course minimum 60%).
- **Integration tests** (`@SpringBootTest` + Testcontainers PostgreSQL):
  auth flows, segment CRUD, moderation transitions, search endpoint.
- **Regression:** full unit + integration suite must pass before each milestone
  merge to `main` (GitHub Actions).
- **Manual QA scripts** per story in Jira; trip-mode field-tested on real
  microbus line before Milestone 3 demo.

## 8. Environments & Deployment

- `dev`: developer machines, H2/Postgres via Docker Compose (app + db + pgadmin).
- `staging`: single VPS or course-provided server, Docker Compose, demo builds
  (release APK/AAB from CI).
- Production-grade HA is explicitly out of scope; on-prem/single-host fits the
  course's "executable version, not a development run" deliverable.
