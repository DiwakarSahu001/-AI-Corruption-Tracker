# Phase 10 – Redis Caching + Resilience4j

## Redis
- Container: `redis` (port 6379)
- Used by: User Service, Complaint Service (and optionally others)
- Serializer: JSON (no Java native serialization)
- Cache names:
  - `userProfiles` – TTL 10 minutes
  - `complaints` – TTL 5 minutes

## Caching Rules
- `@Cacheable` on profile/complaint read by ID
- `@CacheEvict` on update / status change / assign
- No caching of passwords, JWT, or refresh tokens

## Resilience4j
- Circuit Breaker + Retry + TimeLimiter on service-to-service calls
- Instances: `userService`, `complaintService`
- Failure rate threshold: 50%, wait in open state: 10s
- Retry: max 3 attempts

## Config
Environment variables:
- `REDIS_HOST` (default localhost / redis in Docker)
- `REDIS_PORT` (6379)
- `REDIS_PASSWORD` (optional)

## Consistency Note
Cache is eventually consistent with TTL + explicit eviction on writes.
If Redis is down, services still work (cache miss → DB).
