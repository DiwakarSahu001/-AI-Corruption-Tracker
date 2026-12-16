# Phase 6 – Complaint Service

## Port
8083

## Database
`corruption_complaint` (PostgreSQL port 5434 in Docker)

## Key Endpoints
| Method | Path | Role | Description |
|--------|------|------|-------------|
| POST | /api/complaints | USER | Create complaint |
| GET | /api/complaints/my | USER | My complaints (paginated) |
| GET | /api/complaints/my/{id} | USER | Own complaint detail |
| PUT/PATCH | /api/complaints/my/{id} | USER | Update editable complaint |
| GET | /api/complaints/{id} | USER/INV/ADMIN/AUDITOR | Get by ID (ownership checked) |
| GET | /api/complaints | ADMIN/AUDITOR | Search + filter + pagination |
| GET | /api/complaints/assigned | INVESTIGATOR | Assigned to me |
| PATCH | /api/complaints/{id}/status | ADMIN/INVESTIGATOR | Status transition |
| PATCH | /api/complaints/{id}/assign | ADMIN | Assign investigator |

## Complaint Number
Format: `CT-YYYY-XXXXXX` (e.g. CT-2026-000001)

## Status Flow
SUBMITTED → UNDER_REVIEW → ASSIGNED → INVESTIGATION_IN_PROGRESS → RESOLVED → CLOSED
(with REJECTED possible from several states)

## Security
- JWT required for all complaint APIs
- Ownership enforced for USER
- Role-based access for ADMIN / INVESTIGATOR / AUDITOR
