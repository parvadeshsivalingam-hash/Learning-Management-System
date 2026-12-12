# Project Report Outline and Support Material

## CampusLearn LMS — Final Year B.Tech (IT) Report Guide

This document maps the implemented system to a standard academic project report. Each chapter lists the content to include, the evidence available in the repository, and suggested tables or diagrams. Page counts are indicative for a report of roughly 60–80 pages.

---

## Front Matter

1. **Title page** — project title, degree, institution, department, academic year, candidate name, guide name.
2. **Certificate** — institution-standard declaration signed by guide and head of department.
3. **Declaration** — student declaration of original work.
4. **Acknowledgement** — guide, faculty, institution, family.
5. **Abstract** — 250–300 words summarising the problem, technology, modules, results.
6. **Table of contents**, **list of figures**, **list of tables**, **list of abbreviations**.

### Suggested Abstract

> Learning management systems have become essential infrastructure for higher education, yet many small institutions still rely on mailing lists and shared drives to distribute course material and assess students. CampusLearn LMS is a role-based web application built with Java 17 and Spring Boot 3 that centralises course delivery, assessment and progress tracking. The system provides three authenticated experiences: administrators manage users, course publication and institution-wide analytics; instructors author lessons, materials, quizzes and assignments, grade submissions and moderate discussions; students enrol in published courses, complete lessons, attempt auto-scored quizzes, submit assignments, collaborate in threaded discussions and download verifiable PDF certificates on completion. The backend follows a layered controller-service-repository architecture, uses Spring Data JPA with a normalised PostgreSQL 18 schema of 17 tables, Spring Security with BCrypt hashing, CSRF protection and ownership checks, and Thymeleaf with Bootstrap 5 for a responsive server-rendered interface. The implementation was validated with 15 automated JUnit and MockMvc tests plus an end-to-end manual test plan covering authentication, authorisation, assessment scoring, grading, file-upload safety and certificate verification. The result is a self-contained, reproducible LMS that runs locally with either PostgreSQL or an embedded H2 database and is suitable for deployment in a small department.

---

## Chapter 1 — Introduction (4–6 pages)

### 1.1 Background
Discuss the growth of online learning, the limitations of ad-hoc content distribution, and why a lightweight LMS is valuable for institutions that cannot adopt large commercial platforms.

### 1.2 Problem Statement
Instructors lack a single place to publish course content, run assessments and track learner progress; students lack structured navigation, feedback and recognition; administrators lack visibility and control over accounts and catalogue quality.

### 1.3 Objectives
1. Provide secure role-based access for administrators, instructors and students.
2. Support the complete course lifecycle from draft authoring to publication.
3. Deliver lessons, downloadable materials and progress tracking.
4. Automate quiz scoring and stream assignment submission/grading.
5. Enable course-scoped communication through announcements and discussions.
6. Issue verifiable PDF certificates on course completion.
7. Provide dashboards and analytics for decision-making.
8. Validate the system with automated and manual testing.

### 1.4 Scope
Summarise in-scope modules and explicitly state out-of-scope items (payments, live video, email/SMS, mobile apps, multi-tenancy).

### 1.5 Organisation of the Report
Brief paragraph describing each subsequent chapter.

---

## Chapter 2 — Literature Survey (5–7 pages)

Suggested structure:

| Area | Points to cover |
| --- | --- |
| LMS evolution | Moodle, Canvas, Google Classroom; strengths and adoption barriers |
| Server-rendered vs SPA | Suitability of Thymeleaf for small teams, SEO for public catalogue |
| Java enterprise stack | Spring Boot convention-over-configuration, Spring Data JPA, Spring Security |
| Assessment automation | Auto-scored MCQ quizzes, rubric-based manual grading |
| Credential verification | Digitally verifiable certificates, unique identifiers |
| Security standards | OWASP Top 10: access control, CSRF, file upload risks, password storage |

Compare at least three existing systems in a table (features, cost, hosting, target institution) and identify the gap your project fills.

---

## Chapter 3 — System Analysis (6–9 pages)

