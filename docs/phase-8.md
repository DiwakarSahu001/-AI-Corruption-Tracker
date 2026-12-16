# Phase 8 – Notification Service

## Port
8085

## Database
`corruption_notification` (PostgreSQL port 5435 in Docker)

## Responsibilities
- Consume `complaint-events` from Kafka
- Idempotent processing (`processed_events` table)
- Create in-app notifications
- Send email (optional, SMTP)
- APIs for users to view / mark-read notifications

## Key Endpoints
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/notifications/my | My notifications (paginated, filterable) |
| GET | /api/notifications/{id} | Single notification (owner only) |
| PATCH | /api/notifications/{id}/read | Mark as read |
| PATCH | /api/notifications/my/read-all | Mark all as read |
| GET | /api/notifications/my/unread-count | Unread count |

## Event Types Handled
COMPLAINT_CREATED, STATUS_CHANGED, ASSIGNED, RESOLVED, REJECTED, CLOSED

## Idempotency
Unique constraint on `processed_events.event_id` + existence check before processing.
