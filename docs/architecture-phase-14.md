# Architecture – Phase 14

```mermaid
flowchart LR
    Kafka --> Dup[Duplicate Detection :8090]
    Dup --> Embedding
    Dup --> Complaint
    Dup --> DupDB[(corruption_duplicate)]
```