### 3.1 Existing System and Limitations
Describe manual/legacy processes and their drawbacks.

### 3.2 Proposed System
Describe CampusLearn LMS, its role model and module map.

### 3.3 Feasibility Study
- **Technical** — Java/Spring skills, available tools, local deployment.
- **Economic** — open-source stack, no licensing costs, minimal hardware.
- **Operational** — browser-based, familiar forms, minimal training.
- **Schedule** — module-wise development plan.

### 3.4 Requirement Specification
Reference `docs/SRS.md`. Include:
- Functional requirements table (AUTH, USER, COURSE, CONTENT, QUIZ, ASSIGN, COMM, NOTIF, CERT, ANLY).
- Non-functional requirements table (security, performance, usability, reliability, portability).
- Hardware/software requirements.

### 3.5 Stakeholders and User Characteristics
Table of administrator, instructor, student, evaluator.

---

## Chapter 4 — System Design (10–14 pages)

### 4.1 Architecture
Include a layered diagram:

```
Browser (Thymeleaf + Bootstrap)
        │  HTTP
Spring MVC Controllers ── GlobalExceptionHandler
        │
Service Layer (business rules, authorization, transactions)
        │
Spring Data JPA Repositories
        │
PostgreSQL 18 / H2
        │
File system (uploads) + OpenPDF (certificates)
```

Explain cross-cutting concerns: Spring Security filter chain, CSRF, validation, flash messages, error pages.

### 4.2 Module Design
One subsection per module with responsibilities and key classes:

| Module | Controllers | Services |
| --- | --- | --- |
| Authentication | `AuthController` | `UserService`, `SecurityService` |
| Catalogue | `PublicController` | `CourseService`, `LessonService`, `EnrollmentService` |
| Student learning | `StudentController` | `LessonService`, `EnrollmentService`, `QuizService`, `AssignmentService` |
| Instructor authoring | `InstructorController` | `CourseService`, `LessonService`, `MaterialService`, `QuizService`, `AssignmentService` |
| Administration | `AdminController` | `UserService`, `CourseService`, `AnalyticsService` |
| Communication | `DiscussionController` | `InteractionService` |
| Notifications | `NotificationController` | `NotificationService` |
| Certificates | `CertificateController`, `FileController` | `CertificateService` |

### 4.3 Database Design
Reference `docs/DATABASE_DESIGN.md`. Include:
- ER diagram (redraw professionally; the Mermaid/ASCII version is a starting point).
- Table dictionary (17 tables).
- Relationship and cardinality table.
- Normalisation justification (3NF, intentional caches).
- Index and constraint list.

### 4.4 UML Diagrams to Draw
1. **Use case diagram** — actors Admin, Instructor, Student; use cases from SRS §6.
2. **Class diagram** — entities `User`, `Course`, `Lesson`, `Enrollment`, `LessonProgress`, `Quiz`, `Question`, `QuizAttempt`, `QuizAnswer`, `Assignment`, `Submission`, `Announcement`, `DiscussionThread`, `DiscussionReply`, `Notification`, `Certificate`.
3. **Sequence diagrams**:
   - Student enrolls and completes a lesson.
   - Student submits a quiz and receives a score.
   - Instructor grades an assignment.
   - Certificate generation and verification.
4. **Activity diagram** — course publication workflow.
5. **State diagram** — enrollment (`ACTIVE → COMPLETED`) and quiz attempt (`IN_PROGRESS → SUBMITTED`).
6. **Deployment diagram** - browser, Tomcat embedded in Spring Boot JAR, PostgreSQL, file system.

### 4.5 UI Design
Include screenshots and wireframe notes for:
- Home and catalogue
- Course detail
- Student dashboard and lesson player
- Quiz runner and result
- Assignment submission and grade book
- Instructor dashboard and course editor
- Grading screen
- Admin dashboard, user management and analytics
- Certificate PDF and verification page

---

## Chapter 5 — Implementation (10–15 pages)

### 5.1 Development Environment
Java 17, Maven, Spring Boot 3.3.5, IntelliJ/VS Code, PostgreSQL 18, Git, Bootstrap 5.

