# System Overview

The system is a modular monolith exposed through a versioned REST API. MongoDB is
the source of truth. The React admin dashboard and Flutter app are independent
clients of the same contract.

```text
React Admin ──┐
              ├── Spring Boot API ── MongoDB
Flutter App ──┘         │
                        ├── grounded assistant tools
                        ├── calendar adapter
                        └── notification adapter
```

Modules cover authentication, users, services, staff, availability, appointments,
the assistant, notifications, integrations, and audit. The application layer owns
business use cases; HTTP and MongoDB are adapters.

Both clients authenticate through the same API. The admin accepts only `ADMIN` and
`STAFF`; Flutter is primarily for `CUSTOMER`. The server validates roles and
resource ownership. Access tokens are short lived and refresh tokens are revocable.

Java, MongoDB, Node, and FVM-managed Flutter run directly without Docker.

