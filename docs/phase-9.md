# Phase 9 – Audit Service

## Port
8086

## Database
`corruption_audit` (PostgreSQL port 5436 in Docker)

## Responsibilities
- Consume `complaint-events` from Kafka
- Store **immutable** audit records
- Idempotent processing (unique `event_id`)
- Read-only APIs for ADMIN / AUDITOR

## APIs (read-only)
| Method | Path | Role |
|--------|------|------|
| GET | /api/audit | ADMIN/AUDITOR – search + filter |
| GET | /api/audit/{id} | ADMIN/AUDITOR |
| GET | /api/audit/aggregate/{aggregateId} | ADMIN/AUDITOR – timeline for a complaint |

## No update / delete
Audit records are append-only and immutable.
