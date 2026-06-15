# Academic Course Planning System

**PS-01: Academic Course Planning System**  
**Course:** 25CS1302E — Database Systems Engineering and Distributed Backend Development

This is a complete role-based distributed full-stack project rebuilt for academic course planning. It covers both Review 1 and Review 2 rubrics.

---

## Capabilities

- Explore, search, filter and administer courses.
- Build multiple semester-wise academic roadmaps.
- Add, move and remove planned courses.
- Validate credit limits, prerequisite order, completed courses and ODD/EVEN offerings.
- Submit plans and receive advisor approval/rejection comments.
- View total credits, semester summaries and detailed validation issues.
- Search courses by meaning and context through MongoDB embeddings/vector search.
- Manage flexible MongoDB course knowledge and inspect search logs.
- Secure all services using one JWT with ADMIN, ADVISOR and STUDENT RBAC.
- Admin directory to manage users, update roles, edit courses, and view database analytics.

---

## Architecture

```text
React + Vite :5173
       |
FastAPI Gateway :8000
   |                     |
Spring Boot :8080        Node.js/Express :8002
   |                     |
PostgreSQL :5432         MongoDB :27017 / Atlas Vector Search
```

| Folder | Responsibility |
|---|---|
| `Course_Planning_Frontend` | Responsive role-aware React interface |
| `Course_Planning_Gateway` | Central FastAPI routing and combined discovery |
| `Course_Planning_Core` | Spring Boot JWT/RBAC, CRUD, validation and PostgreSQL |
| `Course_Discovery_Service` | Node.js CRUD, embeddings, semantic ranking and MongoDB |
| `database` | Explicit PostgreSQL schema and MongoDB indexes/vector guidance |
| `postman` | Importable API collection |
| `.github` | CI and pull-request quality gates |

---

## Fastest start: Docker Desktop

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Open:
- Frontend: `http://localhost:5173`
- FastAPI Swagger: `http://localhost:8000/docs`
- Spring Swagger: `http://localhost:8080/swagger-ui.html`
- Gateway health: `http://localhost:8000/api/health`

---

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Administrator | `admin@acp.edu` | `Admin@123` |
| Academic Advisor | `advisor@acp.edu` | `Advisor@123` |
| Student | `student@acp.edu` | `Student@123` |

---

## Local startup

Create PostgreSQL database `academic_course_planner` and run MongoDB on port 27017.

### Spring Boot
```powershell
cd Course_Planning_Core
$env:DB_URL='jdbc:postgresql://localhost:5432/academic_course_planner'
$env:DB_USERNAME='postgres'
$env:DB_PASSWORD='postgres'
$env:JWT_SECRET='replace-with-a-long-random-secret'
.\mvnw.cmd spring-boot:run
```

### Node.js/MongoDB
```powershell
cd Course_Discovery_Service
Copy-Item .env.example .env
npm install
npm run dev
```

### FastAPI
```powershell
cd Course_Planning_Gateway
python -m venv venv
.\venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.example .env
uvicorn main:app --reload --port 8000
```

### React
```powershell
cd Course_Planning_Frontend
Copy-Item .env.example .env
npm install
npm run dev
```

---

## Quality commands

```bash
cd Course_Planning_Frontend && npm ci && npm run lint && npm run build
cd ../Course_Discovery_Service && npm ci && npm run check && npm test
cd ../Course_Planning_Gateway && python -m py_compile main.py && pytest
cd ../Course_Planning_Core && ./mvnw test
```

See the following docs for reference:
*   [ROLE_ACCESS_MATRIX.md](file:///d:/DBSEDBD/AcademicCoursePlanner/ROLE_ACCESS_MATRIX.md)
*   [API_ENDPOINTS.md](file:///d:/DBSEDBD/AcademicCoursePlanner/API_ENDPOINTS.md)
*   [DATABASE_SCHEMA.md](file:///d:/DBSEDBD/AcademicCoursePlanner/DATABASE_SCHEMA.md)
*   [DEMO_SCRIPT.md](file:///d:/DBSEDBD/AcademicCoursePlanner/DEMO_SCRIPT.md)
*   [TROUBLESHOOTING.md](file:///d:/DBSEDBD/AcademicCoursePlanner/TROUBLESHOOTING.md)
