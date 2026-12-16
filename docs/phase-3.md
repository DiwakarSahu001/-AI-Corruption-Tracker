# Phase 3 – API Gateway

## What was implemented

- Spring Cloud Gateway on port **8080**
- Registers with Eureka
- Pre-defined routes for all future services (`/api/auth/**`, `/api/users/**`, `/api/complaints/**` etc.)
- Global **Correlation ID** filter (`X-Correlation-ID`)
- CORS configuration for React frontend (localhost:5173 / 3000)
- Actuator health + gateway endpoints
- LoadBalancer support (`lb://service-name`)

## Startup order

1. Config Server (8888)
2. Eureka Server (8761)
3. **API Gateway (8080)**

## Important URLs

| Endpoint | Description |
|----------|-------------|
| http://localhost:8080/actuator/health | Gateway health |
| http://localhost:8080/actuator/gateway/routes | List of routes |
| http://localhost:8761 | Eureka dashboard (Gateway should appear after start) |

## Notes

- Actual Auth / User / Complaint services are **not** implemented yet.
- Requests to those routes will return 503 until the services are up and registered.
- This is expected and correct for Phase 3.
