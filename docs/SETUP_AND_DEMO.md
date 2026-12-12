# Setup and Demo Guide

## CampusLearn LMS — Installation, Configuration and Demonstration

This guide explains how to run the project from a clean machine, configure PostgreSQL, use the zero-setup H2 profile, and conduct a complete demonstration of every major feature.

---

## 1. Prerequisites

| Software | Version | Notes |
| --- | --- | --- |
| JDK | 17 or newer | `java -version` must report 17+ |
| Maven | 3.8+ | `mvn -version` |
| PostgreSQL | 18 (optional for demo) | The `dev` profile needs no PostgreSQL |
| Web browser | Chrome, Edge or Firefox | Bootstrap 5 compatible |
| OS | Windows, Linux or macOS | Commands below use PowerShell on Windows |

Verify:

```powershell
java -version
mvn -version
```

---

## 2. Option A — Zero-Setup Demo with H2 (recommended for evaluation)

The `dev` profile uses an embedded H2 file database at `./data/campuslms` and seeds demo data automatically.

```powershell
cd campus-lms
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Open <http://localhost:8080>.

To reset all demo data:

```powershell
# Stop the application first, then:
Remove-Item -Recurse -Force data
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The H2 console (development only) is available at <http://localhost:8080/h2-console>:

| Setting | Value |
| --- | --- |
| JDBC URL | `jdbc:h2:file:./data/campuslms` |
| User | `sa` |
| Password | *(empty)* |

---

## 3. Option B — PostgreSQL 18 (production-style setup)

### 3.1 Create the database and tables

Open a terminal in the project root.

**Automatic (application)** — the default profile connects to `campus_lms` on `localhost:8082`; Hibernate creates and updates the tables on first start once the database exists.

**From the schema script** — recommended for a controlled setup:

```powershell
createdb -h localhost -p 8082 -U postgres campus_lms
psql -h localhost -p 8082 -U postgres -d campus_lms -f database/schema.sql
```

The script creates all 17 tables, indexes, foreign keys and check constraints.

### 3.2 Configure credentials

The default profile expects a PostgreSQL server on port **8082** (the port used during development). If your instance runs on the standard **5432**, change `spring.datasource.url` in `application.properties` to match.

The default configuration expects:

```properties
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:123456789}
```

Choose one of the following:

**Environment variables (recommended, nothing to edit):**

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "YourPostgresPassword"
mvn spring-boot:run
```

**Edit `src/main/resources/application.properties`:**

```properties
spring.datasource.username=postgres
spring.datasource.password=YourPostgresPassword
```

> Never commit real credentials. `application.properties` is tracked, so prefer environment variables or a local override file.

### 3.3 Optional: disable demo data

```powershell
$env:APP_SEED = "false"
mvn spring-boot:run
```

### 3.4 Run

```powershell
mvn spring-boot:run
```

Open <http://localhost:8080>. On the first run the application creates the schema and seeds demo content.

---

## 4. Build and Test

```powershell
mvn clean test          # 15 automated tests
mvn clean package       # produces target/campus-lms-1.0.0.jar
java -jar target/campus-lms-1.0.0.jar
```

To run the packaged JAR with the H2 profile:

```powershell
java -jar target/campus-lms-1.0.0.jar --spring.profiles.active=dev
```

Expected test summary:

```
Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 5. Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| Administrator | `admin@campuslearn.com` | `Admin@123` |
| Instructor | `priya@campuslearn.com` | `Instructor@123` |
| Instructor | `arjun@campuslearn.com` | `Instructor@123` |
| Student | `ananya@campuslearn.com` | `Student@123` |
| Student | `karan@campuslearn.com` | `Student@123` |
| Student | `meera@campuslearn.com` | `Student@123` |

The seed also creates six published courses, lessons, materials, quizzes with questions, assignments, announcements, discussions, enrollments, quiz attempts and one completed course with a certificate.

---

## 6. Guided Demonstration Script (10–15 minutes)

### 6.1 Public experience (1 minute)

1. Open <http://localhost:8080>.
2. Point out the hero section, platform statistics and featured courses.
3. Open **Courses**, search for `java`, and filter by category.
4. Open a course detail page and review the description, syllabus, instructor and learner count.

### 6.2 Student journey (5 minutes)

1. Sign in as `ananya@campuslearn.com` / `Student@123`.
2. On the dashboard, review enrolled courses, overall progress and upcoming deadlines.
3. Open **My Courses → Java & Spring Boot** (or another enrolled course).
4. Open a lesson, read the content, and click **Mark lesson complete**. Note the progress increase and the automatic navigation to the next lesson.
5. Return to the course and start a quiz. Answer the questions and submit. Point out the score, percentage and correct-answer review.
6. Open an assignment, download any instructions, upload a small file, and submit.
7. Open **Grades** to show graded and pending items.
8. Open **My Certificates**, download the PDF and copy the certificate number.
9. Open <http://localhost:8080/verify-certificate> in a private window and verify the number.
10. Open the course discussion, create a thread, and reply to it.
11. Open **Notifications** and mark all as read.

### 6.3 Instructor journey (4 minutes)

