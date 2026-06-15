# Demo & Viva Presentation Script

Follow this structured flow for a comprehensive demonstration of the Academic Course Planning System.

---

## Part 1: Administrative Setup (1.5 Minutes)

1.  **Sign in as Administrator**:
    *   **Email**: `admin@acp.edu`
    *   **Password**: `Admin@123`
2.  **View Admin Dashboard**:
    *   Explain total courses, student count, plan statuses, and semantic search metrics (MongoDB).
3.  **Manage Users**:
    *   Navigate to **User Directory**.
    *   Show student profiles list and user account list.
    *   Create a new advisor account.
4.  **Register a New Course**:
    *   Go to **Course Catalog** and select **Add Course**.
    *   Add `CS330` with credits, level, category, and ODD/EVEN/BOTH semester offerings.
5.  **Configure MongoDB Knowledge**:
    *   Go to **Course Knowledge** and register `CS330` details (embedding vector generated automatically).

---

## Part 2: Student Semester Planning & Validation (2.5 Minutes)

1.  **Sign in as Student**:
    *   **Email**: `student@acp.edu`
    *   **Password**: `Student@123`
2.  **Create Roadmap**:
    *   Open **Semester Planner** and select **+ New Plan**.
3.  **Trigger Validation Rules**:
    *   **Prerequisite Imbalance**: Add `CS201 Data Structures` into Semester 1, and `CS101 Programming` into Semester 2. Click **Validate**. Note the prerequisite validation failure.
    *   **Credit Cap Failure**: Add too many high-credit courses into Semester 2. Notice that the UI/backend blocks adding courses beyond 24 credits.
    *   **Semester offering mismatch**: Add an EVEN-only course in Semester 3. Verify that the validation lists a semester mismatch issue.
4.  **Resolve Issues**:
    *   Arrange the courses correctly so that prerequisites precede targets and credit limits are respected.
    *   Click **Submit** to forward the roadmap to the academic advisor.

---

## Part 3: Advisor Review Workflow (1.5 Minutes)

1.  **Sign in as Advisor**:
    *   **Email**: `advisor@acp.edu`
    *   **Password**: `Advisor@123`
2.  **Inspect Submissions**:
    *   Navigate to **Plan Reviews**. Filter by **Pending Review**.
3.  **Audit Validation Summary**:
    *   Click **Open Full Plan** to check the detailed validation report (credits, prerequisite ordering).
4.  **Approve/Reject Plan**:
    *   Click **Approve** or **Request Revision**.
    *   Add advisor comments (remarks saved in PostgreSQL `advisor_reviews` table).

---

## Part 4: Semantic Course Discovery (1 Minute)

1.  **Search Course**:
    *   Go to **Semantic Discovery** page.
    *   Type `"Courses useful for AI development"` or `"Beginner coding subjects"`.
    *   Notice search ranks courses conceptually without requiring exact keyword matches.
2.  **Verify Search Logs**:
    *   Sign in as Admin/Advisor, view search query history logs containing response times and modes.
