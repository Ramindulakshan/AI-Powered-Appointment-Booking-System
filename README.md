# AI-Powered Appointment Booking System

A production-aware appointment platform with a Spring Boot 4/MongoDB backend, a
premium React admin dashboard, and a premium Flutter customer application. Both
clients require authentication, and the assistant can search real availability
and prepare appointment actions through grounded application tools.

## Applications

- `backend/` — Java 21, Spring Boot 4, Spring Security, Spring Data MongoDB,
  Spring AI, Actuator, and OpenTelemetry-compatible instrumentation.
- `admin-web/` — React, TypeScript, Vite, authenticated administrative workflows.
- `mobile/` — Flutter managed exclusively through FVM.
- `contracts/` — shared HTTP and assistant response contracts.
- `docs/` — architecture, context-engineering, design, testing, and operations.

Docker is intentionally not used.

## Prerequisites

- Java 21
- MongoDB Community Edition 8+ or MongoDB Atlas
- Node.js 22+ and npm
- Flutter Version Management (FVM)

See [local setup](docs/operations/local-setup.md) for installation and startup.
Focused architecture, AI, design, operations, and testing documents are indexed
in the [documentation guide](docs/README.md).

## Quick start

```bash
./scripts/run-backend.sh
./scripts/run-admin.sh
./scripts/run-mobile.sh
```

Export the variables in `docs/operations/configuration.md` through your shell or
put them in the automatically loaded, ignored `backend/.env` file. Never commit
secrets. MongoDB itself must be running before the backend starts.

## Local administrator

The local profile seeds bookable services but never embeds an administrator
password. Set `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` before the
first backend start. The password must contain at least 10 characters.

## Verification

```bash
./scripts/test-all.sh
```

Individual commands and troubleshooting are documented under `docs/operations/`.
