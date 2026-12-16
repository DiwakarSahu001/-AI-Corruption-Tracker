# Architecture – Phase 15

```mermaid
flowchart LR
    Kafka --> Analytics[Analytics :8091]
    Analytics --> DB[(corruption_analytics)]
    Gateway --> Analytics
```
