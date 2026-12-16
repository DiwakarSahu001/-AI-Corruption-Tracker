# Integration Checklist – Phase 17

## Gateway routes (must return upstream, not 404 from rewrite)
- /api/auth/**
- /api/users/**
- /api/complaints/**
- /api/notifications/**
- /api/audit/**
- /api/ai/**
- /api/analytics/**
- /api/embeddings/**
- /api/rag/**
- /api/duplicates/**

## Frontend → Backend mapping
| UI action | Method | Path |
|-----------|--------|------|
| Register | POST | /api/auth/register |
| Login | POST | /api/auth/login |
| Refresh | POST | /api/auth/refresh |
| Logout | POST | /api/auth/logout |
| Create complaint | POST | /api/complaints |
| My list | GET | /api/complaints/my |
| My detail | GET | /api/complaints/my/{id} |
| Staff detail | GET | /api/complaints/{id} |
| Notifications | GET | /api/notifications/my |
| Analytics dashboard | GET | /api/analytics/dashboard |
| AI classify | POST | /api/ai/classify |
| RAG ask | POST | /api/rag/ask |

## Bugs fixed in Phase 17
1. Gateway RewritePath stripping `/api/*` prefixes
2. Missing CORS for Vite origin
3. Missing routes for embedding/rag/duplicate services
4. Frontend register body mismatch (fullName vs firstName/lastName)
5. Frontend login parsing (nested `user` object)
6. Complaint create missing required `incidentDate`
