\# ADR-003: Restricted Rooms Are Bookable by Staff Only



\## Contexte



Some campus Rooms (labs, meeting rooms) must be restricted to Staff. Students should still see them in listings but must not be able to book them.



\## Décision



Each Room has a boolean `restricted` flag. A Room with `restricted = true` can only be booked by a User whose Role is \*\*Staff\*\*. Students can view restricted Rooms but the booking is rejected with an error message. The restricted flag is seeded in the database (no admin UI in the MVP).



\## Alternatives envisagées



\- \*\*Per-room allowlist of students\*\*: more flexible, but requires an extra table and management UI.

\- \*\*Staff-only + admin screen\*\*: useful later, but adds UI work outside the MVP scope.

\- \*\*No restriction at all\*\*: contradicts the brief and the professor's requirement.



\## Justification



A single boolean flag with a role check is the simplest rule that satisfies the brief. It is easy to test: a Student POSTing to a restricted Room must be rejected, a Staff POSTing must succeed.

