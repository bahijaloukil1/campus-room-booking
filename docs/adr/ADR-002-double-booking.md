\# ADR-002: Prevent Double Bookings with Overlap Rejection



\## Contexte



Two Bookings for the same Room must never overlap in time. The app must enforce this rule on the server side so concurrent or repeated submissions cannot create conflicts. Adjacent Time slots (one ending at 10:00, the next starting at 10:00) are legitimate and must be allowed. Cancelling a Booking must free its Time slot for future Bookings.



\## Décision



A new Booking is rejected if any existing \*\*Confirmed\*\* Booking for the same Room overlaps its Time slot. Two Time slots overlap if `start1 < end2` and `start2 < end1`. Adjacent slots are allowed. \*\*Cancelled\*\* Bookings are excluded from the check. The rejection returns an error message on the booking page.



\## Alternatives envisagées



\- \*\*Database unique constraint on (room, start, end)\*\*: simple, but only catches exact matches, not partial overlaps.

\- \*\*Pessimistic locking on Room during booking\*\*: safe for high concurrency, but overkill for a local H2 MVP and complicates tests.

\- \*\*Allow overlaps and show warnings\*\*: weakens the core guarantee of the app.



\## Justification



Server-side overlap check is simple, testable with MockMvc + H2, and directly enforces the business rule. Excluding Cancelled Bookings keeps the slot reusable.

