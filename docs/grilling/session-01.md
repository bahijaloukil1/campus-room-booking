# Grilling Session 01 — Campus Room Booking

- **Date:** 2026-12-18 → 2026-12-19
- **Method:** `grill-with-docs` (grilling + domain-modeling)
- **Subject:** the plan in `docs/brief.md`
- **Constraint:** no application code written during the session
- **Artifacts produced:** `GLOSSARY.md`, `docs/adr/0001-local-seeded-accounts.md`
- **Facilitation:** one question at a time, each with a recommended answer

## Decisions at a glance

| #   | Topic                         | Decision                                                                                             | Followed recommendation? |
| --- | ----------------------------- | ---------------------------------------------------------------------------------------------------- | ------------------------ |
| Q1  | Booker identity               | Local accounts with form login; seeded Student + Staff; no registration; Booker is the signed-in User | Yes                      |
| Q2  | Restricted rooms              | Staff-only flag; Students see the Room but cannot book it; no admin UI                                | Yes                      |
| Q3  | Availability view             | **Today's board**, not a date/time availability search                                                | **No**                   |
| Q4  | Valid Time slot               | 08:00–20:00 campus hours, :00/:30 starts, future start, end after start, no maximum duration          | Yes                      |
| Q5  | Board row contents            | Today's booked time ranges (no names) + restricted badge + Book button prefilling Room + today        | Yes                      |
| Q6  | Cancellation rights           | **Booker-only**, before the Time slot starts; no Staff override                                       | **No**                   |
| Q7  | Finding a Booking to cancel   | My bookings page                                                                                      | Yes                      |
| Q8  | Cancelled Booking             | Kept with `CANCELLED` status; excluded from overlap checks and Today's board                          | Yes                      |
| Q9  | Persistence                   | File-based H2 for the app; in-memory H2 for tests                                                     | Yes                      |
| Q10 | Account provisioning          | Seeded demo Student and Staff accounts with documented credentials; no account UI                     | Yes                      |
| Q11 | My bookings content           | All own Bookings; upcoming confirmed first, then past and cancelled                                   | Yes                      |
| Q12 | Room attributes               | Unique name + restricted flag only                                                                    | Yes                      |
| Q13 | Double-booking guarantee      | Per-Room transactional lock around overlap check + insert                                             | Yes                      |
| Q14 | MVP boundary                  | All listed extras excluded                                                                            | Yes                      |
| Q15 | Shared understanding + ADRs   | Confirmed; write ADR 0001 for local seeded accounts                                                   | Yes                      |

## Transcript

### Q1 — Who is a Booker, and how do we know their role?

The brief mentions students, university staff and restricted rooms, but never says how a person is identified or where their role comes from. The existing form used a free-text `bookerName`, which cannot enforce access or cancellation ownership.

**Options:** local accounts with form login; no login (free-text name + role); university SSO/LDAP; drop access control.

**Recommended:** local accounts with form login, seeded users, no self-registration.

**Answer:** local accounts with form login.

**Decision:** Accounts are local with form login. Roles are `Student` and `Staff`. The signed-in User is the Booker. No registration and no SSO.

---

### Q2 — What makes a Room "restricted", and who can book one?

**Options:** Staff-only flag; per-room allowlist of Students; Staff-only plus an admin screen; cut restricted rooms.

**Recommended:** Staff-only flag, no admin screen yet.

**Answer:** Staff-only flag.

**Decision:** A Room has a restricted flag. Only Staff may book a Restricted room. Students still see it listed but disabled, with a reason. Direct POSTs are rejected server-side. Restriction values are seeded; no admin UI in the MVP.

---

### Q3 — What does "view available rooms" actually show?

**Options:** search by date + time slot; today's board; all rooms with availability checked on submit; no availability view.

**Recommended:** search by date + time slot.

**Answer:** **Today's board** (recommendation overridden).

**Decision:** The MVP's availability view is a board of every Room with its Bookings for the current day. A date/time search is not in the MVP.

---

### Q4 — What counts as a valid Time slot?

The form previously accepted any `datetime-local`, including past dates and 3 a.m. slots.

**Options:** campus hours + 30-minute steps; fixed hourly grid; free-form future only; free-form with no future rule.

**Recommended:** campus hours + 30-minute steps.

**Answer:** campus hours + 30-minute steps.

**Decision:** Start and end must fall between 08:00 and 20:00, on `:00` or `:30`, with start in the future and end after start. No maximum duration.

---

### Q5 — What does each Room row on Today's board show, and what can you do from it?

**Options:** slots + restricted badge + Book button; slots + Booker names + Book button; free/busy only + Book; read-only board.

**Recommended:** slots + restricted badge + Book button, without Booker names.

**Answer:** slots + restricted badge + Book.

**Decision:** Each Room row shows today's booked time ranges (no Booker names), whether the Room is restricted and whether the current User may book it, and a Book button that opens the form with that Room and today's date prefilled.

---

### Q6 — Who may cancel a Booking, and until when?

**Options:** Booker own + Staff any, before start; Booker own only, before start; Booker within 24 h / Staff any; no cancellation.

**Recommended:** Booker own + Staff any, before start.

**Answer:** **Booker own only** (recommendation overridden).

**Decision:** Only the Booker may cancel their own Booking, and only before its Time slot starts. Staff have no cancellation override.

---

### Q7 — How does a Booker find a Booking in order to cancel it?

