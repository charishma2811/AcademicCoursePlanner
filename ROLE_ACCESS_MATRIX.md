# Role Access Matrix

This document details the permission hierarchy and endpoint access policies across the Academic Course Planning System.

| Feature / Operation | STUDENT | ADVISOR | ADMIN | Scope & Logic |
|---|:---:|:---:|:---:|---|
| **Register Account** | ✓ | ✗ | ✗ | Public registration enforces a `STUDENT` role assignment. |
| **View Dashboard** | ✓ | ✓ | ✓ | Customized dashboard view containing role-specific metrics. |
| **Search & Explore Courses** | ✓ | ✓ | ✓ | Read-only access to database catalog. |
| **Semantic Discovery** | ✓ | ✓ | ✓ | Vector search query mapping matching concepts. |
| **Create Academic Plan** | ✓ | ✗ | ✗ | Student can customize roadmap semesters. |
| **Modify Plan Items** | ✓ | ✗ | ✗ | Only editable on owned plans in `DRAFT` status. |
| **Submit Plan for Review** | ✓ | ✗ | ✗ | Validates credits and prerequisite order before submission. |
| **Review Student Plans** | ✗ | ✓ | ✓ | Approve or reject submitted roadmaps with comments. |
| **Manage Course Catalog** | ✗ | ✗ | ✓ | Add, edit, or archive courses and prerequisite rules. |
| **Manage Users & Roles** | ✗ | ✗ | ✓ | Create administrative or advisor users, activate/suspend roles. |
| **Manage MongoDB Knowledge** | ✗ | ✓ | ✓ | Manage vectors and summaries used for semantic searches. |
| **View Search Query Logs** | ✗ | ✓ | ✓ | Inspect logs containing latencies and result counts. |

## Execution Enforcement

1. **FastAPI Gateway**: Enforces routing and proxies tokens directly.
2. **Spring Boot (Method Security)**: Uses `@PreAuthorize` rules (e.g. `hasRole('ADMIN')`) for relational mutations and user setup.
3. **Spring Boot (Service Checks)**: Compares the principal's email against the database records to ensure students can only view or modify plans belonging to them.
4. **Node.js (Role Middleware)**: Custom Express authorization checks roles before mutating MongoDB knowledge documents.
