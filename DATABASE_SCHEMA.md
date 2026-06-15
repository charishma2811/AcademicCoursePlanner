# Database Schema Documentation

This document describes the structure of both databases utilized by the Academic Course Planning System.

---

## 1. PostgreSQL Schema (Relational Source of Truth)

```mermaid
erDiagram
    users ||--|| students : has
    students ||--o{ enrollments : completes
    students ||--o{ academic_plans : creates
    courses ||--o{ enrollments : recorded_in
    courses ||--o{ semester_plan_items : contains
    courses ||--o{ prerequisites : has_prereq
    academic_plans ||--o{ semester_plan_items : details
    academic_plans ||--o{ advisor_reviews : receives
    users ||--o{ advisor_reviews : reviews
```

### Tables

#### `users`
*   `id` (BIGSERIAL, Primary Key)
*   `full_name` (VARCHAR)
*   `email` (VARCHAR, Unique)
*   `password` (VARCHAR, hashed via BCrypt)
*   `role` (VARCHAR: `ADMIN`, `ADVISOR`, `STUDENT`)
*   `active` (BOOLEAN)

#### `students`
*   `id` (BIGSERIAL, Primary Key)
*   `user_id` (BIGINT, Foreign Key to `users(id)`)
*   `registration_number` (VARCHAR, Unique)
*   `program` (VARCHAR)
*   `current_semester` (INTEGER)
*   `max_credits_per_semester` (INTEGER)
*   `minimum_credits_per_semester` (INTEGER)

#### `enrollments`
*   `id` (BIGSERIAL, Primary Key)
*   `student_id` (BIGINT, Foreign Key to `students(id)`)
*   `course_id` (BIGINT, Foreign Key to `courses(id)`)
*   `grade` (VARCHAR)
*   `completed_on` (DATE)

#### `semester_plan_items`
*   `id` (BIGSERIAL, Primary Key)
*   `plan_id` (BIGINT, Foreign Key to `academic_plans(id)`)
*   `course_id` (BIGINT, Foreign Key to `courses(id)`)
*   `semester_number` (INTEGER)
*   `status` (VARCHAR: `PLANNED`)

#### `advisor_reviews`
*   `id` (BIGSERIAL, Primary Key)
*   `plan_id` (BIGINT, Foreign Key to `academic_plans(id)`)
*   `advisor_id` (BIGINT, Foreign Key to `users(id)`)
*   `decision` (VARCHAR)
*   `remarks` (TEXT)
*   `created_at` (TIMESTAMPTZ)

---

## 2. MongoDB Collections (Flexible Descriptive Knowledge & Logs)

### `course_content`
Stores rich semantic descriptions of courses:
```json
{
  "_id": "ObjectId",
  "courseCode": "CS310",
  "title": "Artificial Intelligence",
  "summary": "Concepts of heuristics, agents, search algorithms...",
  "topics": ["Search Trees", "Constraint Satisfaction", "MDPs"],
  "keywords": ["AI", "Heuristics", "Alpha-Beta"],
  "difficulty": "ADVANCED",
  "department": "Computer Science",
  "embedding": [0.12, -0.04, 0.81, "... 64 floats"],
  "active": true
}
```

### `course_embeddings`
Holds vector representation map for fast index lookup:
*   `courseCode` (String, Unique)
*   `embedding` (64-dimensional float vector)

### `search_logs`
Tracks query performance and usage history:
*   `query` (String)
*   `userEmail` (String)
*   `resultsCount` (Number)
*   `mode` (String: `MONGODB_ATLAS_VECTOR_SEARCH` or `LOCAL_COSINE_FALLBACK`)
*   `topCourseCodes` (Array of Strings)
*   `latencyMs` (Number)
