# API Conventions

- Base path: `/api/v1`.
- JSON uses camelCase and ISO-8601 timestamps.
- Times are UTC at the API boundary; timezone identifiers use IANA names.
- Lists expose items plus page, size, total items, and total pages.
- Retriable mutations accept `Idempotency-Key` where documented. Administrative
  service, staff, and customer creation require it and reject reuse with a different
  payload.
- Authentication supports login, registration, refresh, logout, and current user.

Errors use a stable code, readable message, correlation ID, timestamp, and optional
field errors. Stack traces and internal exception messages are never returned.
