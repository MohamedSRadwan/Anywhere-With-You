# Anywhere with you — Alexandria's Crowdsourced Transit Navigator

Anywhere with you is a mobile application that helps
Alexandrians navigate the city's **informal public transportation** — microbuses,
shared taxis (mashrou'), the tram, metro, and public buses — which Google Maps
does not list.

## The Problem

The vast majority of daily transit in Alexandria happens on informal lines with
no published routes, schedules, or fares. Knowledge of which microbus goes where,
what it costs, where to catch it, and what hand gesture to make at the driver is
tribal knowledge passed by word of mouth. Visitors, students, and even locals
going to unfamiliar neighborhoods have no reliable tool to plan a trip across
multiple informal lines.

## The Solution

A crowdsourced platform where:

- **Contributors** add transportation segments: start point, end point, the road
  path traced on a map (with a free-text fallback for users uncomfortable with
  maps), fare, expected duration, vehicle type, and a **photo of the hand gesture**
  used to hail that line.
- The **system** computes multi-segment journeys and determines **transfer points**
  automatically from the geometry of contributed paths.
- **Riders** search origin → destination and receive suggested journeys with
  per-segment and total time/price, a live "you are here" trip mode, and
  get-off alerts at transfer points.
- The community keeps data fresh through comments, "still accurate"
  confirmations, and suggest-a-change requests, with an **admin** moderating content.

## Key Facts

| Item | Value |
|---|---|
| Course | CSE322 Software Engineering — Final Project, Alexandria University, Fall 2026 |
| Team size | 6 |
| Backend | Java 21, Spring Boot 3, Spring Security, Hibernate/JPA |
| Database | PostgreSQL 16 (+ PostGIS evaluation in Milestone 3) |
| Mobile client | Flutter (primary), flutter_map + OpenStreetMap |
| Web client | Flutter Web (same codebase), Google sign-in via Google Identity Services |
| Auth | Google OAuth + username/password + hardcoded admin |
| Languages | Arabic (default) / English — full RTL support |

## Documentation Index

1. [PRODUCT-REQUIREMENTS.md](PRODUCT-REQUIREMENTS.md) — problem, goals, functional & non-functional requirements
2. [PRODUCT-SPECIFICATION.md](PRODUCT-SPECIFICATION.md) — detailed feature specifications
3. [TECHNICAL-SPECIFICATION.md](TECHNICAL-SPECIFICATION.md) — stack, API, conventions, testing
4. [ARCHITECTURE.md](ARCHITECTURE.md) — system components and interactions
5. [DATA-MODEL.md](DATA-MODEL.md) — entities, relationships, geo handling
6. [IMPLEMENTATION-PLAN.md](IMPLEMENTATION-PLAN.md) — sprint plans, task breakdown, DoD
7. [DECISIONS.md](DECISIONS.md) — architecture decision records (ADRs)
8. [ROADMAP.md](ROADMAP.md) — milestones tied to course deadlines
9. [CHECKPOINT.md](CHECKPOINT.md) — current status and open questions
10. [USER-STORIES.md](USER-STORIES.md) — full backlog with acceptance criteria
11. [TEN-UI-FORMS.md](TEN-UI-FORMS.md) — the 10+ UI forms/listings (course requirement)

## Course Compliance Highlights

- User management: Google OAuth sign-up/in, basic-auth sign-up/in, hardcoded admin (admin@awy.local / admin) able to promote users. ✅
- 10+ UI forms/listings: see [TEN-UI-FORMS.md](TEN-UI-FORMS.md) (we have 13). ✅
- Persistent relational store for site data and user data: PostgreSQL. ✅
- Branching model: `main` ← `milestone_x` ← `milestone_x/feat-[JIRA_ID]-[DESC]`. ✅
- Backend unit-test coverage ≥ 60%. ✅ (target: 70%)