### 5.2 Project Structure
Include the directory tree from `docs/SETUP_AND_DEMO.md` §7 and explain each package.

### 5.3 Key Implementation Details

**Authentication and authorization**
- `SecurityConfig` filter chain: permit public routes, restrict `/admin/**`, `/instructor/**`, `/student/**`.
- BCrypt `PasswordEncoder`.
- `SecurityService.currentUser()` resolves the domain user from the security context.
- Ownership checks (`requireCourseOwner`) complement URL rules because instructors share a role.

**Course and lesson management**
- Draft-first lifecycle; admin-only publication.
- Ordered lessons via `orderIndex`.

**Progress and certificates**
- `EnrollmentService.markLessonComplete` writes `LessonProgress`, recomputes percentage, transitions status, and calls `CertificateService.issueIfEligible` once.
- Certificate numbers use year + random UUID fragment; uniqueness enforced by a database constraint and a retry loop.

**Quiz engine**
- `startAttempt` resumes an existing `IN_PROGRESS` attempt.
- `submit` normalises options A–D, compares against `correctOption`, persists `QuizAnswer` rows and computes totals.

**Assignment workflow**
- Upload through `FileStorageService`, which sanitises names, blocks dangerous extensions and prevents path traversal.
- Grading validates marks against `maxMarks` and locks graded submissions.

**Validation and error handling**
- Jakarta Bean Validation on DTOs with `@Valid` in controllers.
- `GlobalExceptionHandler` maps business/resource/access exceptions to friendly pages and flash messages.

**Seeding**
- `DataInitializer` is idempotent (runs only when the user table is empty) and produces a demonstrable dataset.

### 5.4 Code Snippets to Include
Select short, meaningful excerpts:
- `SecurityConfig.securityFilterChain`
- `EnrollmentService.markLessonComplete`
- `QuizService.submit`
- `CourseRepository.searchPublished`
- `CertificateService.generatePdf` (border and text layout)
- `FileStorageService.store` (extension blocking)

### 5.5 Screenshots
Capture at 1440×900 for consistency; annotate key controls.

---

## Chapter 6 — Testing (6–8 pages)

### 6.1 Testing Strategy
Unit, integration, web-layer and manual acceptance testing.

### 6.2 Test Environment
Windows 11, Java 17.0.20, Maven, H2 in-memory (test profile), PostgreSQL 18 for manual verification.

### 6.3 Automated Tests
Reproduce the traceability table from `docs/TEST_CASES.md` §11. Report:

