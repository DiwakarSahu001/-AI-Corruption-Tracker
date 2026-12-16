# AWS Deployment Architecture – Corruption Tracker

## Recommended target (cost-conscious)

```
Internet
   │
   ▼
Route 53 (optional) ──▶ ACM (HTTPS)
   │
   ▼
Application Load Balancer (public subnets)
   │
   ├─▶ Target: Frontend (S3 + CloudFront)  OR  ECS service (nginx)
   │
   └─▶ Target: API Gateway service (ECS Fargate / EC2)
            │
            ▼
     Private subnets
            │
   ┌────────┼────────┬──────────┬─────────┐
   ▼        ▼        ▼          ▼         ▼
  ECS     RDS      ElastiCache  MSK     S3
 services Postgres  Redis      Kafka   Evidence
 (tasks)  (Multi-AZ optional)  (or self-managed Kafka on EC2)
```

## Service mapping

| Component | AWS choice | Notes |
|-----------|------------|-------|
| Frontend | S3 + CloudFront **or** ECS | Static build preferred |
| API Gateway + microservices | ECS Fargate (1 task family per service) or single EC2 host for demos | Prefer Fargate for isolation |
| Relational DB | Amazon RDS PostgreSQL | One RDS instance with multiple DBs **or** separate instances matching compose |
| Redis | ElastiCache Redis | Session / rate-limit store |
| Kafka | Amazon MSK **or** single EC2 Kafka for lab | MSK has higher cost |
| Evidence files | S3 bucket (private) | IAM role for evidence service when implemented |
| Secrets | AWS Secrets Manager / SSM Parameter Store | JWT, DB passwords, Gemini key |
| Logs / metrics | CloudWatch Logs + Container Insights | Ship actuator + app logs |
| Images | Amazon ECR | CI pushes tags |

## Networking

- VPC with public + private subnets across 2 AZs.
- Security groups: ALB → Gateway:8080; Gateway → services; services → RDS/Redis/Kafka only.
- No public IPs on data stores.

## IAM

- Task roles: least privilege (S3 prefix, Secrets Manager get, CloudWatch put).
- No long-lived access keys in containers.

## CI/CD deploy sketch

1. GitHub Actions builds JARs + Docker images.
2. Push to ECR.
3. `aws ecs update-service --force-new-deployment` (or Terraform/CDK apply).

## Cost note

For student/demo budgets: single EC2 (`t3.large`+) running Docker Compose behind an ALB is acceptable. Migrate to ECS/RDS when traffic or reliability requirements grow.

## Status

Architecture documented only. **No live AWS resources were provisioned in Phase 18.**
