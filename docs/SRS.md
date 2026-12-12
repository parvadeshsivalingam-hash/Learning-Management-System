# Software Requirements Specification (SRS)

## CampusLearn LMS — Learning Management System

| Item | Detail |
| --- | --- |
| Project title | CampusLearn LMS — Online Learning Management System |
| Course | Final Year B.Tech (Information Technology) |
| Version | 1.0 |
| Technology | Java 17, Spring Boot 3.3, Spring MVC, Spring Data JPA, Spring Security, Thymeleaf, Bootstrap 5, PostgreSQL 18 |
| Reference implementation | `campus-lms` Maven project |

---

## 1. Introduction

### 1.1 Purpose
This document specifies the functional and non-functional requirements for **CampusLearn LMS**, a web-based learning management system that allows an educational institution to publish courses, deliver lessons and materials, run quizzes and assignments, communicate with learners, track progress, and issue verifiable completion certificates.

The SRS is intended for project evaluators, developers, testers and future maintainers. It acts as the contract between the requirements analysis phase and the implemented system.

### 1.2 Scope
CampusLearn LMS supports three roles:

- **Administrator** — governs users and the course catalogue, publishes courses, and monitors institution-wide analytics.
- **Instructor** — creates and manages course content, assessments, announcements and discussions, and grades student submissions.
- **Student** — discovers and enrolls in courses, consumes lessons and materials, attempts quizzes, submits assignments, participates in discussions, tracks progress and downloads certificates.

The system is a server-rendered web application. It does not include a payment gateway, live video conferencing, mobile applications or an email/SMS gateway; notifications are delivered inside the application.

### 1.3 Definitions and Abbreviations

| Term | Meaning |
| --- | --- |
| LMS | Learning Management System |
| Course | A structured unit of study containing lessons, materials, assessments and discussions |
| Enrollment | The association between a student and a course |
| Published | Visible and available to students; unpublished content is restricted to owners/admins |
| Progress | Percentage of published lessons completed by an enrolled student |
| Certificate | A verifiable PDF credential issued after 100% lesson completion |
| RBAC | Role-Based Access Control |
| CSRF | Cross-Site Request Forgery |
| SRS | Software Requirements Specification |

### 1.4 Stakeholders

| Stakeholder | Interest |
| --- | --- |
| Institution / Administrator | Control users and catalogue, monitor engagement |
| Instructor / Faculty | Deliver content and assess learners |
| Student | Learn, practise, track progress, earn certificates |
| Project evaluator | Verify completeness, correctness and documentation |
| Developer / maintainer | Understand requirements and architecture |

---

## 2. Overall Description

### 2.1 Product Perspective
CampusLearn LMS is a self-contained Spring Boot application packaged as an executable JAR. It uses a relational PostgreSQL database (H2 file database for zero-setup demonstrations), server-side Thymeleaf templates, Bootstrap 5 styling and Spring Security for authentication and authorization. Uploaded files are stored on the server file system; certificate PDFs are generated in memory with OpenPDF.

### 2.2 User Characteristics

| Role | Technical competence | Primary needs |
| --- | --- | --- |
| Administrator | Moderate | User administration, course approval, analytics |
| Instructor | Moderate | Content authoring, assessment, grading, communication |
| Student | Basic | Simple navigation, clear progress, feedback |

### 2.3 Operating Environment
- Server: Java 17+, Maven 3.9+, 512 MB RAM minimum, any OS supporting the JVM.
- Database: PostgreSQL 18 (production) or embedded H2 (development/demo).
- Client: modern evergreen browser with JavaScript enabled (Bootstrap 5 requirement).
- Ports: HTTP 8080 (configurable via `server.port`).

### 2.4 Design and Implementation Constraints
- The application must be implemented with Java and Spring Boot as required by the academic project brief.
- Passwords must never be stored in plain text; BCrypt hashing is mandatory.
- All state-changing requests must be protected against CSRF.
- Uploaded files must be validated and stored outside the classpath.
- The system must run locally without cloud services.

