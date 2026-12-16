# Phase 15 – Analytics Service

## Port
8091

## Metrics (from Kafka complaint-events)
- Total / by status / by category / by priority / by location / monthly
- Resolution rate

## APIs (ADMIN / AUDITOR / INVESTIGATOR)
GET /api/analytics/overview
GET /api/analytics/categories
GET /api/analytics/locations
GET /api/analytics/monthly-trends
GET /api/analytics/resolution
GET /api/analytics/priority
GET /api/analytics/dashboard

Idempotent event processing via processed_analytics_events.
