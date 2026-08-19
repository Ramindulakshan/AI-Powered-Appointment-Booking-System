# Configuration

Backend variables include `MONGODB_URI`, a strong `JWT_SECRET`, access/refresh TTL,
allowed origins, port, seed toggle, `AUTH_COOKIE_SECURE=true` outside local HTTP,
and optional model/integration credentials.

Password reset email uses Spring Mail variables such as `SPRING_MAIL_HOST`,
`SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, and `SPRING_MAIL_PASSWORD`, plus
`PASSWORD_RESET_BASE_URL=http://localhost:5173/reset-password` and an optional
`PASSWORD_RESET_FROM`. Without mail configuration, requests remain enumeration-safe
but no message is delivered.

Administrator-created staff and customer accounts use a separate one-time activation
link configured with `ACCOUNT_INVITATION_BASE_URL=http://localhost:5173/activate`.
The same Spring Mail settings and sender are used. When mail is not configured, the
API returns `NOT_CONFIGURED` as the invitation delivery state; it never returns or
logs the raw activation token.
Admin uses `VITE_API_BASE_URL`. Flutter receives `API_BASE_URL` with `--dart-define`.

Local defaults must be safe for development and must never embed production
credentials. Secrets stay outside Git. Production startup should fail clearly when
required secure values are missing.
