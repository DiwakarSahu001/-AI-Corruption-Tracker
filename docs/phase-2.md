# Phase 2 – Config Server & Eureka

## 1. What is Config Server?
Spring Cloud Config Server provides a centralized place to manage external configuration for all microservices. Applications fetch their configuration at startup (and optionally refresh it).

## 2. Why Config Server?
- Single source of truth for configuration
- Environment-specific overrides without rebuilding
- Easy to rotate non-secret settings
- Supports Git (or other backends) for versioned config

## 3. What is Eureka?
Netflix Eureka is a service registry. Microservices register themselves and discover other services by name instead of hard-coded host/port.

## 4. Why Eureka?
- Dynamic service discovery
- Load-balancing ready (with Spring Cloud LoadBalancer)
- Health-aware registration
- Foundation for the API Gateway in the next phase

## 5. Config Server Architecture
- Runs on port **8888**
- Reads from `config-repo` (local folder or remote Git via `CONFIG_REPO_URI`)
- Exposes `/actuator/health`, `/actuator/info`
- Configuration endpoints: `/{application}/{profile}`

## 6. Eureka Architecture
- Runs on port **8761**
- Dashboard: http://localhost:8761
- Does **not** register itself (`register-with-eureka: false`)
- Does **not** fetch its own registry (`fetch-registry: false`)

## 7. Configuration Repository
Located at project root: `config-repo/`

Contains:
- `application.yml` – common settings
- `<service>.yml` – one file per future service (templates only)

## 8. Environment Variables
| Variable          | Purpose                              | Example                          |
|-------------------|--------------------------------------|----------------------------------|
| CONFIG_REPO_URI   | Location of config repository        | `file:///config-repo` or Git URL |

Never put passwords, JWT secrets or API keys in the yml files.

## 9. Health Checks
- Config Server: `GET http://localhost:8888/actuator/health`
- Eureka: `GET http://localhost:8761/actuator/health`

Both should return `"status":"UP"`.

## 10. Docker
Dockerfiles are under `infrastructure/docker/`.
Build JARs first, then:

```bash
docker compose build
docker compose up -d
```

## 11. Local Development (Windows)
```cmd
cd backend
mvn -pl config-server -am spring-boot:run
```
In another terminal:
```cmd
mvn -pl eureka-server -am spring-boot:run
```

For Config Server to see the local repo, set:
```
set CONFIG_REPO_URI=file:///C:/path/to/corruption-tracker/config-repo
```

## 12. Troubleshooting
| Problem                        | Likely Cause                     | Fix                                      |
|--------------------------------|----------------------------------|------------------------------------------|
| Config Server cannot find repo | Wrong CONFIG_REPO_URI            | Use absolute file:// URI                 |
| Eureka dashboard empty         | Expected in Phase 2              | No client services registered yet        |
| Port already in use            | Previous process still running   | `netstat -ano | findstr :8888` then kill |
| Health returns DOWN            | Application failed to start      | Check logs                               |
