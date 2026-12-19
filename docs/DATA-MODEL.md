# Data Model — Anywhere With You

PostgreSQL 16. All user-generated tables have audit fields
(`created_by`, `created_at`, `updated_at`) and soft-delete where applicable.
Geo strategy per TECHNICAL-SPECIFICATION §4 (plain lat/lng v1; PostGIS optional in M3).

## ERD (text form)

```
users 1─* segments (contributor)
users 1─* comments
users 1─* confirmations
users 1─* change_suggestions
users 1─* reports (reporter)
users 1─* favorites
users 1─* audit_logs (actor)

vehicle_types 1─* segments
segments 1─* segment_path_points (ordered polyline)
segments 1─* media_assets (gesture photo)
segments 1─* comments / confirmations / change_suggestions / favorites
districts *─* segments (origin/destination districts, free-text fallback)
```

## Tables

### users
| Column | Type | Notes |
|---|---|---|
| id | BIGINT PK | identity |
| username | VARCHAR(20) UNIQUE | 3–20 chars |
| email | VARCHAR(255) UNIQUE | verified flag deferred |
| password_hash | VARCHAR(100) | BCrypt; null for pure-Google accounts |
| google_sub | VARCHAR(64) UNIQUE NULL | Google identity key for linking |
| full_name | VARCHAR(100) | |
| role | ENUM(USER, MODERATOR, ADMIN) | default USER |
| preferred_language | CHAR(2) | 'ar' default, 'en' |
| active | BOOLEAN | admin can deactivate |
| created_at / updated_at | TIMESTAMPTZ | |

*Seed:* `admin@awy.local` / admin credentials, role ADMIN (not registrable).

### vehicle_types (site data)
| id | code | name_en | name_ar | icon | color |
|---|---|---|---|---|---|
| 1 | MICROBUS | Microbus | ميكروباص | … | e.g. orange |
| 2 | SHARED_TAXI | Shared taxi | مشروع/تاكسي أجرة | … | blue |
| 3 | TRAM | Tram | ترام | … | green |
| 4 | METRO | Metro | مترو | … | red |
| 5 | BUS | Public bus | أوتوبيس | … | purple |
| 6 | FERRY | Ferry | عدّية | … | teal |

Seeded at startup; admin-editable in principle, read-only in v1.

### segments  *(one transportation means — the atomic contribution)*
| Column | Type | Notes |
|---|---|---|
| id | BIGINT PK | |
| contributor_id | FK → users | |
| vehicle_type_id | FK → vehicle_types | |
| title | VARCHAR(120) | e.g. "Agami → Raml microbus" |
| start_label / end_label | VARCHAR(120) | human-readable names |
| start_lat / start_lng | DOUBLE | constrained to Alexandria bbox |
| end_lat / end_lng | DOUBLE | |
| fare_egp | DECIMAL(6,2) | may be 0 (walking connection) |
| duration_min | INT | expected one-way duration |
| description_text | TEXT NULL | free-text fallback details |
| status | ENUM(UNDER_REVIEW, ACTIVE, NEEDS_PATH, REJECTED, REMOVED) | |
| reject_reason | VARCHAR(300) NULL | shown to contributor |
| confirmation_count | INT | denormalized count |
| last_confirmed_at | TIMESTAMPTZ NULL | |
| version | BIGINT | optimistic locking |
| created_at / updated_at | TIMESTAMPTZ | |

### segment_path_points  *(the traced road path)*
| Column | Type | Notes |
|---|---|---|
| segment_id | FK → segments (composite PK part 1) | |
| seq | INT (PK part 2) | order along path |
| lat / lng | DOUBLE | |

Path may be empty for NEEDS_PATH segments. Transfer points are **derived** by
comparing sampled points across segments (≤ 150 m) — not stored as user data;
optionally materialized in M3.

### media_assets
| id | segment_id FK | file_path | content_type | size_bytes | width/height | uploaded_by FK | created_at |
|---|---|---|---|---|---|---|---|
Gesture photo = one media_asset per segment (1:1 enforced at service level).

### comments
| id | segment_id FK | user_id FK | body TEXT | created_at | (soft-deleted flag) |
Unique constraint: none; users may comment multiple times. Deleting = own or admin.

### confirmations  *("still accurate")*
| id | segment_id FK | user_id FK | created_at |
UNIQUE(segment_id, user_id). Count mirrored to segments.confirmation_count.

### change_suggestions
| id | segment_id FK | user_id FK | field_name | proposed_value TEXT | note TEXT NULL | status ENUM(PENDING, APPLIED, REJECTED) | reviewed_by FK NULL | reviewed_at NULL | created_at |

### reports
| id | reporter_id FK | target_type ENUM(SEGMENT, COMMENT) | target_id BIGINT | reason ENUM(WRONG_INFO, INAPPROPRIATE, DUPLICATE, OTHER) | note TEXT NULL | status ENUM(OPEN, RESOLVED, DISMISSED) | created_at |

### favorites
| id | user_id FK | target_type ENUM(SEGMENT, JOURNEY) | target_id BIGINT NULL | journey_snapshot JSONB NULL | created_at |
UNIQUE(user_id, target_type, target_id). Journey plans stored as snapshots.

### districts (site data)
| id | name_en | name_ar | center_lat | center_lng | radius_m |
Seeded with main Alexandria districts (Raml, Agami, Montaza, …). Powers the
text-based origin/destination fallback.

### audit_logs
| id | actor_id FK | action VARCHAR | target_type | target_id | detail JSONB | created_at |
Append-only; backs the admin moderation history.

## Indexes

- `segments(status)`, `segments(vehicle_type_id)`, `segments(contributor_id)`
- `segment_path_points(segment_id, seq)`
- `comments(segment_id, created_at DESC)`
- `confirmations(segment_id)`, unique pair index
- `favorites(user_id)`
- (M3, if PostGIS) GIST index on path geometries; otherwise composite index on
  `(start_lat, start_lng)` + bbox query pattern.
