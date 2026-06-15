# Architecture and request flow

```text
Browser / React :5173
        |
        | JWT + JSON
        v
FastAPI Gateway :8000
   |                         |
   | planning/CRUD           | knowledge/search
   v                         v
Spring Boot :8001            Node.js/Express :8002
   |                         |
   v                         v
PostgreSQL :5432             MongoDB :27017 / Atlas Vector Search
```

The gateway is the only frontend entry point. It forwards authentication and relational planning requests to Spring Boot, forwards course-knowledge requests to Node.js, and combines both services for `/api/course-discovery`.

Spring Boot owns authoritative academic rules and transactions. MongoDB owns flexible descriptive content, embedding vectors and search logs. The same signed JWT is validated independently by both services. Roles are `ADMIN`, `ADVISOR`, and `STUDENT`.

## Core plan state machine

```text
DRAFT -> SUBMITTED -> APPROVED
                  -> REJECTED -> DRAFT (advisor decision)
```

Only DRAFT plans can be edited. Students access only their own plans. Advisors and administrators can view and review all plans. Course and prerequisite mutations are administrator-only.
