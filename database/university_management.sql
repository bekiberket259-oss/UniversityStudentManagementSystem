-- =====================================================================
-- University Student Management System (UniManage)
-- PostgreSQL Database Schema
-- Run this script to create the entire database from scratch.
-- =====================================================================

-- Drop existing tables if they exist (comment out in production)
-- DROP TABLE IF EXISTS attendance, grades, enrollments, course_offerings,
--                     course_prerequisites, courses, semesters, academic_years,
--                     notifications, documents, password_history, audit_logs,
--                     students, departments, campuses, users CASCADE;

-- =====================================================================
-- 1. USERS (authentication & user accounts)
-- =====================================================================
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    role            VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'REGISTRAR', 'INSTRUCTOR', 'STUDENT')),
    failed_attempts INT          NOT NULL DEFAULT 0,
    account_locked  BOOLEAN      NOT NULL DEFAULT FALSE,
    totp_secret     VARCHAR(100),
    totp_enabled    BOOLEAN      NOT NULL DEFAULT FALSE,
    last_login      TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at      TIMESTAMP,
    deleted_by      BIGINT       REFERENCES users(id)
);

-- =====================================================================
-- 2. DEPARTMENTS
-- =====================================================================
CREATE TABLE departments (
    id                        BIGSERIAL PRIMARY KEY,
    code                      VARCHAR(20)  NOT NULL UNIQUE,
    name                      VARCHAR(100) NOT NULL,
    campus_id                 BIGINT,
    head_of_department_user_id BIGINT       REFERENCES users(id),
    created_at                TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted                   BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at                TIMESTAMP,
    deleted_by                BIGINT       REFERENCES users(id)
);

-- =====================================================================
-- 3. CAMPUSES
-- =====================================================================
CREATE TABLE campuses (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    address     VARCHAR(255),
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at  TIMESTAMP,
    deleted_by  BIGINT       REFERENCES users(id)
);

-- Add foreign key to departments after campuses table is created
ALTER TABLE departments ADD CONSTRAINT fk_department_campus
    FOREIGN KEY (campus_id) REFERENCES campuses(id);

-- =====================================================================
-- 4. ACADEMIC YEARS
-- =====================================================================
CREATE TABLE academic_years (
    id          BIGSERIAL PRIMARY KEY,
    year        VARCHAR(20)  NOT NULL UNIQUE,   -- e.g. "2025/26"
    start_date  DATE,
    end_date    DATE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 5. SEMESTERS
-- =====================================================================
CREATE TABLE semesters (
    id                    BIGSERIAL PRIMARY KEY,
    academic_year_id      BIGINT       NOT NULL REFERENCES academic_years(id),
    term_type             VARCHAR(20)  NOT NULL CHECK (term_type IN ('FALL', 'SPRING', 'SUMMER')),
    start_date            DATE         NOT NULL,
    end_date              DATE         NOT NULL,
    registration_deadline DATE,
    is_current            BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted               BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at            TIMESTAMP,
    deleted_by            BIGINT       REFERENCES users(id)
);

-- =====================================================================
-- 6. STUDENTS
-- =====================================================================
CREATE TABLE students (
    id                  BIGSERIAL PRIMARY KEY,
    registration_number VARCHAR(20)  NOT NULL UNIQUE,   -- e.g. "UR/2026/001"
    user_id             BIGINT       REFERENCES users(id),
    full_name           VARCHAR(100) NOT NULL,
    gender              VARCHAR(10),
    dob                 DATE,
    email               VARCHAR(100),
    phone               VARCHAR(20),
    department_id       BIGINT       REFERENCES departments(id),
    campus_id           BIGINT       REFERENCES campuses(id),
    program             VARCHAR(100),
    year                INT          CHECK (year BETWEEN 1 AND 6),
    gpa                 NUMERIC(4,2) DEFAULT 0,
    status              VARCHAR(20)  DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'GRADUATED', 'SUSPENDED')),
    photo_path          VARCHAR(255),
    version             INT          NOT NULL DEFAULT 0,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMP,
    deleted_by          BIGINT       REFERENCES users(id)
);

-- =====================================================================
-- 7. COURSES (catalog)
-- =====================================================================
CREATE TABLE courses (
    id                BIGSERIAL PRIMARY KEY,
    code              VARCHAR(20)    NOT NULL UNIQUE,
    title             VARCHAR(100)   NOT NULL,
    credits           NUMERIC(3,1)   NOT NULL CHECK (credits >= 0),
    department_id     BIGINT         REFERENCES departments(id),
    capacity          INT            DEFAULT 0,
    instructor_id     BIGINT         REFERENCES users(id),
    academic_term_id  BIGINT,
    active            BOOLEAN        NOT NULL DEFAULT TRUE,
    description       TEXT,
    syllabus_url      VARCHAR(500),
    version           INT            NOT NULL DEFAULT 0,
    created_at        TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted           BOOLEAN        NOT NULL DEFAULT FALSE,
    deleted_at        TIMESTAMP,
    deleted_by        BIGINT         REFERENCES users(id)
);

-- =====================================================================
-- 8. COURSE PREREQUISITES (many-to-many)
-- =====================================================================
CREATE TABLE course_prerequisites (
    course_id         BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    prereq_course_id  BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    PRIMARY KEY (course_id, prereq_course_id)
);

-- =====================================================================
-- 9. COURSE OFFERINGS
-- =====================================================================
CREATE TABLE course_offerings (
    id                   BIGSERIAL PRIMARY KEY,
    course_id            BIGINT        NOT NULL REFERENCES courses(id),
    semester_id          BIGINT        REFERENCES semesters(id),
    instructor_id        BIGINT        REFERENCES users(id),
    capacity             INT           NOT NULL CHECK (capacity >= 0),
    enrolled_count       INT           NOT NULL DEFAULT 0,
    withdrawal_deadline  TIMESTAMP,
    schedule             VARCHAR(100),                -- e.g., "Mon/Wed 10:00-11:30, Room B-204"
    waitlist_enabled     BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted              BOOLEAN       NOT NULL DEFAULT FALSE,
    deleted_at           TIMESTAMP,
    deleted_by           BIGINT        REFERENCES users(id)
);

