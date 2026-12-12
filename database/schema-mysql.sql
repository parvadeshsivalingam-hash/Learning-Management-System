-- =====================================================================
-- CampusLearn LMS - MySQL 8.0 schema
-- Final Year B.Tech IT Project
--
-- The application creates this schema automatically through Hibernate
-- (spring.jpa.hibernate.ddl-auto=update). This script is provided for
-- documentation, manual database setup and review purposes.
--
-- Usage:
--   mysql -u root -p < database/schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS campus_lms
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE campus_lms;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS certificates;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS discussion_replies;
DROP TABLE IF EXISTS discussion_threads;
DROP TABLE IF EXISTS announcements;
DROP TABLE IF EXISTS submissions;
DROP TABLE IF EXISTS assignments;
DROP TABLE IF EXISTS quiz_answers;
DROP TABLE IF EXISTS quiz_attempts;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS quizzes;
DROP TABLE IF EXISTS lesson_progress;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS materials;
DROP TABLE IF EXISTS lessons;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Users (all roles share one table)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    full_name  VARCHAR(120) NOT NULL,
    email      VARCHAR(160) NOT NULL,
    password   VARCHAR(255) NOT NULL,            -- BCrypt hash
    role       VARCHAR(20)  NOT NULL,            -- ADMIN | INSTRUCTOR | STUDENT
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    bio        VARCHAR(500) NULL,
    created_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Courses
