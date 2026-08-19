---
name: appointment-domain
description: Implement or review appointment availability, booking, rescheduling, cancellation, and assistant actions in this repository when domain invariants or API behavior are involved.
---

# Appointment Domain

Read `AGENTS.md`, `docs/architecture/mongodb-data-model.md`, and
`docs/architecture/api-conventions.md` before changing domain behavior.

Preserve these invariants:

- MongoDB is authoritative; calendars and notifications are projections.
- Store instants in UTC and interpret working hours through the staff IANA zone.
- Derive the customer from the authenticated principal, never request/model data.
- Revalidate service, provider, schedule, exceptions, and overlap before booking.
- Bind each idempotency key to the customer and request fingerprint.
- Make reservation acquisition recoverable after partial failure. Secondary audit
  or notification failures must not release finalized reservations.
- Cancellation releases reservations and has interrupted-work reconciliation.
- Rescheduling preserves the original until a replacement is secured.
- Assistant mutations use a short-lived, user-bound pending action, explicit
  confirmation, atomic claiming, and final domain revalidation.

Review authorization, conflicts, time-zone edges, retry behavior, and tests for
every mutation. Report any invariant that cannot be verified.

