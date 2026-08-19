# Test Strategy

Backend tests cover domain rules, validation, token lifecycle, roles/ownership,
availability, overlaps, idempotency, status transitions, problems, and assistant
confirmation. Persistence integration tests use a configured test MongoDB without
Testcontainers.

Admin tests cover login, restoration, guards, navigation, UI states, accessibility,
and appointment workflows. Flutter uses FVM for unit, widget, and integration tests
covering authentication, navigation, booking, assistant behavior, accessibility,
and failures.

Release requires `scripts/test-all.sh`, code/security/UI review, and explicit notes
for any unavailable runtime or external integration.

