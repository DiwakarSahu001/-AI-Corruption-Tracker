# Security Checklist – Corruption Tracker (Phase 18)

## Authentication & authorization

- [x] JWT access + refresh tokens issued by auth-service
- [x] Shared `JWT_SECRET` validated in service filters
- [x] Role claims available for RBAC
- [ ] Production: rotate secrets; use short-lived access tokens
- [ ] Production: refresh-token rotation / reuse detection

## Passwords

- [x] BCrypt (or equivalent) hashing in auth-service (existing)
- [ ] Enforce password complexity policy at API validation layer

## Transport

- [x] HTTPS readiness documented (ALB + ACM)
- [ ] Local compose remains HTTP – enable TLS termination at reverse proxy for any exposed demo

## CORS

- [x] Gateway allows `http://localhost:*` / `127.0.0.1:*` for Vite
- [ ] Replace with explicit production origins before public deploy

## Headers (frontend nginx)

- [x] X-Frame-Options, X-Content-Type-Options, Referrer-Policy, X-XSS-Protection

## Secrets

- [x] `.env` gitignored; `.env.example` has placeholders only
- [x] Compose interpolates env vars – no hardcoded production credentials
- [ ] Move to Secrets Manager / SSM in AWS

## Data protection

- [x] Per-service databases limit blast radius
- [ ] Evidence authorization (when Evidence service is implemented)
- [ ] Mask PII in logs (verify log patterns do not print complaint bodies at INFO)

## Rate limiting / abuse

- [ ] Gateway rate limiting not configured – add Redis-backed limiter for public endpoints before public internet exposure

## Containers

- [x] Non-root user in JRE Dockerfiles
- [x] Healthchecks for orchestration restart behavior

## Audit

- [x] Audit service consumes events – ensure privileged actions emit audit records in application code paths
