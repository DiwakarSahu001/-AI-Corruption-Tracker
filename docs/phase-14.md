# Phase 14 – Duplicate Complaint Detection

## Port
8090

## Flow
COMPLAINT_CREATED → Kafka → Embedding search → candidates scored → PENDING_REVIEW → human review

## Classification
- HIGH_SIMILARITY ≥ 0.90
- MEDIUM_SIMILARITY ≥ 0.75
- Below medium threshold: ignored

## Critical rule
AI never auto-rejects or closes complaints. Human review is mandatory.

## APIs
POST /api/duplicates/complaints/{id}/detect
GET  /api/duplicates/complaints/{id}/status
GET  /api/duplicates/complaints/{id}
PATCH /api/duplicates/candidates/{id}/review
GET  /api/duplicates/reviews/pending
GET  /api/duplicates/statistics
