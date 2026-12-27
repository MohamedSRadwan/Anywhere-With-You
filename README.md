# Anywhere With You

A crowdsourced journey planner for Alexandria's informal public transport.

![Flutter stable](https://img.shields.io/badge/Flutter-stable-02569B?logo=flutter&logoColor=white)
![Dart 3.13](https://img.shields.io/badge/Dart-3.13-0175C2?logo=dart&logoColor=white)
![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![Java 25](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![PostgreSQL 18](https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql&logoColor=white)
![PostGIS 3.7](https://img.shields.io/badge/PostGIS-3.7-336791?logo=postgresql&logoColor=white)
![Docker compose](https://img.shields.io/badge/Docker-compose-2496ED?logo=docker&logoColor=white)

Much of daily transit in Alexandria runs on microbuses and other informal lines with no published routes, fares or schedules. Anywhere With You lets riders contribute those lines, lets moderators review them, and plans multi-leg journeys across them: where to walk, what to board, the hand gesture that hails it, where to get off, how long it takes and what it costs.

Built as the CSE322 Software Engineering final project at Alexandria University.

## Demo


<div align="center">
  <video src="https://github.com/user-attachments/assets/401f516b-a903-43dc-ad20-cec83a3ed98b" width="250" controls></video>
</div>



## Contents

- [Features](#features)
- [Architecture](#architecture)
- [How routing works](#how-routing-works)
- [Getting started](#getting-started)
- [Loading transit data](#loading-transit-data)
- [Configuration](#configuration)
- [API](#api)
- [Testing and CI](#testing-and-ci)
- [Project layout](#project-layout)
- [License](#license)

## Features

**Riders**

- Choose origin and destination by GPS, map tap or district
- Save favorite places to the profile
- Journeys with walking and ride legs, transfers, total time and total fare
- Filter by vehicle type (microbus, minivan, bus) and maximum fare
- Hand-gesture images and nearby landmarks on ride legs
- Live "follow my journey" mode
- Arabic and English, light and dark themes
- Email/password and Google sign-in

**Contributors**

- Draw a route on the map, with road snapping
- Set vehicle type, fare, duration, bilingual title and description, and a gesture image
- Track the status of submissions

**Moderators and admins**

- Review queue: approve or reject contributions with a reason
- Review suggested changes
- User management and dashboard statistics
- Gesture moderation

## Architecture

```mermaid
---
config:
  layout: elk
---
flowchart LR
    app["Flutter app<br/>Android + Web"]
    server["Server<br/>Spring Boot"]
    db[("PostgreSQL + PostGIS<br/>Flyway migrations")]
    s3[("S3 storage<br/>SeaweedFS")]
    ors["OpenRouteService<br/>optional"]
    osm["Public OSM services<br/>map tiles + OSRM foot"]

    app -->|"REST + JWT"| server
    server -->|JDBC| db
    server -->|"S3 API"| s3
    server -.->|"road snapping, 7 s timeout"| ors
    app -->|"asset URLs"| s3
    app -.->|"tiles, walking paths"| osm
```

### Database schema

<details>
<summary>Show the ER diagram (schema after migration V14)</summary>

```mermaid
%% Anywhere With You: database schema after Flyway migrations V1 to V14
erDiagram
  users {
    uuid id PK
    varchar email UK "unique on lower(email)"
    varchar name
    varchar password_hash "nullable for Google accounts"
    varchar authentication_provider "LOCAL, GOOGLE"
    varchar role "USER, MODERATOR, ADMIN"
    varchar status "ACTIVATED, DEACTIVATED"
    timestamptz created_at
    timestamptz updated_at
  }
  refresh_tokens {
    uuid id PK
    uuid user_id FK
    varchar token_hash UK
    timestamptz created_at
    timestamptz expires_at
    timestamptz revoked_at
  }
  assets {
    bigint id PK
    uuid uploader_id FK
    varchar storage_key UK
    varchar content_type
    bigint size_bytes
    varchar status "PENDING, READY, PUBLISHING, DELETING, DELETED"
    varchar access "PRIVATE, PUBLIC"
    timestamptz created_at
    timestamptz updated_at
  }
  gestures {
    bigint id PK
    bigint asset_id FK, UK
    uuid remover_id FK
    timestamptz removed_at
    timestamptz created_at
  }
  routes {
    bigint id PK
    uuid contributor_id FK
    bigint current_revision_id FK "null until first approval"
    timestamptz archived_at
    timestamptz created_at
    timestamptz updated_at
  }
  route_revisions {
    bigint id PK
    bigint route_id FK "unique with revision"
    int revision
    bigint based_on_revision_id FK
    uuid author_id FK
    uuid reviewer_id FK
    bigint gesture_id FK
    varchar vehicle_type "MICROBUS, MINIVAN, BUS"
    varchar title_en
    varchar title_ar
    text description_en
    text description_ar
    numeric fare
    int duration_min
    geometry path "LineString 4326"
    geometry start_point "generated"
    geometry end_point "generated"
    double length_m "generated"
    varchar status "DRAFT, UNDER_REVIEW, APPROVED, REJECTED, WITHDRAWN"
    text rejection_reason
    timestamptz submitted_at
    timestamptz reviewed_at
    timestamptz segments_matched_at "null until map-matched"
    timestamptz created_at
    timestamptz updated_at
  }
  confirmations {
    bigint id PK
    uuid user_id FK "unique with revision_id"
    bigint revision_id FK
    timestamptz created_at
  }
  comments {
    bigint id PK
    bigint route_id FK
    uuid author_id FK
    text body
    varchar status "VISIBLE, HIDDEN, REMOVED"
    timestamptz created_at
    timestamptz updated_at
  }
  suggestions {
    bigint id PK
    uuid suggester_id FK
    bigint route_id FK
    bigint base_revision_id FK
    bigint applied_revision_id FK
    uuid reviewer_id FK
    varchar field_name
    jsonb proposed_value
    text note
    varchar status "PENDING, APPROVED, REJECTED, STALE"
    text rejection_reason
    timestamptz reviewed_at
    timestamptz created_at
    timestamptz updated_at
  }
  route_reports {
    bigint id PK
    uuid reporter_id FK
    bigint route_id FK
    bigint revision_id FK
    uuid reviewer_id FK
    varchar reason "WRONG_PATH, WRONG_FARE, OUTDATED, OTHER"
    text note
    varchar status "OPEN, RESOLVED, DISMISSED"
    text resolution_note
    timestamptz created_at
    timestamptz reviewed_at
  }
  comment_reports {
    bigint id PK
    uuid reporter_id FK
    bigint comment_id FK
    uuid reviewer_id FK
    varchar reason "SPAM, ABUSE, OTHER"
    text note
    varchar status "OPEN, RESOLVED, DISMISSED"
    text resolution_note
    timestamptz created_at
    timestamptz reviewed_at
  }
  favorite_places {
    bigint id PK
    uuid user_id FK
    varchar name
    geometry location "Point 4326"
    timestamptz created_at
  }
  roads {
    bigint id PK
    bigint osm_id UK
    varchar name_en
    varchar name_ar
    varchar type "OSM highway class"
    geometry geom "LineString 4326"
    boolean oneway
    boolean walk_access
    boolean ride_access
  }
  road_nodes {
    bigint id PK
    bigint osm_node_id UK
    geometry geom "Point 4326"
  }
  road_segments {
    bigint id PK
    bigint road_id FK "unique with seq"
    int seq
    bigint from_node_id FK
    bigint to_node_id FK
    geometry geom "LineString 4326"
    double length_m "generated"
    bigint from_osm_node
    bigint to_osm_node
    smallint piece_idx
  }
  route_revision_segments {
    bigint revision_id PK, FK
    int seq PK
    bigint segment_id FK
    boolean reversed
    double from_fraction
    double to_fraction
  }
  road_access_overrides {
    bigint osm_id PK "matches roads.osm_id, no FK"
    boolean walk_access
    boolean ride_access
    text note
  }
  districts {
    bigint id PK
    varchar code UK
    varchar name_en
    varchar name_ar
    geometry point "Point 4326"
  }
  landmarks {
    bigint id PK
    bigint osm_id UK
    varchar name_en
    varchar name_ar
    varchar category
    geometry location "Point 4326"
    timestamptz created_at
  }

  users ||--o{ refresh_tokens : has
  users ||--o{ assets : uploads
  users |o--o{ gestures : removes
  users ||--o{ routes : contributes
  users ||--o{ route_revisions : authors
  users |o--o{ route_revisions : reviews
  users ||--o{ confirmations : makes
  users ||--o{ comments : writes
  users ||--o{ suggestions : proposes
  users |o--o{ suggestions : reviews
  users ||--o{ route_reports : files
  users |o--o{ route_reports : reviews
  users ||--o{ comment_reports : files
  users |o--o{ comment_reports : reviews
  users ||--o{ favorite_places : saves

  assets ||--o| gestures : "is image of"
  gestures |o--o{ route_revisions : "hails"

  routes ||--o{ route_revisions : "has versions"
  route_revisions |o--o| routes : "is current"
  route_revisions |o--o{ route_revisions : "based on"
  route_revisions ||--o{ confirmations : receives
  routes ||--o{ comments : has
  comments ||--o{ comment_reports : receives
  routes ||--o{ suggestions : receives
  route_revisions ||--o{ suggestions : "base of"
  route_revisions |o--o{ suggestions : "applied as"
  routes ||--o{ route_reports : receives
  route_revisions ||--o{ route_reports : "reported in"

  roads ||--o{ road_segments : "cut into"
  road_nodes ||--o{ road_segments : starts
  road_nodes ||--o{ road_segments : ends
  route_revisions ||--o{ route_revision_segments : "matched to"
  road_segments ||--o{ route_revision_segments : "used by"
```

</details>

The source is also in [`docs/anywhere_with_you_erd.mmd`](docs/anywhere_with_you_erd.mmd).

| Layer | Technology |
| --- | --- |
| Backend | Java 25, Spring Boot 4.1, Spring Security, Spring Data JPA, Hibernate Spatial, Maven |
| Database | PostgreSQL with PostGIS, Flyway migrations |
| Object storage | S3 API (SeaweedFS locally) |
| Client | Flutter (Dart SDK `^3.13.3`), Riverpod, go_router, dio, flutter_map, geolocator |
| API docs | springdoc OpenAPI / Swagger UI |

## How routing works

The planner is a shortest-path search over an in-memory graph with two layers.

- **Street layer.** Junctions plus intermediate points, so that consecutive street nodes are at most 100 m apart. Roads are also cut exactly where a route starts or ends partway along a segment.
- **Ride layers.** One chain of ride nodes per active route, laid along the street nodes.

| Edge | Meaning | Search score (minutes) |
| --- | --- | --- |
| Walk | street to street | `γ · walkMinutes` |
| Board | street to route | `wait + α · fare + β` |
| Ride | along a route | `length / routeSpeed` |
| Alight | route to street | `0` |

`routeSpeed` is the revision's `length_m / duration_min`. The score includes penalties, so the times shown to the rider are computed from the chosen path, not from the score.

For each request, virtual source and sink nodes are connected to the street nodes within 500 m. If no result includes a ride, the search widens to 1,000 m. Alternatives come from an iterative-penalty search, and transit that loses to walking is dropped.

**Leg geometry.** Every walk and ride edge carries its slice of the OSM road polyline, and legs are stitched from those slices without repeating shared points. Returned paths therefore follow road curves instead of drawing chords between graph nodes.

A route enters the graph only if **all** of the following hold:

1. It is not archived and its current revision is `APPROVED`.
2. It has been matched to road segments (`segments_matched_at` is set).
3. Its duration and length are positive.

The graph is built at startup. If no road nodes are loaded at all, a direct (no transfer) PostGIS query is used instead.

## Getting started

### Prerequisites

- Docker with Compose and BuildKit
- JDK 25 (to run or test the backend outside Docker)
- Flutter with Dart 3.13.3 or newer
- Android SDK and a device or emulator, or Chrome

### Option A: full backend stack in Docker

```bash
cp .env.example .env        # replace every placeholder
docker compose up --build
```

| Service | Address |
| --- | --- |
| Backend | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Readiness | http://localhost:8080/actuator/health/readiness |
| PostgreSQL | `127.0.0.1:5432` |
| S3 API | `127.0.0.1:8333` |
| SeaweedFS admin | `127.0.0.1:23646` |

Compose sets `STORAGE_PUBLIC_BASE_URL` to `http://storage:8333/...`, which only resolves inside the Docker network. For clients to load public images, use Option B or change that value in `compose.yaml` to an address the client can reach.

### Option B: backend on the host

Start only the database and storage. Compose still needs a complete root `.env`.

```bash
cp .env.example .env
docker compose up -d database storage

cp backend/.env.example backend/.env
```

Edit `backend/.env` before starting:

- Point `SPRING_DATASOURCE_URL`, `_USERNAME` and `_PASSWORD` at your database, for example `jdbc:postgresql://localhost:5432/awy_db`.
- Use the same storage keys as the root `.env`.
- Set `osm.import.enabled=false`. The example file enables the importer with a placeholder email, and it needs a real existing user.
- Add `ORS_API_KEY=...` if you want road snapping.

```bash
cd backend
./mvnw spring-boot:run      # Windows: .\mvnw.cmd spring-boot:run
```

Flyway applies the migrations on startup, and Hibernate only validates the schema.

### The Flutter app

```bash
cd frontend
cp .env.example env.dev
flutter pub get
flutter gen-l10n
```

`env.dev` needs all three values, or the app will not start:

```properties
BACKEND_API=http://localhost:8080
GOOGLE_CLIENT_ID_WEB=your-web-client-id.apps.googleusercontent.com
GOOGLE_CLIENT_ID_ANDROID=your-android-client-id.apps.googleusercontent.com
```

```bash
flutter run                                   # Android
flutter run -d chrome --web-port 45569        # Web
```

- The web origin `http://localhost:45569` must be registered on the Google OAuth web client.
- On an Android emulator, use `http://10.0.2.2:8080` as `BACKEND_API`.
- Set the backend's `GOOGLE_CLIENT_ID` to the **web** client ID.

After changing Freezed, JSON or Riverpod annotations:

```bash
dart run build_runner build -d
```

## Loading transit data

Journey search needs two things: a road network, and approved routes matched to it.

### Dev seed (automatic)

The `dev` profile seeds a small network, real Alexandria lines, `[TEST]` fixtures and two landmarks. Real segments are snapped with OpenRouteService when `ORS_API_KEY` is set, and stay straight otherwise.

- The seeder needs an existing user. If the log says there is none on the very first start, restart once.
- `waslny.seed.author-id` chooses the owner.
- `waslny.seed.reset=true` wipes and reseeds the seed data. Turn it off again afterwards.

### Real routes on a drivable OSM network (dev profile)

Set these in `backend/.env`:

```properties
osm.import.enabled=true
osm.import.contributor-email=<an existing user's email>
```

On startup this downloads drivable roads from Overpass (cached in `build/osm/`), then matches the built-in lines in both directions and stores them as approved routes. The graph is built at startup, so **restart once more** if the new routes do not appear.

### Bulk pipeline: walk and ride network plus community routes

`backend/src/main/resources/data/alex-highways.osm` is a bundled OSM extract that includes pedestrian ways. Use this pipeline on its own database rather than combining it with the two importers above.

```bash
# 1. Import the network (dry run unless told otherwise)
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=osm-import \
  -Dspring-boot.run.arguments="--osm.file=classpath:data/alex-highways.osm --osm.dry-run=false"

# 2. Load the prepared routes, then match them to road segments
cd ../tools/route-seed
pip install psycopg2-binary
export DATABASE_URL=postgresql://user:password@localhost:5432/awy_db
python3 deploy_routes.py data/routes_seed.sql --dry-run
python3 deploy_routes.py data/routes_seed.sql
python3 match_routes.py --dry-run
python3 match_routes.py

# 3. Restart the backend so the graph is rebuilt
```

The backend environment variables must be set for step 1 as well. `map_routes.py` regenerates `routes_seed.sql` from a GeoJSON file of routes, which is not included in the repository.

## Configuration

### Environment variables

| Variable | Purpose | Default |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Database connection | required |
| `JWT_SECRET` | Token signing secret, at least 32 characters | required |
| `JWT_EXPIRATION`, `JWT_REFRESH_EXPIRATION` | Token lifetimes | `15m`, `7d` |
| `ADMIN_EMAIL`, `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Seeded admin | required |
| `CORS_ALLOWED_ORIGIN_PATTERNS` | Allowed web origins | required |
| `STORAGE_ENDPOINT`, `_REGION`, `_ACCESS_KEY`, `_SECRET_KEY` | S3 connection | required |
| `STORAGE_PRIVATE_BUCKET`, `_PUBLIC_BUCKET`, `_PUBLIC_BASE_URL` | Buckets and public URL | required |
| `STORAGE_PRESIGNED_URL_TTL` | Presigned URL lifetime | `30m` |
| `ORS_API_KEY` | OpenRouteService road snapping | empty (snapping unavailable) |
| `GOOGLE_CLIENT_ID` | Google sign-in verification | empty |
| `PORT` | HTTP port | `8080` |
| `SPRING_PROFILES_ACTIVE` | Spring profile | `dev` |

Asset and gesture limits (`ASSETS_*`, `GESTURES_*`) are listed with example values in [`backend/.env.example`](backend/.env.example).

### Routing parameters

| Property | Meaning | Default |
| --- | --- | --- |
| `routing.cost.radius-meters` | Search radius around origin and destination | `500` |
| `routing.cost.wait-minutes` | Assumed wait per boarding | `5` |
| `routing.cost.walk-meters-per-minute` | Walking speed | `80` |
| `routing.cost.detour-factor` | Straight-line to street distance | `1.3` |
| `routing.graph.fare-to-minutes-alpha` | α, fare weight | `0.5` |
| `routing.graph.boarding-penalty-beta` | β, transfer penalty | `3.0` |
| `routing.graph.walk-penalty-gamma` | γ, walking penalty | `1.5` |
| `routing.graph.fallback-radius-meters` | Wider search radius | `1000` |
| `routing.graph.max-walk-minutes` | Longest allowed walk leg | `20` |
| `routing.graph.max-results` | Alternatives to search for | `10` |
| `routing.graph.default-fare` | Fare used for scoring when unknown | `10` |
| `routing.landmark.radius-meters` | Landmark lookup radius | `150` |

Startup fails if `max-walk-minutes` is too small to cover the larger search radius:
`maxWalkMinutes ≥ max(radius, fallbackRadius) · detourFactor / walkSpeed` (16.25 minutes with the defaults).

## API

The full, current schema is in Swagger UI. Everything requires `Authorization: Bearer <token>` except `/auth/**`, `/actuator/health/**` and the API docs.

| Area | Endpoints |
| --- | --- |
| Auth | `POST /auth/signup`, `/auth/signin`, `/auth/google`, `/auth/refresh`, `/auth/logout` |
| Journeys | `GET /journeys` |
| Reference data | `GET /vehicle-types`, `GET /districts` |
| Map | `GET /routes`, `GET /routes/tiles/{z}/{x}/{y}`, `GET /roads/tiles/{z}/{x}/{y}`, `POST /api/snap` |
| Profile | `GET`, `PATCH /users/profile` |
| Favorites | `GET`, `POST`, `PATCH /users/favorites`, `DELETE /users/favorites/{id}` |
| Contributions | `GET`, `POST /users/contributions` |
| Gestures | `POST /gestures` (multipart upload) |
| Moderation (moderator, admin) | `GET /admin/contributions`, `POST /admin/contributions/{id}/apply`, `POST /admin/contributions/{id}/reject`, `DELETE /admin/gestures/{id}` |
| Suggestions (moderator, admin) | `GET /suggestions/all`, `POST /suggestions/{id}/approve`, `POST /suggestions/{id}/reject` |
| Users (moderator, admin) | `GET /admin/statistics`, `GET /admin/users`, `PATCH /admin/users/{id}/status`, `PATCH /admin/users/{id}/role` (admin only) |

### Planning a journey

```bash
TOKEN=$(curl -s http://localhost:8080/auth/signin \
  -H 'Content-Type: application/json' \
  -d '{"email":"you@example.com","password":"your-password"}' | jq -r .accessToken)

curl -G http://localhost:8080/journeys \
  -H "Authorization: Bearer $TOKEN" \
  -d originLat=31.201459 -d originLon=29.901005 \
  -d destLat=31.248617  -d destLon=29.969745
```

Optional filters: `vehicleTypes` (repeatable: `MICROBUS`, `MINIVAN`, `BUS`) and `maxFare`. A journey with an unknown fare is excluded when `maxFare` is set.

Illustrative response shape, shortened:

```json
[
  {
    "legs": [
      {
        "type": "WALK",
        "from": { "lat": 31.2014, "lon": 29.9010 },
        "to": { "lat": 31.2018, "lon": 29.9016 },
        "minutes": 1.2,
        "geometry": [
          { "lat": 31.2014, "lon": 29.9010 },
          { "lat": 31.2018, "lon": 29.9016 }
        ]
      },
      {
        "type": "RIDE",
        "revisionId": 12,
        "titleEn": "Raml Station – Victoria (Abu Qir Road)",
        "titleAr": "...",
        "vehicleType": "MICROBUS",
        "board": { "lat": 31.2018, "lon": 29.9016 },
        "alight": { "lat": 31.2486, "lon": 29.9697 },
        "waitMinutes": 5.0,
        "minutes": 26.0,
        "fare": 10.00,
        "geometry": [ "..." ],
        "gesture": null,
        "boardLandmark": null,
        "alightLandmark": null
      }
    ],
    "totalMinutes": 32.2,
    "totalFare": 10.00
  }
]
```

`totalFare` is `null` when any ride fare is unknown. An empty list means no journey was found.

## Testing and CI

```bash
cd backend
./mvnw verify        # tests plus JaCoCo; fails below 60% line coverage

cd ../frontend
flutter analyze --no-fatal-infos
flutter test
```

- Backend integration tests use Testcontainers (`postgis/postgis:18-3.7`), so Docker must be running. The application context test also reads the environment variables above.
- The coverage report is written to `backend/target/site/jacoco/`.
- **Backend CI** runs `mvn -B verify` on pushes and pull requests to `main` and `milestone**`.
- **Flutter CI** analyzes and tests every pull request. Pushes to `dev`, `staging` and `main` also build split APKs (using the `ENV_FILE` repository secret), and `v*` tags publish them to a GitHub release.

## Project layout

```
backend/                Spring Boot API (package com.sweetpotato.anywherewithyou)
  routing/              graph, search, cost model, seeding, landmarks
  osmimport/            offline OSM network importer
  route/ contribution/  submission, snapping, review
  authentication/ user/ accounts and roles
  asset/ gesture/       uploads and gesture images
frontend/lib/
  core/                 API client, router, themes, services
  features/             home, journey, contribute, admin, profile, login, ...
  l10n/                 Arabic and English strings
tools/route-seed/       route conversion, deployment and map matching
docs/                   planning and design documents
compose.yaml            database, storage and backend
```

## License

The source code is released under the [MIT License](LICENSE).

Map data © OpenStreetMap contributors, available under the [Open Database License](https://www.openstreetmap.org/copyright).
