# Architecture – Phase 12

```mermaid
flowchart LR
    Kafka --> Embedding[Embedding Service :8088]
    Embedding --> Gemini[Gemini Embeddings]
    Embedding --> PG[(pgvector DB)]
    Embedding -->|Feign| Complaint
```
