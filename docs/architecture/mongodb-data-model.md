# MongoDB Data Model

- `users`: normalized unique email, password hash, profile, roles, activation state,
  audit timestamps, and optimistic-lock version.
- `account_invitations`: unique token hash, user, 24-hour expiry, delivery state,
  consumption time, and optimistic-lock version. Raw invitation tokens are delivered
  through the configured adapter and are never persisted.
- `refresh_tokens`: hashed token, user, expiry, revocation, and replacement. Use a
  TTL index.
- `services`: normalized unique name, display name, description, duration,
  minor-unit price, currency, active state, timestamps, and version.
- `staff`: unique linked user, supported services, weekly schedule, timezone, active
  state, timestamps, and version.
- `availability_exceptions`: staff, UTC interval, type, and reason.
- `appointments`: customer, staff, service, UTC interval, status, notes, external
  event reference, idempotency key, timestamps, and version.
- `assistant_sessions`: short summary, typed pending action, user, and TTL expiry.
- `audit_events`: actor, action, target, time, correlation ID, outcome, safe metadata.
- `admin_idempotency`: unique actor/operation/key claim, request fingerprint,
  completion state, resource reference, and TTL. This prevents duplicate privileged
  creation when clients retry.

Important indexes include `(staffId, startTime, endTime)`,
`(customerId, startTime)`, `(status, startTime)`, and unique idempotency keys.
Appointment creation must revalidate qualifications, working hours, exceptions,
duration, and overlap immediately before persistence.
