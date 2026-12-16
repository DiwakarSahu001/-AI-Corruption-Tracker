# Architecture – Phase 9

```mermaid
flowchart TB
    Complaint --> Kafka
    Kafka --> Notification
    Kafka --> Audit[Audit Service :8086]
    Audit --> AuditDB[(corruption_audit)]
```
