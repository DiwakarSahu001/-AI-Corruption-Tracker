# Phase 17 – Frontend–Backend Integration & E2E Verification

## Critical fixes applied

### 1. API Gateway path rewrite (breaking bug)
Previously Gateway used `RewritePath=/api/auth/(?<segment>.*), /${segment}` which stripped `/api/auth` and sent `/login` to Auth Service while controllers are mapped at `/api/auth/login`.

**Fix:** Removed all path rewrites. Gateway now forwards the full path to services.

### 2. CORS
Gateway global CORS allows `http://localhost:*` for the Vite dev server with credentials.

### 3. Missing Gateway routes
Added routes for:
- `/api/embeddings/**` → embedding-service
- `/api/rag/**` → rag-service
- `/api/duplicates/**` → duplicate-detection-service

### 4. Auth contract
Frontend now expects:
```json
{
  "accessToken": "...",
  "refreshToken": "...",
  "user": { "id", "email", "role", "firstName", "lastName" }
}
```
Register sends `firstName`, `lastName`, `email`, `password`.

### 5. Complaint create contract
Required fields match backend `ComplaintCreateRequest`:
- title, description, category, priority, location, incidentDate (YYYY-MM-DD)

Citizen detail uses `/api/complaints/my/{id}` when role is CITIZEN.

## Architecture
```
React (5173) → API Gateway (8080) → Microservices → DB / Kafka / Redis
```

Env: `VITE_API_BASE_URL=http://localhost:8080`

## Manual E2E checklist

### Auth
- [ ] Register citizen → 201/200
- [ ] Login → receives accessToken + user.role
- [ ] Protected `/app` without token redirects to `/login`
- [ ] Logout clears localStorage

### Citizen complaint flow
- [ ] Create complaint with all required fields
- [ ] UI shows complaintNumber from backend
- [ ] My Complaints lists created item
- [ ] Detail page loads for owner

### Kafka side-effects (with services up)
- [ ] Notification consumer processes COMPLAINT_CREATED
- [ ] Analytics counters update
- [ ] Embedding / duplicate detection consume events (async)

### Staff
- [ ] ADMIN login → Analytics dashboard loads `/api/analytics/dashboard`
- [ ] INVESTIGATOR → AI classify + RAG ask (may need GEMINI_API_KEY)
- [ ] USER cannot access analytics (403)

### Security
- [ ] No token → 401 on protected APIs
- [ ] Wrong role → 403
- [ ] Cannot open another citizen’s `/api/complaints/my/{id}`

## Known limitations (honest)

| Area | Status |
|------|--------|
| Evidence upload UI | Backend Evidence/MinIO service not fully implemented in prior phases — UI not claiming upload success |
| Forgot password / reset | Documented as future; Auth endpoints not present |
| WebSocket notifications | REST polling only; no SSE/WebSocket in backend |
| Playwright suite | Checklist provided; full browser automation not run in this environment without live stack |
| Multi-department RBAC UI | Backend roles are CITIZEN/INVESTIGATOR/ADMIN/AUDITOR — no separate DEPARTMENT_ADMIN entity |

## Run full stack (local)
1. Start infra: Postgres instances, Kafka, Redis, Eureka, Config
2. Start microservices (auth, user, complaint, notification, analytics, …)
3. Start API Gateway on 8080
4. `cd frontend && npm install && npm run dev`

## curl smoke tests
```bash
# Register
curl -s -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Test","lastName":"User","email":"test@example.com","password":"Password1"}'

# Login
curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"test@example.com","password":"Password1"}'
```