### 2.5 Assumptions and Dependencies
- One instructor owns a course (co-teaching is out of scope).
- Email delivery is out of scope; all notifications are in-app.
- Certificates are issued automatically when a student completes every published lesson.
- The administrator is the only role allowed to publish or unpublish a course.
- Demonstration data can be seeded automatically on first startup.

---

## 3. Functional Requirements

Requirement identifiers use the form `FR-<module>-<number>` and are traceable to the implemented controllers/services and to `docs/TEST_CASES.md`.

### 3.1 Authentication and Accounts (AUTH)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-AUTH-1 | A visitor shall register a student account with full name, email, password and confirmation. | High |
| FR-AUTH-2 | The system shall reject duplicate emails and mismatched passwords with a clear message. | High |
| FR-AUTH-3 | Registered users shall sign in with email and password. | High |
| FR-AUTH-4 | The system shall redirect each role to a role-specific dashboard after login. | High |
| FR-AUTH-5 | Users shall be able to log out; the session shall be invalidated. | High |
| FR-AUTH-6 | The system shall offer a "remember me" option valid for seven days. | Medium |
| FR-AUTH-7 | Disabled accounts shall not be able to authenticate. | High |
| FR-AUTH-8 | Anonymous users shall be redirected to the login page when accessing protected pages. | High |

### 3.2 User Administration (USER)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-USER-1 | An administrator shall view all users with name, email, role and status. | High |
| FR-USER-2 | An administrator shall create users of any role. | High |
| FR-USER-3 | An administrator shall enable or disable an account. | High |
| FR-USER-4 | An administrator shall change a user's role. | High |
| FR-USER-5 | The system shall prevent an administrator from disabling or demoting their own account. | High |
| FR-USER-6 | The system shall always retain at least one active administrator. | High |

### 3.3 Course Catalogue and Lifecycle (COURSE)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-COURSE-1 | Any visitor shall browse published courses in a paginated catalogue. | High |
| FR-COURSE-2 | Visitors shall search courses by title, category or description and filter by category. | Medium |
| FR-COURSE-3 | Visitors shall view a public course detail page showing description, syllabus, instructor and statistics. | High |
| FR-COURSE-4 | Instructors shall create courses; new courses start unpublished. | High |
| FR-COURSE-5 | Instructors shall edit only courses they own. | High |
| FR-COURSE-6 | An administrator shall publish or unpublish any course. | High |
| FR-COURSE-7 | Unpublished courses shall be hidden from the public catalogue and from non-enrolled users. | High |
| FR-COURSE-8 | Enrolled students shall retain access to a course that is later unpublished. | Medium |

### 3.4 Lessons, Materials and Progress (CONTENT)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-CONTENT-1 | Instructors shall add, edit, reorder and delete lessons in their courses. | High |
| FR-CONTENT-2 | A lesson shall contain a title, rich text content, optional video URL, order index and published flag. | High |
| FR-CONTENT-3 | Only published lessons shall be visible to students. | High |
| FR-CONTENT-4 | Instructors shall upload and delete course materials; allowed file types exclude executables and scripts. | High |
| FR-CONTENT-5 | An enrolled student shall mark a lesson complete and open the next lesson automatically. | High |
| FR-CONTENT-6 | The system shall compute progress as completed published lessons divided by total published lessons. | High |
| FR-CONTENT-7 | When progress reaches 100%, the enrollment shall become `COMPLETED` and a certificate shall be issued exactly once. | High |

### 3.5 Quizzes (QUIZ)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-QUIZ-1 | Instructors shall create quizzes with a title, description, duration and published flag. | High |
| FR-QUIZ-2 | Instructors shall add multiple-choice questions (A–D) with one correct option and marks. | High |
| FR-QUIZ-3 | Instructors shall edit and delete questions and preview quiz statistics. | High |
| FR-QUIZ-4 | Only enrolled students shall attempt a published quiz. | High |
| FR-QUIZ-5 | The system shall create a single active attempt per student and quiz and resume it if present. | Medium |
| FR-QUIZ-6 | On submission the system shall score answers automatically and store per-question results. | High |
| FR-QUIZ-7 | Students shall see their score, percentage, pass/fail status and correct answers. | High |
| FR-QUIZ-8 | Students shall be able to retake a quiz; all attempts shall be retained. | Medium |

