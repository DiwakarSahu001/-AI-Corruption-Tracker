# Corruption Tracker

**Phase 18 – Final Deployment, Production Readiness & Project Completion**

Citizen-facing platform to report, track, and investigate corruption complaints with AI-assisted classification, duplicate detection, analytics, and role-based workflows.

---

## Status

| Area | Status |
|------|--------|
| Microservices (Auth, User, Complaint, Notification, Audit, AI, Analytics, Embedding, RAG, Duplicate) | Implemented |
| API Gateway + Eureka + Config Server | Implemented |
| React frontend (public + citizen + admin tools) | Implemented |
| Docker Compose (infra + services) | Fixed & production-ready (Phase 18) |
| CI (GitHub Actions) | Configured |
| Evidence / Investigation services | Stub modules only (not fully implemented in prior phases) |
| AWS live deployment | Architecture documented – not deployed in this environment |
| Full automated E2E suite | Manual checklist + smoke script |

---

## Architecture (high level)

```
┌─────────────┐     ┌──────────────┐     ┌─────────────────────────────┐
│  React SPA  │────▶│ API Gateway  │────▶│  Microservices (Eureka)     │
│  :5173      │     │  :8080       │     │  Auth User Complaint …      │
└─────────────┘     └──────────────┘     └───────────┬─────────────────┘
                                                     │
                    ┌────────────┬───────────────────┼──────────────┐
                    ▼            ▼                   ▼              ▼
               PostgreSQL     Kafka              Redis         Gemini API
               (per service)  (events)         (sessions)
```

### Microservices

| Service | Port | Responsibility |
|---------|------|----------------|
| config-server | 8888 | Centralized configuration |
| eureka-server | 8761 | Service discovery |
| api-gateway | 8080 | Routing, CORS |
| auth-service | 8081 | Register / login / JWT |
| user-service | 8082 | User profiles |
| complaint-service | 8083 | Complaint CRUD + lifecycle |
| notification-service | 8085 | User notifications |
| audit-service | 8086 | Audit trail |
| ai-service | 8087 | Classification (Gemini) |
| embedding-service | 8088 | Text embeddings |
| rag-service | 8089 | RAG assistant |
| duplicate-detection-service | 8090 | Near-duplicate detection |
| analytics-service | 8091 | Aggregated metrics |

---

## Quick start (local)

### Prerequisites

- Java 21+, Maven 3.9+
- Node.js 20+
- Docker & Docker Compose v2
- (Optional) Gemini API key for AI features

### 1. Environment

```bash
cp .env.example .env
# Edit JWT_SECRET and GEMINI_API_KEY at minimum
```

### 2. Build backend JARs (required before Docker image builds)

```bash
cd backend
mvn -B -DskipTests package
cd ..
```

### 3. Start infrastructure + services

```bash
docker compose up -d --build
```

Wait until Eureka shows registered instances: http://localhost:8761

### 4. Frontend (development)

```bash
cd frontend
cp .env.example .env   # VITE_API_BASE_URL=http://localhost:8080
npm install
npm run dev            # http://localhost:5173
```

### 5. Frontend (production container)

```bash
docker compose --profile frontend up -d --build
# http://localhost:5173 (nginx serving static build)
```

### 6. Smoke test

```bash
chmod +x scripts/smoke-api.sh
./scripts/smoke-api.sh
```

---

## Docker notes

- Existing Dockerfiles under `infrastructure/docker/<service>/` expect pre-built JARs in `backend/<service>/target/`.
- Non-root user is used in JRE images.
- All Postgres instances use named volumes – data survives container restarts.
- Kafka runs in KRaft mode (no external Zookeeper).
- Optional Kafka UI: `docker compose --profile ui up -d`

---

## Authentication & roles

- JWT access + refresh tokens (Auth service).
- Roles used by backend: `CITIZEN`, `INVESTIGATOR`, `ADMIN`, `AUDITOR`.
- Frontend protects `/app/**` routes via `AuthContext`.

---

## API surface (via Gateway)

| Path | Service |
|------|---------|
| `/api/auth/**` | auth-service |
| `/api/users/**` | user-service |
| `/api/complaints/**` | complaint-service |
| `/api/notifications/**` | notification-service |
| `/api/audit/**` | audit-service |
| `/api/ai/**` | ai-service |
| `/api/analytics/**` | analytics-service |
| `/api/embeddings/**` | embedding-service |
| `/api/rag/**` | rag-service |
| `/api/duplicates/**` | duplicate-detection-service |

---

## CI/CD

GitHub Actions workflow: `.github/workflows/ci.yml`

- Backend: Maven package + unit tests
- Frontend: `npm run build`
- Docker: sample image builds on push

Deploy job is disabled until registry/AWS secrets are configured (documented in `docs/aws-architecture.md`).

---

## Documentation index

| Document | Description |
|----------|-------------|
| [docs/phase-18.md](docs/phase-18.md) | **Final completion report** |
| [docs/aws-architecture.md](docs/aws-architecture.md) | AWS deployment design |
| [docs/security.md](docs/security.md) | Security checklist |
| [docs/monitoring.md](docs/monitoring.md) | Observability |
| [docs/backup-restore.md](docs/backup-restore.md) | DB backup / restore |
| [docs/phase-17.md](docs/phase-17.md) | Integration fixes |
| [docs/integration-checklist.md](docs/integration-checklist.md) | E2E checklist |

---

## Known limitations (honest)

1. **Evidence service** and **Investigation service** are stub POM modules only – object storage upload and investigation workflow APIs were not fully implemented in phases 1–17.
2. **Password reset / forgot password** endpoints are not present.
3. **WebSocket / SSE** push notifications are not implemented (REST polling only).
4. **Live AWS deployment** was not executed in this environment – architecture and IAM guidance only.
5. AI features require a valid `GEMINI_API_KEY`; without it, classify/RAG endpoints may fail or degrade.
6. Full browser automation (Playwright) is not part of the shipped CI; use the smoke script + manual checklist.

---

## Troubleshooting

| Issue | Action |
|-------|--------|
| Gateway 503 | Check Eureka dashboard – services not registered yet |
| Auth 401 after login | Ensure same `JWT_SECRET` across auth + all services |
| Frontend CORS errors | Gateway CORS allows `http://localhost:*` – confirm Vite origin |
| Docker build fails (no JAR) | Run `mvn -DskipTests package` in `backend/` first |
| Postgres connection refused | Wait for healthchecks; inspect `docker compose ps` |

---

## License / usage

Educational / demonstration project. Do not store real personal complaint data without a proper legal and security review.