-- =====================================================================
-- 10. ENROLLMENTS
-- =====================================================================
CREATE TABLE enrollments (
    id                  BIGSERIAL PRIMARY KEY,
    student_id          BIGINT        NOT NULL REFERENCES students(id),
    course_offering_id  BIGINT        NOT NULL REFERENCES course_offerings(id),
    enrollment_date     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status              VARCHAR(20)   NOT NULL DEFAULT 'ENROLLED'
                         CHECK (status IN ('ENROLLED', 'DROPPED', 'COMPLETED', 'WITHDRAWN', 'WAITLISTED')),
    grade_id            BIGINT,
    created_at          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             BOOLEAN       NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMP,
    deleted_by          BIGINT        REFERENCES users(id)
);

-- =====================================================================
-- 11. GRADES
-- =====================================================================
CREATE TABLE grades (
    id              BIGSERIAL PRIMARY KEY,
    enrollment_id   BIGINT        REFERENCES enrollments(id),
    letter_grade    VARCHAR(5),
    numeric_score   NUMERIC(5,2),
    grade_point     NUMERIC(3,1),
    submitted_by    BIGINT        REFERENCES users(id),
    submitted_at    TIMESTAMP,
    approved        BOOLEAN       NOT NULL DEFAULT FALSE,
    published       BOOLEAN       NOT NULL DEFAULT FALSE,
    remarks         VARCHAR(255),
    created_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         BOOLEAN       NOT NULL DEFAULT FALSE,
    deleted_at      TIMESTAMP,
    deleted_by      BIGINT        REFERENCES users(id)
);

-- Add foreign key from enrollments to grades (circular reference handled by adding after both tables exist)
ALTER TABLE enrollments ADD CONSTRAINT fk_enrollment_grade
    FOREIGN KEY (grade_id) REFERENCES grades(id) ON DELETE SET NULL;

-- =====================================================================
-- 12. ATTENDANCE
-- =====================================================================
CREATE TABLE attendance (
    id                  BIGSERIAL PRIMARY KEY,
    student_id          BIGINT        NOT NULL REFERENCES students(id),
    course_offering_id  BIGINT        NOT NULL REFERENCES course_offerings(id),
    date                DATE          NOT NULL,
    status              VARCHAR(20)   NOT NULL CHECK (status IN ('PRESENT', 'ABSENT', 'LATE', 'EXCUSED')),
    remarks             VARCHAR(255),
    created_at          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             BOOLEAN       NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMP,
    deleted_by          BIGINT        REFERENCES users(id)
);

-- =====================================================================
-- 13. NOTIFICATIONS
-- =====================================================================
CREATE TABLE notifications (
    id                BIGSERIAL PRIMARY KEY,
    recipient_id      BIGINT        NOT NULL REFERENCES users(id),
    sender_name       VARCHAR(100),
    title             VARCHAR(100),
    message_preview   VARCHAR(150),
    full_message      TEXT,
    is_read           BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at           TIMESTAMP,
    deleted           BOOLEAN       NOT NULL DEFAULT FALSE
);

-- =====================================================================
-- 14. DOCUMENTS
-- =====================================================================
CREATE TABLE documents (
    id                  BIGSERIAL PRIMARY KEY,
    file_name           VARCHAR(255) NOT NULL,
    description         TEXT,
    file_size           BIGINT       NOT NULL,
    stored_file_name    VARCHAR(255) NOT NULL,
    mime_type           VARCHAR(100) NOT NULL,
    student_id          BIGINT       REFERENCES students(id),
    uploaded_by         VARCHAR(100) NOT NULL,
    upload_date         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMP,
    deleted_by          BIGINT       REFERENCES users(id)
);

-- =====================================================================
-- 15. PASSWORD HISTORY (optional – for password reuse prevention)
-- =====================================================================
CREATE TABLE password_history (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT        NOT NULL REFERENCES users(id),
    password_hash   VARCHAR(255)  NOT NULL,
    created_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 16. AUDIT LOGS (generic)
-- =====================================================================
CREATE TABLE audit_logs (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT,
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id   BIGINT,
    old_value   TEXT,
    new_value   TEXT,
    ip_address  VARCHAR(45),
    timestamp   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- INDEXES for performance
-- =====================================================================
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_students_reg_number ON students(registration_number);
CREATE INDEX idx_students_user_id ON students(user_id);
CREATE INDEX idx_courses_code ON courses(code);
CREATE INDEX idx_enrollments_student ON enrollments(student_id);
CREATE INDEX idx_enrollments_offering ON enrollments(course_offering_id);
CREATE INDEX idx_attendance_student_offering ON attendance(student_id, course_offering_id);
CREATE INDEX idx_notifications_recipient ON notifications(recipient_id, is_read);
CREATE INDEX idx_audit_logs_user ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs(timestamp);

-- =====================================================================
-- SAMPLE DATA (optional – remove or adjust for production)
-- =====================================================================
-- Insert a default admin user (password: "admin123" – BCrypt hashed)
-- INSERT INTO users (username, password_hash, email, role) VALUES
-- ('admin', '$2a$12$...', 'admin@university.edu', 'ADMIN');
-- (Generate a real BCrypt hash in your application)

-- =====================================================================
-- End of Schema
-- =====================================================================
COMMENT ON DATABASE university_management IS 'University Student Management System (UniManage) – Full Schema';
