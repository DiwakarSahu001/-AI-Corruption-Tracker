# Architecture – Phase 8

```mermaid
flowchart TB
    Client --> Gateway[API Gateway :8080]
    Gateway --> Auth & User & Complaint
    Complaint --> Kafka[Kafka :9092]
    Kafka --> Notification[Notification Service :8085]
    Notification --> NotifDB[(corruption_notification)]
    Notification --> SMTP[Email SMTP]
    Notification --> User[User Service for email lookup]
```
