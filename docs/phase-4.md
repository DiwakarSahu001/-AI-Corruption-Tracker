# Phase 4 – Auth Service

## Endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | /api/auth/register | No | Register new user (role forced to USER) |
| POST | /api/auth/login | No | Login → access + refresh token |
| POST | /api/auth/refresh | No | Rotate refresh token + new access token |
| POST | /api/auth/logout | No | Revoke refresh token |
| GET | /api/auth/me | Yes (Bearer) | Current user profile |

## Security

- Passwords hashed with **BCrypt (strength 12)**
- Access token: JWT, short-lived (default 15 min)
- Refresh token: opaque random 64-byte, **SHA-256 hashed** in DB, 7 days
- Refresh token rotation on every refresh
- JWT secret & DB credentials from **environment variables only**
- No passwords / tokens / secrets in logs or responses

## Database

- PostgreSQL database: `corruption_auth`
- Flyway migrations: `V1__create_users_table.sql`, `V2__create_refresh_tokens_table.sql`
- `ddl-auto=validate`

## Ports

- Auth Service: **8081**
- Through Gateway: `http://localhost:8080/api/auth/**`

## Local run (Windows)

1. Start PostgreSQL (or use docker compose for postgres-auth)
2. Set env (optional):
   ```
   set JWT_SECRET=YourVeryLongSecureSecretAtLeast32Bytes!!
   ```
3. Run order:
   - Config Server
   - Eureka
   - Auth Service
   - API Gateway
