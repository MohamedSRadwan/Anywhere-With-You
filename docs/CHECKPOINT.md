# Checkpoint — as of 14 October 2026

> **Update (17 November 2026):** Google sign-in (FR-A2) is implemented on Android
> and Flutter Web. See `frontend/README.md` for local setup, including the
> required web port `45569`.

## Status: PROPOSAL FINALIZATION (resubmission due Sat 17 Oct)

### Decided ✅
- Product: Anywhere with you — crowdsourced informal-transit navigator for Alexandria
- Purely informational — no driver role, no ride-hailing (ADR-007).
- Contribution unit = single transportation segment w/ traced path, fare,
  duration, gesture **photo** (ADR-003/004/005).
- System computes transfer points from path geometry (ADR-004).
- Stack: Java 21 / Spring Boot 3 / Hibernate / PostgreSQL 16; Flutter +
  flutter_map + OSM; AR-EN bilingual, Arabic default (ADR-001/002/013).
- Sprints: M1 foundation+contribute, M2 community+moderation, M3 routing+trip mode.
- Team: 6 members; 4 Flutter-fluent, 2 with L10n experience; Postgres
  experience; willing to learn PostGIS.

### Open questions ⏳ (owner: whole team, resolve before design phase)
| # | Question | Blocking? |
|---|---|---|
| 2 | OSM tile usage policy + fallback tile provider decision (ADR-002) | Medium — M1 |
| 3 | Who owns the RouteComposer algorithm (M3) — needs strongest backend member confirmed early | Medium — by design phase |
| 4 | OSM attribution & app-store policy implications for demo builds | Low |
| 5 | Real-device mix for GPS field test (M3) | Low |

### Next actions (this week)
4. Set up Docker Compose dev environment; first `milestone_1` branch skeleton.

### Risk register (top 3)
| Risk | Likelihood | Mitigation |
|---|---|---|
| Routing engine harder than expected (transfers, no-path fallbacks) | Medium | v1 direct-only ships first; transfer logic isolated in RouteComposer with heavy unit tests; PostGIS escape hatch |
| Contribution UX too slow → demo data looks thin | Medium | 2-minute contribution goal enforced by usability test in M1; seed data generator for demo |
| Surprise requirement lands late in M3 | High (certain) | M3 buffer week reserved; architecture keeps domains isolated (ADR-010) so a new entity = new package + migration |

### Course-requirement self-check
- [x] Google OAuth (FR-A2) — implemented on Android + Web (local web port `45569`)
- [ ] Basic auth + hardcoded admin + promote (FR-A1/A3/A4) — designed, not built
- [x] ≥10 forms/listings identified — 13 items in TEN-UI-FORMS.md
- [x] Relational persistence for site + user data — PostgreSQL schema (DATA-MODEL.md)
- [ ] Branching model enforced — starts with first feature branch
- [ ] ≥60% backend coverage — CI gate planned
