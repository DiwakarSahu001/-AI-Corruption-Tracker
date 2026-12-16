# Backend POM Fixes & Test Report (Phase 18 patch)

## Problems fixed
1. Parent `backend/pom.xml` missing modules: `embedding-service`, `rag-service`, `duplicate-detection-service`
2. All child POMs missing `<relativePath>../pom.xml</relativePath>`
3. Corrupted XML in auth/user/complaint/notification POMs (missing `</dependency>`, unescaped `&`)
4. `complaint-service` missing Redis/cache deps required by source
5. Stub modules investigation/evidence: spring-boot repackage skipped (no main class)
6. Missing `jakarta.validation.constraints.Size` import in user-service DTO
7. Parent lacked modern `maven-surefire-plugin` (old 2.12.4 could not run JUnit 5)
8. `config-server` tests: switched to `native` profile + correct `search-locations` so health returns UP without a git repo

## Verification results (2026-12-16)

### Structure
- 16 modules in parent ↔ 16 service directories: match
- All POMs well-formed XML
- All children have relativePath

### Maven build
```text
mvn -B -DskipTests clean package
BUILD SUCCESS — 16/16 modules
```

### Spring Boot executable JARs
| Service | Start-Class | Smoke |
|---------|-------------|-------|
| config-server | ConfigServerApplication | health UP, serves auth-service.yml |
| eureka-server | EurekaServerApplication | health UP, dashboard 200 |
| api-gateway | ApiGatewayApplication | health UP |
| auth, user, complaint, notification, audit, ai, analytics, embedding, rag, duplicate | present + Start-Class set | (need Postgres/Kafka/Redis for full runtime) |
| investigation, evidence | empty stub jars (intentional) | n/a |

### Unit tests (JUnit 5)
```text
mvn -B test -pl config-server,eureka-server,api-gateway
Tests run: config-server 3, eureka-server (context), api-gateway 2
Failures: 0  Errors: 0
BUILD SUCCESS
```

Other services ship few/no unit tests in this phase; compile + package is the primary gate.

## How to rebuild
```bash
cd backend
mvn -B -DskipTests clean package   # full JARs
mvn -B test -pl config-server,eureka-server,api-gateway   # infra unit tests
```
