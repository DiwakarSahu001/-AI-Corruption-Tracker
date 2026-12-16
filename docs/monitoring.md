# Monitoring & Logging

## Local / Docker

- Each Spring service exposes Actuator ` /actuator/health ` used by Compose healthchecks.
- Eureka dashboard: http://localhost:8761
- Kafka UI (optional profile): http://localhost:8099

Enable Prometheus metrics (per service `application.yml`):

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
  metrics:
    tags:
      application: ${spring.application.name}
```

Scrape with Prometheus + Grafana (not shipped in compose to keep the stack lighter).

## Structured logs

- Default log level INFO; security packages WARN.
- Prefer JSON logging appender in production (Logback logstash encoder) and ship to CloudWatch Logs or ELK.
- **Do not log** JWT tokens, passwords, or full complaint evidence payloads.

## Correlation

- Recommend propagating `X-Request-Id` / `X-Correlation-Id` through Gateway filters (future enhancement).

## AWS

- ECS: enable Container Insights.
- RDS: Enhanced Monitoring + Performance Insights (optional).
- Alarms: 5xx rate on ALB, CPU/memory on tasks, free storage on RDS, Kafka lag if MSK.