-- ---------------------------------------------------------------------
CREATE TABLE courses (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    title          VARCHAR(160)  NOT NULL,
    description    VARCHAR(4000) NOT NULL,
    category       VARCHAR(80)   NOT NULL,
    level          VARCHAR(30)   NOT NULL DEFAULT 'Beginner',
    thumbnail_url  VARCHAR(500)  NULL,
    duration_hours INT           NOT NULL DEFAULT 10,
    published      BOOLEAN       NOT NULL DEFAULT FALSE,
    instructor_id  BIGINT        NOT NULL,
    created_at     DATETIME(6)   NOT NULL,
    updated_at     DATETIME(6)   NULL,
    PRIMARY KEY (id),
    KEY idx_courses_published (published),
    KEY idx_courses_instructor (instructor_id),
    CONSTRAINT fk_courses_instructor FOREIGN KEY (instructor_id)
        REFERENCES users (id) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Lessons and downloadable materials
-- ---------------------------------------------------------------------
CREATE TABLE lessons (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    course_id   BIGINT       NOT NULL,
    title       VARCHAR(180) NOT NULL,
    content     LONGTEXT     NOT NULL,
    video_url   VARCHAR(500) NULL,
    order_index INT          NOT NULL,
    published   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_lessons_course (course_id, order_index),
    CONSTRAINT fk_lessons_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE materials (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    course_id        BIGINT       NOT NULL,
    file_name        VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(500) NOT NULL,
    content_type     VARCHAR(120) NULL,
    file_size        BIGINT       NOT NULL DEFAULT 0,
    uploaded_at      DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_materials_course (course_id),
    CONSTRAINT fk_materials_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Enrollments and lesson progress
-- ---------------------------------------------------------------------
CREATE TABLE enrollments (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    course_id    BIGINT      NOT NULL,
    student_id   BIGINT      NOT NULL,
    enrolled_at  DATETIME(6) NOT NULL,
    progress     INT         NOT NULL DEFAULT 0,   -- 0..100
    status       VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE | COMPLETED
    completed_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_enrollment_course_student (course_id, student_id),
    KEY idx_enrollments_student (student_id),
    CONSTRAINT fk_enrollments_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE lesson_progress (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    enrollment_id BIGINT      NOT NULL,
    lesson_id     BIGINT      NOT NULL,
    completed_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_progress_enrollment_lesson (enrollment_id, lesson_id),
    KEY idx_progress_lesson (lesson_id),
    CONSTRAINT fk_progress_enrollment FOREIGN KEY (enrollment_id)
        REFERENCES enrollments (id) ON DELETE CASCADE,
    CONSTRAINT fk_progress_lesson FOREIGN KEY (lesson_id)
        REFERENCES lessons (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Quizzes
-- ---------------------------------------------------------------------
CREATE TABLE quizzes (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    course_id        BIGINT       NOT NULL,
    title            VARCHAR(180) NOT NULL,
    description      LONGTEXT     NULL,
    duration_minutes INT          NOT NULL DEFAULT 15,
    published        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at       DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_quizzes_course (course_id),
    CONSTRAINT fk_quizzes_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE questions (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    quiz_id        BIGINT       NOT NULL,
    question_text  LONGTEXT     NOT NULL,
    option_a       VARCHAR(500) NOT NULL,
    option_b       VARCHAR(500) NOT NULL,
    option_c       VARCHAR(500) NOT NULL,
    option_d       VARCHAR(500) NOT NULL,
    correct_option CHAR(1)      NOT NULL DEFAULT 'A',
    marks          INT          NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    KEY idx_questions_quiz (quiz_id),
    CONSTRAINT fk_questions_quiz FOREIGN KEY (quiz_id)
        REFERENCES quizzes (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE quiz_attempts (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    quiz_id     BIGINT      NOT NULL,
    student_id  BIGINT      NOT NULL,
    started_at  DATETIME(6) NOT NULL,
    submitted_at DATETIME(6) NULL,
    score       INT         NOT NULL DEFAULT 0,
    total_marks INT         NOT NULL DEFAULT 0,
    status      VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS', -- IN_PROGRESS | SUBMITTED
    PRIMARY KEY (id),
    KEY idx_attempts_quiz_student (quiz_id, student_id),
    KEY idx_attempts_student (student_id),
    CONSTRAINT fk_attempts_quiz FOREIGN KEY (quiz_id)
        REFERENCES quizzes (id) ON DELETE CASCADE,
    CONSTRAINT fk_attempts_student FOREIGN KEY (student_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE quiz_answers (
    id              BIGINT   NOT NULL AUTO_INCREMENT,
    attempt_id      BIGINT   NOT NULL,
    question_id     BIGINT   NOT NULL,
    selected_option CHAR(1)  NULL,
    correct         BOOLEAN  NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    KEY idx_answers_attempt (attempt_id),
    KEY idx_answers_question (question_id),
    CONSTRAINT fk_answers_attempt FOREIGN KEY (attempt_id)
        REFERENCES quiz_attempts (id) ON DELETE CASCADE,
    CONSTRAINT fk_answers_question FOREIGN KEY (question_id)
        REFERENCES questions (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Assignments and submissions
-- ---------------------------------------------------------------------
CREATE TABLE assignments (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    course_id   BIGINT       NOT NULL,
    title       VARCHAR(180) NOT NULL,
    description LONGTEXT     NOT NULL,
    due_date    DATETIME(6)  NOT NULL,
    max_marks   INT          NOT NULL DEFAULT 100,
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_assignments_course (course_id),
    CONSTRAINT fk_assignments_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE submissions (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    assignment_id    BIGINT       NOT NULL,
    student_id       BIGINT       NOT NULL,
    file_name        VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(500) NOT NULL,
    content_type     VARCHAR(120) NULL,
    file_size        BIGINT       NOT NULL DEFAULT 0,
    submitted_at     DATETIME(6)  NOT NULL,
    marks            INT          NULL,
    feedback         LONGTEXT     NULL,
    graded_at        DATETIME(6)  NULL,
    graded_by        BIGINT       NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_submission_assignment_student (assignment_id, student_id),
    KEY idx_submissions_student (student_id),
    CONSTRAINT fk_submissions_assignment FOREIGN KEY (assignment_id)
        REFERENCES assignments (id) ON DELETE CASCADE,
    CONSTRAINT fk_submissions_student FOREIGN KEY (student_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_submissions_grader FOREIGN KEY (graded_by)
        REFERENCES users (id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Announcements and discussions
-- ---------------------------------------------------------------------
CREATE TABLE announcements (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    course_id  BIGINT       NOT NULL,
    author_id  BIGINT       NOT NULL,
    title      VARCHAR(180) NOT NULL,
    message    LONGTEXT     NOT NULL,
    created_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_announcements_course (course_id),
    CONSTRAINT fk_announcements_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_announcements_author FOREIGN KEY (author_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE discussion_threads (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    course_id  BIGINT       NOT NULL,
    author_id  BIGINT       NOT NULL,
    title      VARCHAR(200) NOT NULL,
    body       LONGTEXT     NOT NULL,
    created_at DATETIME(6)  NOT NULL,
    updated_at DATETIME(6)  NULL,
    PRIMARY KEY (id),
    KEY idx_threads_course (course_id),
    CONSTRAINT fk_threads_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_threads_author FOREIGN KEY (author_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE discussion_replies (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    thread_id  BIGINT      NOT NULL,
    author_id  BIGINT      NOT NULL,
    body       LONGTEXT    NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_replies_thread (thread_id),
    CONSTRAINT fk_replies_thread FOREIGN KEY (thread_id)
        REFERENCES discussion_threads (id) ON DELETE CASCADE,
    CONSTRAINT fk_replies_author FOREIGN KEY (author_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Notifications and certificates
-- ---------------------------------------------------------------------
CREATE TABLE notifications (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    message    VARCHAR(500) NOT NULL,
    link       VARCHAR(300) NULL,
    is_read    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_notifications_user (user_id, is_read),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE certificates (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    student_id         BIGINT       NOT NULL,
    course_id          BIGINT       NOT NULL,
    certificate_number VARCHAR(40)  NOT NULL,
    issued_at          DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_certificate_student_course (student_id, course_id),
    UNIQUE KEY uk_certificate_number (certificate_number),
    CONSTRAINT fk_certificates_student FOREIGN KEY (student_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_certificates_course FOREIGN KEY (course_id)
        REFERENCES courses (id) ON DELETE CASCADE
) ENGINE = InnoDB;
