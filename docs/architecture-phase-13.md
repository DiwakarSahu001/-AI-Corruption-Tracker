# Architecture – Phase 13

```mermaid
flowchart LR
    Client --> Gateway
    Gateway --> RAG[RAG Service :8089]
    RAG --> Embedding
    RAG --> Complaint
    RAG --> Gemini
    RAG --> RagDB[(corruption_rag)]
```