1. Sign in as `priya@campuslearn.com` / `Instructor@123`.
2. Review the dashboard: owned courses, learners, pending grading, quiz submissions.
3. Open **My Courses → course → Manage**.
4. Add a lesson (title, content, order) and upload a material.
5. Create a quiz, add a multiple-choice question, publish it.
6. Create an assignment with a future due date.
7. Open **Submissions** for an assignment, download a student file, award marks and write feedback.
8. Post an announcement.

### 6.4 Administrator journey (3 minutes)

1. Sign in as `admin@campuslearn.com` / `Admin@123`.
2. Review the dashboard metrics.
3. Open **Users**: create a user, change a role, disable and re-enable an account. Point out the self-protection and last-admin rules.
4. Open **Courses**: publish an instructor's draft and show it appearing in the public catalogue. Unpublish a course and show it disappearing.
5. Open **Analytics**: review enrollment distribution, average progress and average quiz score.

### 6.5 Security demonstration (1 minute)

1. While signed in as the student, manually open `/admin/dashboard` — access denied.
2. As instructor `arjun@campuslearn.com`, try to edit one of Priya's courses — access denied.
3. Log out and open `/student/dashboard` — redirected to login.

---

## 7. Project Structure

```
campus-lms/
├── database/
│   └── schema.sql                 # PostgreSQL 18 DDL and sample database setup
├── docs/
│   ├── SRS.md                     # Software Requirements Specification
│   ├── DATABASE_DESIGN.md         # ER model, table dictionary, normalization
│   ├── TEST_CASES.md              # Manual + automated test evidence
│   ├── SETUP_AND_DEMO.md          # This guide
│   └── PROJECT_REPORT_OUTLINE.md  # Chapter-by-chapter report support
├── src/
│   ├── main/
│   │   ├── java/com/campuslms/
│   │   │   ├── config/            # Security, data seeding
│   │   │   ├── dto/               # Form-backing objects with validation
│   │   │   ├── exception/         # Business/resource exceptions + handler
│   │   │   ├── model/             # JPA entities and enums
│   │   │   ├── repository/        # Spring Data JPA repositories
│   │   │   ├── service/           # Business logic and authorization
│   │   │   └── web/               # MVC controllers
│   │   └── resources/
│   │       ├── static/            # CSS and JavaScript
│   │       ├── templates/         # Thymeleaf views
│   │       ├── application.properties
│   │       └── application-dev.properties
│   └── test/
│       ├── java/com/campuslms/    # JUnit 5 test classes
│       └── resources/application-test.properties
├── pom.xml
└── README.md
```

---

## 8. Configuration Reference

| Property | Default | Purpose |
| --- | --- | --- |
| `server.port` | `8080` | HTTP port |
| `spring.datasource.url` | PostgreSQL `campus_lms` | Database connection |
| `DB_USERNAME` / `DB_PASSWORD` | `postgres` / `123456789` | Database credentials |
| `app.seed.enabled` / `APP_SEED` | `true` | Seed demo data on startup |
| `app.upload-dir` | `uploads` | Material/submission storage |
| `spring.servlet.multipart.max-file-size` | `20MB` | Upload limit |
| `spring.jpa.hibernate.ddl-auto` | `update` | Schema generation strategy |
| `spring.h2.console.enabled` | `true` (dev only) | H2 web console |

---

## 9. Troubleshooting

| Symptom | Cause | Fix |
| --- | --- | --- |
| `FATAL: password authentication failed for user "postgres"` | Wrong PostgreSQL password | Set `DB_PASSWORD` to the real password or edit the property |
| `Connection to localhost:8082 refused` | PostgreSQL is not running on that port | Start the PostgreSQL service or change the port in `spring.datasource.url` |
| `Table already exists` / schema mismatch | Old database from a previous version | Drop and recreate `campus_lms`, or run `database/schema.sql` |
| Demo data missing | `APP_SEED=false` or database already populated | Remove `data/` (H2) or truncate tables, then restart |
| `Large Objects may not be used in auto-commit mode` | `@Lob` mapping against PostgreSQL | Removed: long text fields now use `TEXT` with no `@Lob`. Rebuild the application |
| `type "longtext" does not exist` | MySQL-specific column type used on PostgreSQL | Removed: the schema now uses `TEXT`. Rebuild and restart |
| Port 8080 already in use | Another process is bound | Run `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` |
| Uploaded file missing | Upload directory deleted | Restart; the application recreates `uploads/` |
| Certificate PDF download fails | Corrupt record or missing data | Reissue by completing the course again; check logs |
| Login redirects back to `/login?error` | Wrong password or disabled account | Use the demo credentials; ask an admin to enable the account |
| Changes not visible | Browser cache | Hard refresh (`Ctrl+F5`); `spring.thymeleaf.cache=false` in dev |

---

## 10. Resetting the Environment

**H2 demo:**

```powershell
Remove-Item -Recurse -Force data, uploads
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

**PostgreSQL:**

```sql
DROP DATABASE campus_lms;
```

Recreate it with `createdb -h localhost -p 8082 -U postgres campus_lms`. Then restart the application (or rerun `database/schema.sql`). Demo data is seeded automatically when the database is empty.
