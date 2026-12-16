# Phase 7 – Kafka Event-Driven Architecture

## What was added
- Apache Kafka (KRaft mode, no ZooKeeper)
- Topic: `complaint-events` (primary), `user-events` (reserved)
- Event envelope with versioning, correlationId, aggregateId
- ComplaintEventPublisher inside Complaint Service
- Events published **after** successful DB operations

## Event Types
- COMPLAINT_CREATED
- COMPLAINT_UPDATED
- COMPLAINT_STATUS_CHANGED
- COMPLAINT_ASSIGNED
- COMPLAINT_RESOLVED
- COMPLAINT_REJECTED
- COMPLAINT_CLOSED

## Event Structure
```json
{
  "eventId": "UUID",
  "eventType": "COMPLAINT_CREATED",
  "eventVersion": 1,
  "occurredAt": "2026-11-25T15:30:00Z",
  "source": "COMPLAINT-SERVICE",
  "correlationId": "...",
  "aggregateType": "COMPLAINT",
  "aggregateId": "complaint-UUID",
  "payload": { ... }
}
```

## Message Key
`complaintId` → preserves ordering per complaint

## Ports
- Kafka: 9092
- Kafka UI (optional): 8090 (`docker compose --profile ui up`)

## Consistency Note
DB save succeeds → then Kafka publish.  
If Kafka fails, the DB change remains (logged).  
Future phase can introduce **Transactional Outbox** for stronger consistency.

## Future Consumers
- Notification Service (Phase 8)
- Audit Service (Phase 9)
- AI / Analytics services
