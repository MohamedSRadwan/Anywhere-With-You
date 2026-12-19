# Roadmap — Anywhere With You (tied to course timeline)

> Course deadlines from the project spec. All dates are 2026.

| Phase | Due | Deliverable | Exit criteria |
|---|---|---|---|
| Proposal (submitted) | Sat 10 Oct | — | (window passed; resubmission option below) |
| **Proposal resubmission** | **Sat 17 Oct** | Proposal report: problem statement, ≥10 functionalities w/ UI forms/listings, possible users | Instructor approval incl. **Flutter stack exception (ADR-001)** |
| Design phase | Sat 31 Oct | Full design doc (this doc set) + Confluence: requirements, architecture, interaction diagrams, class diagram, CRC cards, milestone schedule | Can answer "how will requirement X be implemented" for any X |
| **Milestone 1** | Sat 14 Nov | Auth (Google + basic + hardcoded admin), map + locate-me, segment contribution w/ path trace + gesture photo, my contributions listing | Release APK + JAR; tests green; Jira + PR evidence; coverage ≥ 60% |
| **Milestone 2** | Sat 28 Nov | Comments, confirmations, suggest-a-change, reports, favorites, admin moderation + user management, free-text fallback flow | M1 features still pass (regression); admin demo rehearsed |
| **Milestone 3** | Sat 12 Dec | Journey search v1→v2 (transfers), journey detail, trip mode (live position + get-off alerts), journey favorites, **surprise requirement**, PostGIS decision | Full demo script on release build; coverage ≥ 70%; milestone report on Confluence |

## Feature Timeline Overview

```
Oct                Nov                          Dec
─────┬──────────────┬──────────────┬──────────────┬──►
     Proposal      Design         M1             M2             M3
                  ┌─────────────┐ ┌────────────┐ ┌────────────────────┐
                  │ docs+diagrams│ │ auth, map, │ │ routing engine,    │
                  │              │ │ contribute │ │ trip mode, surprise│
                  └─────────────┘ └────────────┘ └────────────────────┘
```

## Sprint Themes

- **M1 — "Record the network":** without contributions there is no product.
- **M2 — "Trust the network":** crowdsourced data dies without moderation and
  freshness signals.
- **M3 — "Use the network":** the payoff — search, transfers, and riding with
  live guidance.

## Post-Course Vision (out of scope, recorded to show product thinking)

- Coverage expansion to other Egyptian cities (same data model holds).
- Moderator role earned by confirmation reputation.
- Offline journey caching.
- React web client for planning at home.
