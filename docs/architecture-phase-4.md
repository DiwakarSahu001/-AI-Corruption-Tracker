# Architecture – Phase 4

```mermaid
flowchart TB
    Client[Client / Postman]
    Gateway[API Gateway :8080]
    Auth[Auth Service :8081]
    Eureka[Eureka :8761]
    Config[Config Server :8888]
    DB[(PostgreSQL<br/>corruption_auth)]

    Client --> Gateway
    Gateway --> Auth
    Auth --> Eureka
    Auth --> Config
    Auth --> DB
```

## Token Flow

1. Register / Login → Access JWT + Opaque Refresh Token
2. Protected call → `Authorization: Bearer <access>`
3. Access expired → `/api/auth/refresh` with refresh token (rotation)
4. Logout → revoke refresh token
