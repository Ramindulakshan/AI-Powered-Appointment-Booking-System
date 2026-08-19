# Serene Admin

Premium React administration client for the appointment platform.

## Local setup

1. Copy `.env.example` to `.env.local` and adjust the API URL.
2. Run `npm install`.
3. Run `npm run dev`.

The backend must expose `/api/v1/auth/login`, `/auth/refresh`, and `/auth/logout`.
Access tokens remain in memory. Rotating browser refresh tokens are delivered only
through a SameSite, HttpOnly cookie and are never stored in JavaScript-readable
storage. Set `AUTH_COOKIE_SECURE=true` behind production HTTPS. Only `ADMIN` and
`STAFF` roles can enter protected routes; the backend separately enforces every
administrative permission.
