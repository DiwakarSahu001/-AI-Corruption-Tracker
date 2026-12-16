# Architecture – Phase 6

```mermaid
flowchart TB
    Client --> Gateway[API Gateway :8080]
    Gateway --> Auth[Auth :8081]
    Gateway --> User[User :8082]
    Gateway --> Complaint[Complaint :8083]
    Auth --> AuthDB[(corruption_auth)]
    User --> UserDB[(corruption_user)]
    Complaint --> ComplaintDB[(corruption_complaint)]
    Auth --> Eureka
    User --> Eureka
    Complaint --> Eureka
```