### 3.6 Assignments and Grading (ASSIGN)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-ASSIGN-1 | Instructors shall create assignments with description, due date and maximum marks. | High |
| FR-ASSIGN-2 | Enrolled students shall upload a submission before the due date. | High |
| FR-ASSIGN-3 | A student shall have at most one active submission per assignment; resubmission replaces the previous file. | Medium |
| FR-ASSIGN-4 | A graded submission shall not be replaceable by the student. | High |
| FR-ASSIGN-5 | Instructors shall view all submissions for their assignments and download files. | High |
| FR-ASSIGN-6 | Instructors shall award marks and feedback; marks shall not exceed the assignment maximum. | High |
| FR-ASSIGN-7 | Students shall see grades, feedback and submission status in a consolidated grade book. | High |

### 3.7 Announcements and Discussions (COMM)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-COMM-1 | Course instructors shall post announcements visible to enrolled students. | High |
| FR-COMM-2 | Enrolled students and the instructor shall create discussion threads. | High |
| FR-COMM-3 | Participants shall reply to threads; authors and instructors shall be able to moderate content. | Medium |
| FR-COMM-4 | Discussion content shall be visible only to users with course access. | High |

### 3.8 Notifications (NOTIF)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-NOTIF-1 | The system shall create an in-app notification for enrollment, submission, grading, quiz results and certificate issuance. | High |
| FR-NOTIF-2 | The navigation bar shall show the unread notification count. | Medium |
| FR-NOTIF-3 | Users shall view all notifications and mark them read individually or in bulk. | Medium |

### 3.9 Certificates (CERT)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-CERT-1 | The system shall generate a unique certificate number in the form `CL-<year>-<8 hex characters>`. | High |
| FR-CERT-2 | A student shall download a PDF certificate containing name, course, instructor, issue date and certificate number. | High |
| FR-CERT-3 | Any visitor shall verify a certificate by its number on a public page. | High |
| FR-CERT-4 | A student shall only download their own certificates. | High |

### 3.10 Analytics and Dashboards (ANLY)

| ID | Requirement | Priority |
| --- | --- | --- |
| FR-ANLY-1 | The administrator dashboard shall show totals for users, courses, enrollments, completions and quiz activity. | High |
| FR-ANLY-2 | The analytics page shall show enrollment distribution, average progress, average quiz score and popular courses. | Medium |
| FR-ANLY-3 | The instructor dashboard shall show owned courses, learners, pending grading and quiz submissions. | High |
| FR-ANLY-4 | The student dashboard shall show enrolled courses, overall progress, upcoming deadlines, recent quiz results and certificates. | High |

---

## 4. Non-Functional Requirements

| ID | Category | Requirement |
| --- | --- | --- |
| NFR-1 | Security | Passwords hashed with BCrypt; CSRF protection on all non-GET requests; role-based URL authorization; server-side ownership checks on every sensitive operation. |
| NFR-2 | Security | Uploaded file names sanitized; path traversal prevented; dangerous extensions rejected; maximum upload size 20 MB. |
| NFR-3 | Performance | Catalogue and dashboard pages shall render in under 2 seconds for the seeded dataset on a typical laptop. |
| NFR-4 | Usability | Responsive layout for desktop, tablet and mobile; consistent navigation; inline validation messages. |
| NFR-5 | Reliability | Transactions wrap multi-step operations (enrollment, scoring, grading, certificate issue). |
| NFR-6 | Maintainability | Layered architecture (controller → service → repository), DTO validation, centralized exception handling. |
| NFR-7 | Portability | Runs on Windows, Linux and macOS with Java 17; Docker is not required. |
| NFR-8 | Data integrity | Unique constraints on email, enrollment, certificate and submission; foreign keys enforce referential integrity. |
| NFR-9 | Accessibility | Semantic HTML, labelled form controls, keyboard-operable navigation, sufficient colour contrast. |
| NFR-10 | Observability | Application logs startup, requests and errors; friendly 400/403/404 pages are shown to users. |

