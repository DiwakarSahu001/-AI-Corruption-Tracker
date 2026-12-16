# Architecture – Phase 7

```mermaid
flowchart TB
    Client --> Gateway[API Gateway :8080]
    Gateway --> Auth[Auth :8081]
    Gateway --> User[User :8082]
    Gateway --> Complaint[Complaint :8083]
    Complaint --> DB[(corruption_complaint)]
    Complaint -->|publish| Kafka[Kafka :9092]
    Kafka -.->|future| Notif[Notification Service]
    Kafka -.->|future| Audit[Audit Service]
    Kafka -.->|future| AI[AI Service]
```
