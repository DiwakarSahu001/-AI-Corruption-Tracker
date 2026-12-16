# Architecture – Phase 2

## Overview

Phase 2 establishes the two foundational infrastructure services:

1. **Config Server** – centralized externalized configuration
2. **Eureka Server** – service discovery / registry

```mermaid
flowchart TB
    subgraph Config
        ConfigRepo[config-repo<br/>Git / local files]
        ConfigServer[Config Server<br/>:8888]
        ConfigRepo --> ConfigServer
    end

    subgraph Discovery
        Eureka[Eureka Server<br/>:8761]
    end

    ConfigServer -.->|future services<br/>fetch config| FutureMS[Future Microservices<br/>Auth / User / Complaint / ...]
    Eureka -.->|future services<br/>register & discover| FutureMS

    style ConfigServer fill:#4CAF50,color:#fff
    style Eureka fill:#2196F3,color:#fff
    style FutureMS fill:#9E9E9E,color:#fff
```

## Startup Order (recommended)

1. Config Server (port 8888)
2. Eureka Server (port 8761)
3. Later: business microservices

Eureka does **not** depend on Config Server at runtime in this design so that the discovery plane remains available even if configuration is temporarily unavailable.

## Configuration Strategy

- Common settings → `config-repo/application.yml`
- Service-specific → `config-repo/<service-name>.yml`
- Secrets → environment variables / secret managers (never committed)

---

## Phase 3 Addition – API Gateway

```mermaid
flowchart TB
    Frontend[React Frontend]
    Gateway[API Gateway :8080]
    Eureka[Eureka :8761]
    Config[Config Server :8888]

    Frontend --> Gateway
    Gateway --> Eureka
    Gateway -.->|future| Auth[Auth Service]
    Gateway -.->|future| User[User Service]
    Gateway -.->|future| Complaint[Complaint Service]
```
