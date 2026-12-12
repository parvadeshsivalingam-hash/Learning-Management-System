# CampusLearn LMS

**A role-based Learning Management System built with Java 17, Spring Boot 3, PostgreSQL and Thymeleaf.**

CampusLearn LMS is a complete final-year B.Tech (Information Technology) project that demonstrates the full lifecycle of online course delivery: administrators govern users and the course catalogue, instructors author content and assessments, and students learn, collaborate, track progress and earn verifiable certificates.

---

## Features

### Administrator
- Institution dashboard with user, course, enrollment, completion and quiz metrics
- User management: create accounts, change roles, enable/disable users
- Self-protection and "last active admin" safeguards
- Course publication control (draft → published)
- Analytics: course popularity, average progress, average quiz score

### Instructor
- Dashboard with owned courses, learners, pending grading and quiz activity
- Create and edit courses (saved as drafts until an admin publishes them)
- Author ordered lessons and upload course materials
- Build multiple-choice quizzes with auto-scoring and question management
- Create assignments with due dates and maximum marks
- Download submissions, award marks and written feedback
- Post announcements and moderate course discussions

### Student
- Browse and search the public catalogue
- Enroll in published courses
- Read lessons, download materials, mark lessons complete
- Attempt quizzes with automatic scoring, result review and retakes
- Upload assignment submissions and view grades/feedback
- Participate in course discussions
- Download PDF certificates and verify them publicly
- Receive in-app notifications for key events

### Security
- BCrypt password hashing
- Spring Security role-based URL authorization
- Object-level ownership and enrollment checks
- CSRF protection on all state-changing requests
- Upload validation with blocked executable/script extensions and path-traversal prevention
- Friendly 400/403/404 error pages

---

## Technology Stack

| Layer | Technology |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.3.5 (Web MVC, Security, Data JPA, Validation) |
| View | Thymeleaf, Bootstrap 5, Bootstrap Icons |
| Database | PostgreSQL 18 (default), H2 file database (`dev` profile) |
| PDF | OpenPDF 1.3 |
| Build | Maven |
| Testing | JUnit 5, Spring Boot Test, MockMvc, AssertJ |

---

## Quick Start (zero setup, H2)

```powershell
cd campus-lms
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Open <http://localhost:8080>. Demo data is seeded automatically. To reset:

```powershell
# Stop the app, then
Remove-Item -Recurse -Force data
```

## Quick Start (PostgreSQL 18)

```powershell
# Optional: create the database and schema explicitly
createdb -h localhost -p 8082 -U postgres campus_lms
psql -h localhost -p 8082 -U postgres -d campus_lms -f database/schema.sql

# Provide credentials through environment variables
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your-postgres-password"

mvn spring-boot:run
```

The default profile connects to `campus_lms` on `localhost:8082` and updates the schema automatically. See [`docs/SETUP_AND_DEMO.md`](docs/SETUP_AND_DEMO.md) for full configuration and troubleshooting.

---

## Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| Administrator | `admin@campuslearn.com` | `Admin@123` |
| Instructor | `priya@campuslearn.com` | `Instructor@123` |
| Instructor | `arjun@campuslearn.com` | `Instructor@123` |
| Student | `ananya@campuslearn.com` | `Student@123` |
| Student | `karan@campuslearn.com` | `Student@123` |
| Student | `meera@campuslearn.com` | `Student@123` |

The seed includes six courses, lessons, materials, quizzes, assignments, announcements, discussions, enrollments, quiz attempts and a completed course with a certificate.

---

## Build and Test

```powershell
mvn clean test       # 15 automated tests
mvn clean package    # target/campus-lms-1.0.0.jar
java -jar target/campus-lms-1.0.0.jar
```

Expected test result:

```
Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Project Structure

```
campus-lms/
├── database/
│   ├── schema.sql                   # PostgreSQL 18 DDL
│   └── schema-mysql.sql             # MySQL 8 variant (optional)
├── docs/
│   ├── SRS.md                       # Software Requirements Specification
│   ├── DATABASE_DESIGN.md           # ER model and table dictionary
│   ├── TEST_CASES.md                # Test plan, cases and traceability
│   ├── SETUP_AND_DEMO.md            # Setup, configuration and demo script
│   └── PROJECT_REPORT_OUTLINE.md    # Report and viva support
├── src/main/java/com/campuslms/
│   ├── config/                      # Security and data seeding
│   ├── dto/                         # Validated form objects
│   ├── exception/                   # Domain exceptions and handler
│   ├── model/                       # 18 JPA entities and enums
│   ├── repository/                  # 17 Spring Data repositories
│   ├── service/                     # Business logic and authorization
│   └── web/                         # MVC controllers
├── src/main/resources/
│   ├── static/                      # CSS and JavaScript
│   ├── templates/                   # Thymeleaf views
│   ├── application.properties       # PostgreSQL default profile
│   └── application-dev.properties   # H2 development profile
├── src/test/                        # JUnit and MockMvc tests
├── pom.xml
└── README.md
```

---

## Documentation

| Document | Purpose |
| --- | --- |
| [`docs/SRS.md`](docs/SRS.md) | Functional/non-functional requirements, use cases, acceptance criteria |
| [`docs/DATABASE_DESIGN.md`](docs/DATABASE_DESIGN.md) | ER overview, 17-table dictionary, relationships, normalisation, queries |
| [`docs/TEST_CASES.md`](docs/TEST_CASES.md) | 60+ manual test cases with results and automated traceability |
| [`docs/SETUP_AND_DEMO.md`](docs/SETUP_AND_DEMO.md) | Installation, configuration, guided demo, troubleshooting |
| [`docs/PROJECT_REPORT_OUTLINE.md`](docs/PROJECT_REPORT_OUTLINE.md) | Chapter-by-chapter report guide, diagrams and viva preparation |
| [`database/schema.sql`](database/schema.sql) | Executable PostgreSQL 18 schema |

---

## Configuration

| Property | Default | Description |
| --- | --- | --- |
| `server.port` | `8080` | HTTP port |
| `DB_USERNAME` / `DB_PASSWORD` | `postgres` / `123456789` | PostgreSQL credentials |
| `APP_SEED` | `true` | Seed demo data on startup |
| `app.upload-dir` | `uploads` | File storage directory |
| `spring.servlet.multipart.max-file-size` | `20MB` | Upload limit |

`spring.jpa.hibernate.ddl-auto=update` keeps the schema in sync during development. For a controlled deployment, run `database/schema.sql` and switch to `validate`.

---

## Notes

- Uploaded files are stored under `uploads/`; the directory is created automatically.
- Certificates are issued exactly once per student–course pair when every published lesson is complete.
- The H2 console is available at `/h2-console` only in the `dev` profile.
- Demo credentials and seeded content are for evaluation only; change passwords before any real deployment.

---

## License

Developed for academic evaluation. Reuse for learning purposes is permitted with attribution.
