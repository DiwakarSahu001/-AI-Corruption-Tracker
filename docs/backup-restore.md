# Database Backup & Restore

Named Docker volumes persist data across container restarts. For disaster recovery:

## Backup (example – auth DB)

```bash
docker exec ct-postgres-auth pg_dump -U postgres corruption_auth | gzip > backup_auth_$(date +%Y%m%d).sql.gz
```

Repeat for: `corruption_user`, `corruption_complaint`, `corruption_notification`, `corruption_audit`, `corruption_embedding`, `corruption_rag`, `corruption_duplicate`, `corruption_analytics`.

## Restore

```bash
gunzip -c backup_auth_YYYYMMDD.sql.gz | docker exec -i ct-postgres-auth psql -U postgres -d corruption_auth
```

## Redis

AOF enabled (`appendonly yes`). Volume: `redis_data`.

```bash
docker exec ct-redis redis-cli BGSAVE
docker cp ct-redis:/data/dump.rdb ./redis-dump.rdb
```

## Application-level

- Prefer RDS automated backups + PITR in AWS.
- Test restore quarterly.
- Do not delete volumes (`docker compose down -v`) unless intentionally wiping data.
