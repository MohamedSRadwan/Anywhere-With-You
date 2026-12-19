# UI Forms & Listings — Anywhere With You (13 items; course minimum: 10)

Each item: type, purpose, key inputs/columns. Mobile screens; admin screens
exist inside the app for the admin role.

## Forms

### F-01 — Sign Up (basic auth)
Inputs: username, email, password, confirm password, display name.
Submit → account created, auto-login.

### F-02 — Login
Inputs: username-or-email, password. Submit → JWT issued; link "continue with
Google" (OAuth consent screen = F-03).

### F-03 — Google Sign-In consent
OAuth consent (Google-hosted) + account-linking confirmation when email matches
an existing local account.

### F-04 — Profile edit
Inputs: full name, preferred language (العربية / English), optional avatar.
Submit → immediate UI language + RTL switch.

### F-05 — Contribute segment (map flow)
Stepped form: vehicle type (dropdown of 6) → start point (map tap / current
location) → end point (map tap) → path trace (map taps) → fare (number),
duration (number) → gesture photo (camera/gallery picker) → preview → submit.

### F-06 — Contribute segment (free-text fallback)
Inputs: start district (dropdown, autocomplete), end district (dropdown),
description (textarea), fare, duration, optional gesture photo. Submit →
NEEDS_PATH status.

### F-07 — Suggest a change
Inputs: field selector (dropdown: fare / duration / path / title / other),
proposed value, optional note. Submit → admin queue. *(Course-style feedback
form, like the food-delivery feedback example.)*

### F-08 — Comment
Input: textarea. Submit → appears on segment detail. Delete own.

### F-09 — Report content
Inputs: target (pre-filled from context), reason (dropdown: wrong info /
inappropriate / duplicate / other), optional note. Submit → admin queue.

### F-10 — Search journey
Inputs: origin (GPS button / map tap / district dropdown), destination (same),
filters: vehicle types (multi-select chips), max fare (slider). Submit →
results listing (L-04).

### F-11 — Admin moderation action
Inputs: decision (approve / reject), reject reason (required when rejecting).
Submit → status transition + notification + audit log.

## Listings

### L-01 — Map view w/ segment overlay (information retrieval)
The Alexandria map rendering approved segments as colored polylines; tapping a
segment opens its detail sheet. Search/filter: vehicle type filter chips.

### L-02 — Nearby segments (uses GPS)
Columns: vehicle icon, title (from → to), fare, duration, distance away;
sorted by distance; pull-to-refresh. *The on-street killer screen.*

### L-03 — My contributions
Columns: title, vehicle type, fare, status badge (UNDER_REVIEW / ACTIVE /
NEEDS_PATH / REJECTED + reason), confirmation count; actions: edit, delete.

### L-04 — Journey results
Cards: total time, total fare, transfers count, step summary icons; sort
selector (fastest / cheapest); filters carried over from F-10.

### L-05 — Journey detail (step listing)
Ordered steps: per-segment cards (vehicle, from → to, fare, duration, gesture
thumbnail, comment count) + computed transfer rows ("get off, walk 150 m").
*Primary output format of the system (per spec: system outputs have a clear
format).*

### L-06 — Comments listing
Newest-first thread with author, time, body; own comments show delete action.

### L-07 — Favorites
Tabs: saved segments / saved journeys (snapshots); actions: view, start trip,
remove.

### L-08 — Admin: review queue (segments)
Columns: contributor, title, type, fare, submitted-at; filters: status, type,
search; actions: open detail → F-11.

### L-09 — Admin: change-suggestion queue
Columns: segment, field, proposed value, suggester, votes of support (future);
actions: apply / reject.

### L-10 — Admin: user management
Columns: username, email, role, active, joined; search bar; actions:
activate/deactivate, promote/demote. *(Satisfies "admin can promote users".)*

---

**Mapping to course requirement #2:** 11 forms (F-01…F-11) + 10 listings
(L-01…L-10) = **21 UI elements**, all with defined inputs/columns, several with
filters and search bars as required.
