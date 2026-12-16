# Phase 12 – Embeddings + pgvector

## Port
8088

## Database
`corruption_embedding` with **pgvector** (port 5437)

## Flow
Kafka COMPLAINT_CREATED/UPDATED → text prep → SHA-256 → Gemini embed → store vector

## APIs
| Method | Path | Role |
|--------|------|------|
| POST | /api/embeddings/complaints/{id} | ADMIN/INVESTIGATOR |
| GET | /api/embeddings/complaints/{id}/status | ADMIN/INV/AUDITOR |
| POST | /api/embeddings/search | ADMIN/INV/AUDITOR |
| POST | /api/embeddings/complaints/{id}/rebuild | ADMIN/INVESTIGATOR |
| GET | /api/embeddings/statistics | ADMIN/AUDITOR |

## Notes
- Dimension default: 768
- Cosine distance via pgvector `<=>`
- HNSW index
- Without GEMINI_API_KEY: deterministic mock embeddings for local dev
- **No RAG** in this phase
