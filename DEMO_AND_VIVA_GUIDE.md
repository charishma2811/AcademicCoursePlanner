# Demo and Viva Guide

## Suggested 6-minute demonstration

1. **Architecture (45 sec):** Show `ARCHITECTURE.md` and explain React → FastAPI → Spring/Node → PostgreSQL/MongoDB.
2. **Security (45 sec):** Sign in as student, advisor and administrator. Explain shared JWT, BCrypt and role checks.
3. **Planning workflow (2 min):** Open catalog, create a plan, add courses across semesters, trigger a prerequisite/offering error, then correct it.
4. **Summary and review (1 min):** Show credit distribution and validation report, submit the plan, then approve it as advisor.
5. **Semantic discovery (1 min):** Search “Beginner level programming subjects” and explain vectors, cosine similarity and Atlas `$vectorSearch`.
6. **Engineering evidence (30 sec):** Show Docker Compose, SQL constraints, Mongo indexes, Postman, CI and Git workflow.

## Common viva questions

**Why use both PostgreSQL and MongoDB?**  
PostgreSQL stores strongly related, transactional academic data. MongoDB stores flexible descriptive course content, vectors and search logs.

**Why is validation in Spring Boot?**  
Spring owns the authoritative academic transaction. Keeping rules there prevents clients or other services from bypassing prerequisites and credit limits.

**What does the API gateway do?**  
It provides one public API, forwards JWTs, routes requests, adds tracing and timeouts, aggregates health, and merges relational and semantic course discovery.

**How does RBAC work?**  
JWT claims contain `ADMIN`, `ADVISOR` or `STUDENT`. Spring method security and Node middleware independently enforce permissions. Ownership checks additionally restrict students to their own plans.

**How is semantic search different from keyword search?**  
Course meaning is encoded into 64-dimensional vectors. The query vector is compared with stored vectors, so conceptually related descriptions can rank even when exact wording differs.

**Why is there a local fallback?**  
Atlas Vector Search is a managed MongoDB Atlas capability. Local MongoDB still stores vectors; the Node service computes cosine scores locally for classroom development without changing the API.
