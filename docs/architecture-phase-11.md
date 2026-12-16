# Architecture – Phase 11

```mermaid
flowchart LR
    Client --> Gateway
    Gateway --> AI[AI Service :8087]
    AI -->|optional| Gemini[Google Gemini]
    Complaint -.->|future call| AI
```
