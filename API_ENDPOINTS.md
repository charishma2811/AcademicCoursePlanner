# API Endpoints Documentation

All requests route through the FastAPI Gateway on `http://localhost:8000`.

---

## 1. Authentication Service (`/api/auth`)

### Sign Up
*   **Method**: `POST`
*   **Path**: `/api/auth/signup`
*   **Access**: Public (registers `STUDENT`)
*   **Request Body**:
    ```json
    {
      "fullName": "Student Name",
      "email": "student@acp.edu",
      "password": "Password123",
      "registrationNumber": "REG001",
      "program": "B.Tech CSE",
      "currentSemester": 1
    }
    ```

### Sign In
*   **Method**: `POST`
*   **Path**: `/api/auth/signin`
*   **Access**: Public
*   **Request Body**:
    ```json
    {
      "email": "student@acp.edu",
      "password": "Student@123"
    }
    ```
*   **Response**: Returns session JWT token and user profile.

---

## 2. Course & Planning Services (`/api/courses`, `/api/plans`, `/api/students`)

### Course Catalog
*   **Method**: `GET`
*   **Path**: `/api/courses`
*   **Access**: Authenticated

### Course Creation
*   **Method**: `POST`
*   **Path**: `/api/courses`
*   **Access**: `ADMIN`

### List Plans
*   **Method**: `GET`
*   **Path**: `/api/plans`
*   **Access**: Authenticated (Students only see their own plans; Staff sees all)

### Plan Validation
*   **Method**: `GET`
*   **Path**: `/api/plans/{id}/validate`
*   **Access**: Student (Owner) / Staff

### Plan Review
*   **Method**: `POST`
*   **Path**: `/api/plans/{id}/review`
*   **Access**: `ADVISOR` / `ADMIN`
*   **Request Body**:
    ```json
    {
      "decision": "APPROVED",
      "comments": "Prerequisites and credits verified."
    }
    ```

---

## 3. Semantic Search & Discovery (`/api/course-discovery`, `/api/knowledge`)

### Combined Search
*   **Method**: `GET`
*   **Path**: `/api/course-discovery`
*   **Access**: Authenticated
*   **Query Params**: `q` (search term), `limit` (max records)
*   **Description**: Queries PostgreSQL and MongoDB in parallel and aggregates the results.

### Manage MongoDB Knowledge
*   **Method**: `POST` | `PUT` | `DELETE`
*   **Path**: `/api/knowledge`
*   **Access**: `ADMIN` / `ADVISOR`

### Vector Search Count & Logs
*   **Method**: `GET`
*   **Path**: `/api/knowledge/stats`
*   **Access**: `ADMIN` / `ADVISOR`
