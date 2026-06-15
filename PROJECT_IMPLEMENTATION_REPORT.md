# Academic Course Planning System — Implementation Report

## Problem statement

PS-01 requires students to explore courses, plan multiple semesters, validate academic constraints, view a plan summary, and discover courses semantically. This implementation uses a distributed full-stack architecture rather than a single monolith so that every Review 1 and Review 2 technology is demonstrated independently and integrated through one gateway.

## Academic rules implemented

1. Course codes are unique and archived instead of physically deleted.
2. A course cannot be added twice to the same plan.
3. Each student has configurable minimum and maximum semester credits.
4. ODD/EVEN/BOTH course offering rules are checked against semester number.
5. Every prerequisite must be completed or placed in an earlier planned semester.
6. Only DRAFT plans are editable.
7. A plan with blocking issues cannot be submitted.
8. Advisors and administrators may approve or reject submitted plans.
9. Students may read and mutate only their own plans/completion records.
10. Public signup always produces a STUDENT role.

## Semantic-search implementation

The Node service converts course code, title, summary, topics, keywords, difficulty and department into a normalized 64-dimensional deterministic embedding. In MongoDB Atlas mode, `$vectorSearch` with cosine similarity is used. Local Docker MongoDB does not provide Atlas Search, so the service automatically calculates cosine similarity over stored MongoDB vectors as a development fallback. Both modes log the query, user, result count, mode, top course codes and latency.

## Demo scenarios

- Search “Courses related to Artificial Intelligence” and receive AI, ML and DSA based on meaning.
- Add `CS310 Artificial Intelligence` before `CS201 Data Structures and Algorithms`; validation reports the missing earlier prerequisite.
- Put an EVEN-only course in Semester 3; validation reports an offering mismatch.
- Exceed 24 credits; the planner blocks the addition.
- Submit a valid plan as student, sign in as advisor and approve it.
- Sign in as administrator to create a course, prerequisite and MongoDB knowledge record.