---

## 5. External Interface Requirements

### 5.1 User Interfaces
- Public: home, catalogue, course detail, login, registration, certificate verification, error pages.
- Student: dashboard, my courses, course player, lesson viewer, quiz runner, result page, assignment page, grade book, certificates, notifications, discussions.
- Instructor: dashboard, course list, course editor, lesson/quiz/question/assignment forms, quiz management, submission grading, discussions.
- Administrator: dashboard, user list/create form, course publication list, analytics.
- The UI uses Bootstrap 5, Bootstrap Icons and a custom theme with responsive cards, tables and forms.

### 5.2 Software Interfaces
- **PostgreSQL 18** through JDBC (`postgresql` driver).
- **H2** file database for the `dev` profile.
- **Thymeleaf** template engine with Spring Security and Java 8 time dialects.
- **OpenPDF** for server-side certificate generation.
- File system for `uploads/` (materials and submissions).

### 5.3 Communication Interfaces
- HTTP/1.1 over port 8080.
- Form-encoded requests with `multipart/form-data` for uploads.
- Session cookie (`JSESSIONID`) for authentication state.

---

## 6. Key Use Cases

### UC-1 Register and Enroll
1. Visitor registers with name, email and password.
2. Student signs in and browses the catalogue.
3. Student opens a published course and clicks **Enroll**.
4. System creates an enrollment, sets progress to 0 and sends a notification.
5. Student is redirected to the course player.

**Post-condition:** Enrollment exists with status `ACTIVE`.

### UC-2 Complete a Course and Earn a Certificate
1. Enrolled student opens each published lesson and marks it complete.
2. System records lesson progress and recalculates the percentage.
3. At 100%, the system marks the enrollment `COMPLETED` and issues a certificate.
4. Student downloads the PDF or shares the certificate number.
5. Any visitor verifies the number on the public verification page.

**Post-condition:** Exactly one certificate exists for the student–course pair.

### UC-3 Author and Publish a Course
1. Instructor creates a course (saved as draft).
2. Instructor adds lessons, materials, quizzes and assignments.
3. Administrator reviews the draft in the course list and publishes it.
4. The course appears in the public catalogue.

### UC-4 Attempt a Quiz
1. Student opens a published quiz in an enrolled course.
2. System starts or resumes an in-progress attempt.
3. Student answers all questions and submits.
4. System scores the attempt, stores answers and notifies the student.
5. Student reviews the result and may retake the quiz.

### UC-5 Submit and Grade an Assignment
1. Instructor creates an assignment with a due date and maximum marks.
2. Student uploads a file before the deadline.
3. Instructor downloads the file, awards marks and writes feedback.
4. System stores the grade, prevents resubmission and notifies the student.
5. Student views the grade in the grade book.

---

## 7. Acceptance Criteria

The system is accepted when:

1. All 15 automated tests pass (`mvn test`) and the manual test cases in `docs/TEST_CASES.md` are executed successfully.
2. All three demo accounts can sign in and reach their dashboards.
3. A student can enroll, complete all lessons of a course and download a valid PDF certificate.
4. A certificate number can be verified publicly.
5. A quiz is scored correctly for both correct and incorrect answers.
6. An assignment can be submitted, graded and viewed by the student.
7. Unauthorized access attempts (student → admin area, instructor → another instructor's course) are blocked.
8. The application starts against PostgreSQL without manual schema creation.

---

## 8. Out of Scope

- Online payments, subscriptions and invoicing.
- Live classes, video hosting and streaming infrastructure.
- Native mobile applications.
- Email, SMS and push notification gateways.
- Multi-tenancy, multi-institution support.
- Advanced plagiarism detection and proctoring.
- Localization beyond English.
