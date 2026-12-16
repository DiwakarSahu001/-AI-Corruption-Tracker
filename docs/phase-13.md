# Phase 13 – RAG Investigation Assistant

## Port
8089

## Pipeline
Question → Auth → Embedding search → Complaint auth filter → Context → Gemini → Answer + sources

## APIs
| Method | Path | Role |
|--------|------|------|
| POST | /api/rag/ask | ADMIN/INVESTIGATOR |
| POST | /api/rag/conversations | ADMIN/INVESTIGATOR |
| GET | /api/rag/conversations | ADMIN/INVESTIGATOR |
| GET | /api/rag/conversations/{id} | owner |
| DELETE | /api/rag/conversations/{id} | owner |

## Safety
- Decision-support only – never declares guilt
- Only authorized complaints enter LLM context
- Sources returned for every grounded answer
- Conversation ownership enforced