**Options:** My bookings page; cancel from confirmation page only; cancel by Booking id; cancel from Today's board.

**Recommended:** My bookings page.

**Answer:** My bookings page.

**Decision:** A My bookings page lists the signed-in User's own Bookings with a Cancel action on each cancellable one. It also serves as the "view my bookings" view.

---

### Q8 — What happens to a Booking when it is cancelled?

**Options:** keep with `CANCELLED` status; delete the row; keep then purge; separate cancellation log.

**Recommended:** keep with `CANCELLED` status.

**Answer:** keep with `CANCELLED` status.

**Decision:** Cancelled Bookings remain with `CANCELLED` status. They free their Time slot, are excluded from Double booking checks and Today's board, and appear as cancelled in My bookings.

---

### Q9 — Should data survive an application restart?

**Options:** file-based H2 with in-memory tests; in-memory H2 only; PostgreSQL; other.

**Recommended:** file-based H2 for the app, in-memory for tests.

**Answer:** file-based H2 + in-memory tests.

**Decision:** The running app persists to a local H2 file; tests use an in-memory database. Schema and seeds must be idempotent (no destructive create-drop for the app).

---

### Q10 — With no self-registration, where do User accounts come from?

**Options:** seeded demo accounts; Staff-managed accounts; open registration with role choice; invite codes.

**Recommended:** seeded demo accounts.

**Answer:** seeded demo accounts.

**Decision:** Seed one Student and one Staff account with documented credentials. No registration or account-management UI in the MVP.

---

### Q11 — What does My bookings list?

**Options:** all own Bookings; upcoming confirmed only; upcoming + cancelled; all newest first.

**Recommended:** all own Bookings, upcoming confirmed first, then past/cancelled.

**Answer:** all own Bookings.

**Decision:** My bookings shows every Booking owned by the signed-in User: upcoming confirmed first, then past and cancelled, clearly labelled. Cancel appears only on upcoming confirmed Bookings.

---

### Q12 — What does a Room carry beyond its name?

**Options:** name + restricted flag; + capacity; + capacity + location; full details/equipment.

**Recommended:** name + restricted flag only.

**Answer:** name + restricted flag.

**Decision:** Rooms have a unique name and a restricted flag. No capacity, location, description or equipment in the MVP.

---

### Q13 — How hard must double-booking prevention be?

**Options:** per-Room transactional lock; best-effort check; database exclusion constraint; temporary slot hold.

**Recommended:** per-Room transactional lock.

**Answer:** per-Room transactional lock.

**Decision:** On submit, lock the Room row for the transaction, check overlaps, then insert. Concurrent submissions for the same Room serialize; the loser receives the normal "already booked" form error. H2 stays.

---

### Q14 — Is the MVP boundary right?

Candidates to exclude: editing/rescheduling, recurring Bookings, waitlists, email/notifications, admin Room management, Staff cancellation override, self-registration/account management, multi-day Bookings, public API.

**Options:** yes, all excluded; include some; exclude even more.

**Recommended:** yes, all excluded.

**Answer:** yes, all excluded.

**Decision:** The MVP is: sign in, Today's board, book a Room, My bookings, cancel own Booking, Restricted room rule, Double booking prevention. Everything listed above stays out.

---

### Q15 — Shared understanding and ADR

**Options:** confirm and write ADR 0001; confirm without ADR; one thing still open.

**Recommended:** confirm and write ADR 0001.

**Answer:** confirm and write ADR 0001.

**Decision:** Shared understanding confirmed. ADR 0001 records local seeded accounts instead of SSO/registration.

## Shared understanding

**Identity & access**
- Local accounts with form login; no self-registration, no SSO.
- Seeded Student and Staff accounts with documented credentials.
- Roles: `Student`, `Staff`. Restricted rooms are Staff-only; Students see the badge and cannot book; the server enforces it.

**Today's board**
- Lists every Room with today's Bookings as time ranges, no Booker names.
- Restricted badge plus whether the current User may book.
- Book button prefills the Room and today's date on the booking form.

**Booking rules**
- Booker is the signed-in User.
- Valid Time slot: start/end on `:00` or `:30`, within 08:00–20:00, end after start, start in the future, no maximum duration.
- Overlap is forbidden; adjacent slots are allowed; enforcement uses a per-Room transactional lock.

**My bookings & cancellation**
- My bookings lists all own Bookings, upcoming confirmed first, then past and cancelled.
- Cancellation is Booker-only, before the Time slot starts.
- Cancelled Bookings keep `CANCELLED` status, are excluded from overlap checks and the board, and remain visible in My bookings.

**Room & persistence**
- Room: unique name + restricted flag only.
- File-based H2 for the app; in-memory H2 for tests.

**Out of MVP**
- Editing/rescheduling, recurring Bookings, waitlists, emails/notifications, admin Room management, Staff cancellation override, registration/account management, multi-day Bookings, public API.

**Defaults assumed for the spec**
- Signed-in Users land on Today's board.
- UI stays in English.
- At least one seeded Room is restricted.
- "Today" is the server's local date.

## Artifacts

- `GLOSSARY.md` — canonical terms: User, Role, Student, Staff, Room, Restricted room, Campus hours, Booking, Booker, Time slot, Double booking, Booking status, Cancellation, Today's board, My bookings.
- `docs/adr/0001-local-seeded-accounts.md` — auth decision.
- `docs/grilling/session-01.md` — this transcript.
