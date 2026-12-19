# User Stories — Anywhere With You

Backlog for Jira. Estimates in story points (1 pt ≈ half a day of one member).
Epics map to Jira epics; story IDs become Jira tickets.

## Epic E1 — Authentication (M1)
| ID | Story | Pts | AC |
|---|---|---|---|
| WS-1 | As a new user, I sign up with username/email/password so that I can use the app | 3 | Validation errors inline (AR/EN); duplicate username/email → 409; auto-login after signup |
| WS-2 | As a new user, I sign up with Google so that I don't need a password | 3 | id_token verified server-side; existing email links accounts; new user gets default profile |
| WS-3 | As a user, I log in (basic or Google) and stay logged in so that I don't re-auth daily | 3 | Access 15 min, refresh 30 days; silent refresh works; logout revokes refresh |
| WS-4 | As a user, I edit my profile (name, language) so that the app feels mine | 2 | Language switch applies immediately incl. RTL |
| WS-5 | As the hardcoded admin, I sign in with the seeded account so that I can moderate | 2 | Admin role; lands on dashboard; account not registrable |

## Epic E2 — Map & Discovery (M1)
| ID | Story | Pts | AC |
|---|---|---|---|
| WS-6 | As a user, I see Alexandria on a map with approved segments as colored paths so that I grasp the network | 5 | OSM tiles; colors per vehicle type; pan/zoom fluid |
| WS-7 | As a rider on the street, I tap "locate me" and see nearby segments so that I can pick a line | 3 | Permission handling; graceful denial fallback; nearest listing sorted by distance |

## Epic E3 — Contribution (M1, fallback form in M2)
| ID | Story | Pts | AC |
|---|---|---|---|
| WS-8 | As a contributor, I create a segment by tapping start/end and tracing the road path so that its geometry is usable for routing | 5 | Path points persisted ordered; ≥ 2 points; bbox-validated |
| WS-9 | As a contributor, I attach the hand-gesture photo so that riders know how to hail the line | 3 | Camera or gallery; ≤ 5 MB; JPEG/PNG/WebP; thumbnail shown in preview |
| WS-10 | As a contributor, I enter fare and expected duration so that journeys can be priced | 2 | Decimal fare ≥ 0; duration > 0 |
| WS-11 | As a contributor, I see my contributions and their status so that I know what was accepted | 2 | Listing w/ status badges; reject reason visible; edit → back to UNDER_REVIEW |
| WS-12 *(M2)* | As a map-shy contributor, I add a segment with district names + free text instead of a map trace so that I can still share what I know | 3 | NEEDS_PATH status; excluded from routing; visible in browse |

## Epic E4 — Search & Journey (M3)
| ID | Story | Pts | AC |
|---|---|---|---|
| WS-13 | As a rider, I enter origin and destination (GPS / map tap / district) so that I can find a journey | 3 | All three input modes; validation |
| WS-14 | As a rider, I filter by vehicle types and max fare so that results match my constraints | 2 | Filters applied server-side |
| WS-15 | As a rider, I get direct-journey results with time and total fare (v1) | 5 | ≤ 3 s; sorted fastest then cheapest |
| WS-16 | As a rider, I get multi-segment journeys with system-computed transfer points and per-step gestures (v2) | 8 | 2–3 segment chains; transfer ≤ 150 m proximity; step cards show gesture thumbnails; no-path → invite-to-contribute screen |
| WS-17 | As a rider, I see journey steps clearly formatted so that I can follow them on the street | 3 | Arabic/English; segment cards; walking segments between transfers |

## Epic E5 — Trip Mode (M3)
| ID | Story | Pts | AC |
|---|---|---|---|
| WS-18 | As a rider during the trip, I see my live position on the journey map | 5 | Foreground tracking; battery-aware; position stays on device |
| WS-19 | As a rider, I get an alert when approaching my transfer point or destination | 5 | ~300 m trigger; banner + vibration; works with screen on |

## Epic E6 — Community & Trust (M2)
| ID | Story | Pts | AC |
|---|---|---|---|
| WS-20 | As a user, I comment on a segment so that I can share context ("crowded at rush hour") | 2 | Plain text; newest first; delete own |
| WS-21 | As a user, I tap "still accurate" so that others see the info is fresh | 2 | One per user per segment; count + last date shown |
| WS-22 | As a user, I suggest a change to a segment field so that errors get fixed without edit wars | 3 | Queued PENDING; contributor notified on apply/reject |
| WS-23 | As a user, I report content so that abuse/wrong data reaches admins | 2 | Reason dropdown + note; appears in admin queue |
| WS-24 | As a user, I favorite segments and journeys so that I can replay my commute | 3 | Journey stored as snapshot; favorites listing with quick actions |

## Epic E7 — Admin Moderation (M2)
| ID | Story | Pts | AC |
|---|---|---|---|
| WS-25 | As admin, I see dashboard counts and review queues so that I know what needs attention | 3 | Pending segments/suggestions/reports; counts live |
| WS-26 | As admin, I approve or reject a segment (reject = reason) so that only good data is public | 3 | State machine enforced; contributor notified; audit-logged |
| WS-27 | As admin, I apply or reject change suggestions so that community fixes land safely | 2 | Apply bumps segment version; illegal transitions rejected |
| WS-28 | As admin, I manage users (list, search, activate/deactivate) so that abuse is controllable | 3 | Deactivated users cannot authenticate |
| WS-29 | As admin, I promote users to moderator so that trusted members can share the load | 2 | Role change reflected immediately |

## Sprint assignment
- **M1 (max ~2 weeks, 3 pairs):** WS-1…WS-11
- **M2:** WS-12, WS-20…WS-24, WS-25…WS-29
- **M3:** WS-13…WS-19 + **SURPRISE** story(s) injected by instructor

## Estimation guardrails
- Any story > 5 pts must be split before sprint planning (WS-16 stays 8 only
  because it is the designated M3 epic and will be task-split in Jira).
- Every story: tests first for RouteComposer, GeoMath, moderation state machine.
