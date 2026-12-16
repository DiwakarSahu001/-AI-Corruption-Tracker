# Architecture – Phase 5

```mermaid
flowchart TB
    Client --> Gateway[API Gateway :8080]
    Gateway --> Auth[Auth Service :8081]
    Gateway --> User[User Service :8082]
    Auth --> AuthDB[(corruption_auth)]
    User --> UserDB[(corruption_user)]
    Auth -->|Feign after register| User
    Auth --> Eureka
    User --> Eureka
```
