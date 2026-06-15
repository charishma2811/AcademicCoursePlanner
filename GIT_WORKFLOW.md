# Git collaboration workflow

Use short-lived branches and pull requests instead of committing directly to `main`.

```bash
git checkout -b feature/semester-validation
git add .
git commit -m "feat(plans): validate prerequisites and credit limits"
git push -u origin feature/semester-validation
```

Recommended ownership:

| Member | Area |
|---|---|
| Member 1 | React UI and UX |
| Member 2 | FastAPI gateway and integration |
| Member 3 | Spring Boot security, CRUD and PostgreSQL |
| Member 4 | Node.js, MongoDB and semantic search |

Commit prefixes: `feat`, `fix`, `test`, `docs`, `refactor`, `chore`. Every pull request should identify its rubric area, include validation evidence, and receive at least one review. Never commit `.env`, database passwords, JWT secrets, `node_modules`, `target`, `dist`, or virtual environments.
