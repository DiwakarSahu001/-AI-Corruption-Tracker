# Architecture – Phase 10

```mermaid
flowchart LR
    UserService --> Redis[(Redis)]
    ComplaintService --> Redis
    Auth -->|Feign + CB| UserService
    Notification -->|Feign + CB| UserService
```