```
Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Include one or two test code snippets (quiz scoring, certificate flow).

### 6.4 Manual Test Cases
Summarise the 60+ cases by module with pass counts. Include the detailed tables from `docs/TEST_CASES.md` in an appendix if the chapter becomes too long.

### 6.5 Security Testing
- Anonymous access redirects.
- Student → admin area returns 403.
- Instructor A cannot edit instructor B's course.
- POST without CSRF token rejected.
- Executable upload rejected.
- Certificate download ownership enforced.

### 6.6 Defect Log
Describe bugs found and fixed during development, for example:
1. HQL `lower()` applied to a CLOB-mapped description caused startup validation failure; fixed by mapping description as `VARCHAR(4000)`.
2. Seed data created a discussion by a non-enrolled user, triggering an access-denied exception during startup; fixed by using an enrolled author.
3. Thymeleaf fragment iteration produced a null `course` variable; fixed with `th:block` wrappers.

### 6.7 Results and Discussion
All tests pass; performance acceptable for the seeded dataset; limitations noted.

---

## Chapter 7 — Results and Conclusion (3–5 pages)

### 7.1 Results
Summarise delivered features against objectives in a table with status (Achieved / Partially / Not in scope).

### 7.2 Benefits
Centralised content, automated scoring, transparent progress, verifiable credentials, role-based governance.

### 7.3 Limitations
Single instructor per course, no email delivery, no live classes, no payment integration, basic analytics.

### 7.4 Future Enhancements
1. Email/SMS notifications and calendar integration.
2. Video hosting and progress-aware streaming.
3. Question banks, randomised quizzes and timed auto-submission.
4. Plagiarism checking and rubric-based grading.
5. REST API and mobile client.
6. Docker Compose deployment and CI/CD pipeline.
7. Multi-institution tenancy and localisation.
8. Discussion moderation tools and rich-text editing.

### 7.5 Conclusion
Restate the problem, the solution, the validation evidence and the learning outcomes.

---

## Appendices

- **Appendix A** — SRS (or reference `docs/SRS.md`).
- **Appendix B** — Database schema (`database/schema.sql`).
- **Appendix C** — Test cases (`docs/TEST_CASES.md`).
- **Appendix D** — Source code highlights.
- **Appendix E** — User manual (`docs/SETUP_AND_DEMO.md`).
- **Appendix F** — Sample certificate PDF and verification screenshot.

---

## References (suggested)

1. Spring Boot Reference Documentation, VMware Tanzu.
2. Spring Security Reference, VMware Tanzu.
3. Spring Data JPA Reference, VMware Tanzu.
4. PostgreSQL 18 Documentation, PostgreSQL Global Development Group.
5. Thymeleaf Documentation, Thymeleaf Team.
6. Bootstrap 5 Documentation, Bootstrap Team.
7. OWASP Top 10 — Application Security Risks.
8. OpenPDF project documentation.
9. JUnit 5 User Guide.
10. Martin Fowler, *Patterns of Enterprise Application Architecture*.

---

## Viva Voce Preparation

### Likely questions and model answers

**Q: Why Spring Boot rather than plain Servlets/JSP?**
A: Spring Boot provides auto-configuration, embedded Tomcat, dependency injection, declarative transactions, Spring Data repositories and a mature security framework. This reduces boilerplate and lets the project focus on LMS business rules while remaining a standard Java web application.

**Q: How is authorization enforced beyond URL patterns?**
A: URL rules restrict entire areas by role, but instructors share one role. `SecurityService.requireCourseOwner` and `canAccessCourse` perform object-level checks so an instructor can only modify their own course and students can only access enrolled content.

**Q: How is progress calculated and why cache it?**
A: Progress = completed published lessons ÷ total published lessons × 100. It is recalculated transactionally on each completion and cached on `enrollments.progress` to keep dashboard queries cheap. The source of truth remains `lesson_progress`.

**Q: How are certificates made unique and verifiable?**
A: Each certificate stores a random `CL-<year>-<8 hex>` number with a unique constraint, plus a unique `(student_id, course_id)` pair. The public verification page looks up the number and displays the holder and course.

**Q: How is quiz scoring protected from tampering?**
A: The client submits only selected options; the server loads the questions from the database, compares against `correct_option`, computes marks and stores per-question results. Scores are never accepted from the client.

**Q: What happens if two students enroll simultaneously?**
A: A unique constraint on `(course_id, student_id)` prevents duplicates; the service returns the existing enrollment when present.

**Q: How are uploads secured?**
A: Files are size-limited, names sanitised, stored under a generated UUID outside the classpath, extensions such as `.exe`, `.bat`, `.js` and `.jar` are blocked, and resolved paths are checked to remain inside the upload root.

**Q: Why H2 for development?**
A: It provides a zero-setup, reproducible demonstration environment. PostgreSQL remains the production database; the schema is compatible and the application switches through Spring profiles.

**Q: What would you improve with more time?**
A: Email notifications, question banks with randomisation, richer analytics, REST API/mobile client, Docker-based deployment and CI.

---

## Suggested Presentation Slide Deck (12–15 slides)

1. Title and candidate details
2. Problem statement and motivation
3. Objectives and scope
4. Existing systems and gap analysis
5. Proposed system and role model
6. Architecture diagram
7. Database ER diagram
8. Module walkthrough: student
9. Module walkthrough: instructor
10. Module walkthrough: administrator
11. Security design
12. Testing approach and results (15/15)
13. Screenshots / live demo
14. Limitations and future scope
15. Conclusion and questions
