# Phase 5 – User Service

## Responsibility
- Owns user **profile** data (name, phone, address, status…)
- Does **not** own passwords / JWT / refresh tokens (Auth Service does)

## Ports
- User Service: **8082**
- Through Gateway: `http://localhost:8080/api/users/**`

## Key Endpoints
| Method | Path | Role | Description |
|--------|------|------|-------------|
| GET | /api/users/me | Authenticated | Own profile |
| PUT/PATCH | /api/users/me | Authenticated | Update own profile |
| GET | /api/users | ADMIN | List + search + pagination |
| PATCH | /api/users/{id}/status | ADMIN | Change status |
| DELETE | /api/users/{id} | ADMIN | Soft delete |
| POST | /api/users/internal/profile | Internal (secret header) | Called by Auth after register |

## Integration
After successful registration Auth Service calls User Service (via Eureka + Feign) to create the initial profile. Failure is logged but does not roll back authentication.

## Databases
- Auth → `corruption_auth` (port 5432)
- User → `corruption_user` (port 5433 in Docker)
