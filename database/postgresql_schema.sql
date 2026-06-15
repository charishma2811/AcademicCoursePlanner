CREATE TABLE IF NOT EXISTS users (
  id BIGSERIAL PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','ADVISOR','STUDENT')),
  active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS students (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
  registration_number VARCHAR(40) NOT NULL UNIQUE,
  program VARCHAR(120) NOT NULL,
  current_semester INTEGER NOT NULL CHECK (current_semester BETWEEN 1 AND 12),
  max_credits_per_semester INTEGER NOT NULL DEFAULT 24 CHECK (max_credits_per_semester BETWEEN 12 AND 30),
  minimum_credits_per_semester INTEGER NOT NULL DEFAULT 12 CHECK (minimum_credits_per_semester >= 0)
);

CREATE TABLE IF NOT EXISTS courses (
  id BIGSERIAL PRIMARY KEY,
  code VARCHAR(30) NOT NULL UNIQUE,
  title VARCHAR(180) NOT NULL,
  description TEXT,
  credits INTEGER NOT NULL CHECK (credits BETWEEN 1 AND 8),
  category VARCHAR(80) NOT NULL,
  level INTEGER NOT NULL CHECK (level BETWEEN 100 AND 900),
  offered_semesters VARCHAR(40) NOT NULL CHECK (offered_semesters IN ('ODD','EVEN','BOTH')),
  department VARCHAR(120) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS prerequisites (
  id BIGSERIAL PRIMARY KEY,
  course_id BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
  prerequisite_course_id BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
  minimum_grade VARCHAR(5) NOT NULL DEFAULT 'C',
  CONSTRAINT uk_course_prerequisite UNIQUE(course_id, prerequisite_course_id),
  CONSTRAINT chk_not_self_prerequisite CHECK(course_id <> prerequisite_course_id)
);

CREATE TABLE IF NOT EXISTS enrollments (
  id BIGSERIAL PRIMARY KEY,
  student_id BIGINT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
  course_id BIGINT NOT NULL REFERENCES courses(id),
  grade VARCHAR(5) NOT NULL,
  completed_on DATE NOT NULL,
  CONSTRAINT uk_completed_student_course UNIQUE(student_id, course_id)
);

CREATE TABLE IF NOT EXISTS academic_plans (
  id BIGSERIAL PRIMARY KEY,
  student_id BIGINT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
  title VARCHAR(160) NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'DRAFT' CHECK(status IN ('DRAFT','SUBMITTED','APPROVED','REJECTED')),
  advisor_comments TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS semester_plan_items (
  id BIGSERIAL PRIMARY KEY,
  plan_id BIGINT NOT NULL REFERENCES academic_plans(id) ON DELETE CASCADE,
  course_id BIGINT NOT NULL REFERENCES courses(id),
  semester_number INTEGER NOT NULL CHECK(semester_number BETWEEN 1 AND 12),
  status VARCHAR(30) NOT NULL DEFAULT 'PLANNED',
  CONSTRAINT uk_plan_course UNIQUE(plan_id, course_id)
);

CREATE TABLE IF NOT EXISTS advisor_reviews (
  id BIGSERIAL PRIMARY KEY,
  plan_id BIGINT NOT NULL REFERENCES academic_plans(id) ON DELETE CASCADE,
  advisor_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  decision VARCHAR(30) NOT NULL,
  remarks TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_courses_title ON courses(LOWER(title));
CREATE INDEX IF NOT EXISTS idx_courses_category ON courses(category);
CREATE INDEX IF NOT EXISTS idx_plan_student_status ON academic_plans(student_id, status);
CREATE INDEX IF NOT EXISTS idx_plan_items_semester ON semester_plan_items(plan_id, semester_number);
CREATE INDEX IF NOT EXISTS idx_prerequisite_course ON prerequisites(course_id);
