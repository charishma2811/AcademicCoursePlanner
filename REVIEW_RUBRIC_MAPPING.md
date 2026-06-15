# Review rubric mapping

## Review 1

| Rubric | Evidence | Marks coverage |
|---|---|---|
| Frontend UI Design & Functionality | Responsive React dashboard, catalog, eight-semester planner, validation summary, semantic search, prerequisites, completions, admin/advisor views | 10/10 target |
| API Gateway (FastAPI) | Central routing, OpenAPI docs, CORS, JWT forwarding, trace IDs, response timing, timeout/error handling, concurrent combined discovery, aggregated health | 10/10 target |
| Spring Boot Security | BCrypt, JWT generation/validation, stateless filter chain, public STUDENT-only signup, ADMIN/ADVISOR/STUDENT RBAC, ownership checks | 10/10 target |
| Spring CRUD & Business Logic | Courses, prerequisites, students, completed courses, plans, plan items, state transitions, credit limits, prerequisite and offering validation | 10/10 target |
| PostgreSQL Design | Normalized schema, PK/FK/UNIQUE/CHECK constraints, indexes, transactional JPA services, explicit SQL script | 10/10 target |
| Integration | React → Gateway → Spring → PostgreSQL and shared JWT flow; health endpoints and Docker Compose | 10/10 target |
| Git Practices | `.gitignore`, CI, PR template, branch/commit workflow and ownership guide | 10/10 target |

## Review 2

| Rubric | Evidence | Marks coverage |
|---|---|---|
| Frontend UI Design & Functionality | Role-aware complete interface including MongoDB knowledge CRUD, user directories, and advisor review filters | 10/10 target |
| API Gateway | Routing to both backends (Spring Boot on `8080` and Node.js on `8002`) plus combined semantic/relational discovery | 10/10 target |
| Spring Backend | JWT, RBAC, PostgreSQL CRUD, validation, submission, advisor reviews database persistence | 10/10 target |
| Node.js Backend | Express CRUD for `course_content` and embeddings sync in `course_embeddings`, JWT/RBAC, validation, rate limiting, logs, and semantic search API | 10/10 target |
| PostgreSQL + MongoDB | Relational academic source of truth plus flexible course content, embeddings, and search logs | 10/10 target |
| Full Integration | Frontend → FastAPI → Spring/Node → PostgreSQL/MongoDB through one API base URL | 10/10 target |
| Git Practices | CI jobs for all four codebases, pull-request template and documented workflow | 10/10 target |

## Problem statement traceability

- **Explore available courses**: Catalog and keyword search.
- **Semester-wise planning**: Plans and plan items grouped across eight semesters.
- **Academic validation**: Duplicate protection, maximum/minimum credits, offering parity, and prerequisite ordering/completion.
- **Summary view**: Semester credit bars, validation issues, total credits, and status.
- **Meaning/context discovery**: 64-dimensional embeddings, Atlas `$vectorSearch`, local cosine fallback, and search logs.
- **User Management**: Admin control center to register advisors/admins, modify user status, and view analytics.
