# MongoDB Data Model

- `users`: normalized unique email, password hash, profile, roles, status, audit
  timestamps, and version.
- `refresh_tokens`: hashed token, user, expiry, revocation, and replacement. Use a
  TTL index.
- `services`: name, description, duration, minor-unit price, currency, active state,
  timestamps, and version.
- `staff`: user, supported services, weekly schedule, timezone, active state.
- `availability_exceptions`: staff, UTC interval, type, and reason.
- `appointments`: customer, staff, service, UTC interval, status, notes, external
  event reference, idempotency key, timestamps, and version.
- `assistant_sessions`: short summary, typed pending action, user, and TTL expiry.
- `audit_events`: actor, action, target, time, correlation ID, outcome, safe metadata.

Important indexes include `(staffId, startTime, endTime)`,
`(customerId, startTime)`, `(status, startTime)`, and unique idempotency keys.
Appointment creation must revalidate qualifications, working hours, exceptions,
duration, and overlap immediately before persistence.

