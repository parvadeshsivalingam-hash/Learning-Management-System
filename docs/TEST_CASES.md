# Test Cases

## CampusLearn LMS — Test Plan and Results

| Item | Detail |
| --- | --- |
| Application | CampusLearn LMS 1.0.0 |
| Test environment | Windows 11, Java 17.0.20, Spring Boot 3.3.5, H2 (test profile) and PostgreSQL 18 |
| Automated suite | `mvn test` — 15 tests (JUnit 5, Spring Boot Test, MockMvc, AssertJ) |
| Automated classes | `CampusLmsApplicationTests`, `LmsFlowIntegrationTest`, `PublicPagesTest` |
| Manual accounts | admin@campuslearn.com / Admin@123, priya@campuslearn.com / Instructor@123, ananya@campuslearn.com / Student@123 |
| Result | **15/15 automated tests passing**; manual cases verified against the running application |

Severity: **S1** critical, **S2** major, **S3** minor. Type: **F** functional, **S** security, **U** usability, **N** non-functional.

---

## 1. Authentication and Authorization

| ID | Type | Title | Preconditions | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- | --- |
| TC-AUTH-01 | F | Successful student login | Student account exists | Open `/login`, enter valid email/password, submit | Redirect to `/dashboard`; student dashboard rendered | Pass |
| TC-AUTH-02 | F | Invalid password rejected | Account exists | Enter valid email with wrong password | Redirect to `/login?error`; error alert shown; no session | Pass |
| TC-AUTH-03 | F | Registration validation | Anonymous | Open `/register`; submit blank/invalid fields | Field-level validation messages; no account created | Pass |
| TC-AUTH-04 | F | Duplicate email rejected | Email already registered | Register with an existing email | Message "An account with this email already exists" | Pass |
| TC-AUTH-05 | F | Password mismatch rejected | Anonymous | Enter different password and confirmation | Message "Password and confirmation do not match" | Pass |
| TC-AUTH-06 | F | Successful registration | Unique email | Complete registration form | Redirect to login with success message; student role assigned | Pass |
| TC-AUTH-07 | S | Anonymous access blocked | Not signed in | GET `/student/dashboard`, `/instructor/dashboard`, `/admin/dashboard` | Each redirects to `/login` | Pass (automated) |
| TC-AUTH-08 | S | Student blocked from admin area | Signed in as student | GET `/admin/dashboard` | HTTP 403; access denied page | Pass (automated) |
| TC-AUTH-09 | S | Instructor blocked from admin area | Signed in as instructor | GET `/admin/users` | HTTP 403 | Pass |
| TC-AUTH-10 | F | Logout invalidates session | Signed in | Click Logout, then open a protected URL | Redirect to `/login?logout`; protected URL redirects to login | Pass |
| TC-AUTH-11 | S | Disabled account cannot log in | Admin disabled the account | Attempt login | Authentication fails with error | Pass |
| TC-AUTH-12 | S | CSRF protection | Signed in | Submit a POST form without `_csrf` token | Request rejected (403) | Pass |

---

## 2. Public Pages and Catalogue

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-PUB-01 | F | Home page renders | GET `/` | HTTP 200; hero, featured courses, statistics | Pass (automated) |
| TC-PUB-02 | F | Catalogue renders | GET `/courses` | HTTP 200; published course cards | Pass (automated) |
| TC-PUB-03 | F | Search by keyword | GET `/courses?q=java` | Only matching published courses returned | Pass |
| TC-PUB-04 | F | Filter by category | GET `/courses?category=Programming` | Only courses in that category | Pass |
| TC-PUB-05 | F | Course detail | GET `/courses/{publishedId}` | HTTP 200; description, syllabus, instructor, counts | Pass |
| TC-PUB-06 | F | Unpublished course hidden | GET `/courses/{draftId}` while anonymous | 404 page | Pass |
| TC-PUB-07 | F | Unknown course | GET `/courses/999999` | 404 page | Pass |
| TC-PUB-08 | F | Certificate verification page | GET `/verify-certificate` | HTTP 200; number input form | Pass (automated) |

---

## 3. Course Lifecycle

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-CRS-01 | F | Instructor creates course | Sign in as instructor; open Create Course; submit valid form | Course saved as unpublished; appears in My Courses | Pass |
| TC-CRS-02 | F | Course validation | Submit title shorter than 5 chars and short description | Validation errors shown; course not saved | Pass |
| TC-CRS-03 | F | Instructor edits own course | Open edit form; change title/duration; save | Changes persisted; success alert | Pass |
| TC-CRS-04 | S | Instructor edits foreign course | Sign in as instructor A; POST edit for instructor B's course | HTTP 403 / error page | Pass (automated) |
| TC-CRS-05 | F | Admin publishes course | Sign in as admin; open Courses; publish draft | Course becomes visible in catalogue | Pass |
| TC-CRS-06 | F | Admin unpublishes course | Unpublish a published course | Removed from catalogue; enrolled students retain access | Pass |
| TC-CRS-07 | F | Draft hidden from catalogue | Search for a draft course | No result returned | Pass (automated) |
| TC-CRS-08 | F | Enroll in draft rejected | Attempt enrollment in unpublished course | Error "Course not found" / enrollment blocked | Pass (automated) |

---

## 4. Lessons, Materials and Progress

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-LSN-01 | F | Instructor adds lesson | Open course editor; add lesson with title/content/order; save | Lesson listed in syllabus | Pass |
| TC-LSN-02 | F | Lesson validation | Submit empty lesson title/content | Validation messages | Pass |
| TC-LSN-03 | F | Instructor edits lesson | Change title/content and save | Updated content | Pass |
| TC-LSN-04 | F | Instructor deletes lesson | Delete an unused lesson | Lesson removed; confirmation shown | Pass |
| TC-LSN-05 | F | Upload material | Upload a PDF to a course | File stored; listed with size and download link | Pass |
| TC-LSN-06 | S | Blocked file type | Upload `malware.exe` | Rejected with "not allowed" message | Pass (automated) |
| TC-LSN-07 | F | Student opens lesson | Enrolled student clicks a lesson | Lesson content rendered; completion button visible | Pass |
| TC-LSN-08 | S | Unenrolled student blocked | Non-enrolled student opens a lesson URL | Error "You are not enrolled in this course" | Pass (automated) |
| TC-LSN-09 | F | Mark lesson complete | Click "Mark complete" | Progress increases; next lesson opens | Pass |
| TC-LSN-10 | F | Progress calculation | Complete 1 of 2 lessons | Progress shows 50% | Pass (automated) |
| TC-LSN-11 | F | Course completion | Complete all published lessons | Progress 100%; status COMPLETED; completion timestamp set | Pass (automated) |

---

## 5. Quizzes

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-QZ-01 | F | Instructor creates quiz | Fill quiz form and save | Quiz stored as draft/published per checkbox | Pass |
| TC-QZ-02 | F | Add question | Add question with four options, correct option B, 5 marks | Question listed; total marks updated | Pass |
| TC-QZ-03 | F | Question validation | Submit without options or with invalid correct option | Validation errors | Pass |
| TC-QZ-04 | F | Publish quiz | Toggle publication | Quiz visible to enrolled students | Pass |
| TC-QZ-05 | F | Start attempt | Enrolled student opens quiz | Attempt created in `IN_PROGRESS` | Pass (automated) |
| TC-QZ-06 | F | Resume attempt | Reopen quiz while an attempt is in progress | The same attempt is resumed | Pass |
| TC-QZ-07 | F | Correct answer scoring | Submit the correct option | Score equals question marks; 100% | Pass (automated) |
| TC-QZ-08 | F | Wrong answer scoring | Submit an incorrect option | Score 0; answer stored as incorrect | Pass (automated) |
| TC-QZ-09 | F | Result page | Open `/student/attempts/{id}` | Score, percentage, pass/fail and answer review shown | Pass |
| TC-QZ-10 | F | Retake quiz | Submit, then retake | A new attempt is created; previous attempt retained | Pass |
| TC-QZ-11 | S | Unenrolled student cannot attempt | Non-enrolled student opens quiz | Error "not enrolled" | Pass |
| TC-QZ-12 | S | Student cannot view another student's attempt | Student A opens student B's attempt URL | Access error | Pass |

---

## 6. Assignments and Grading

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-AS-01 | F | Create assignment | Instructor submits title, description, future due date, max marks | Assignment visible to enrolled students | Pass |
| TC-AS-02 | F | Submit file | Student uploads a ZIP before the deadline | Submission stored; confirmation shown | Pass (automated) |
| TC-AS-03 | F | Replace submission | Student uploads a second file before grading | Previous file replaced; one submission remains | Pass |
| TC-AS-04 | F | Overdue submission rejected | Student submits after due date | Error "due date has passed" | Pass |
| TC-AS-05 | F | Grade submission | Instructor awards 45/50 with feedback | Grade and feedback stored; student notified | Pass (automated) |
| TC-AS-06 | F | Marks above maximum rejected | Instructor awards 25/20 | Error "cannot exceed" | Pass (automated) |
| TC-AS-07 | F | Graded submission locked | Student attempts to resubmit after grading | Error "already been graded" | Pass |
| TC-AS-08 | F | Download submission | Instructor downloads the student's file | Original file returned | Pass |
| TC-AS-09 | F | Grade book | Student opens `/student/grades` | Graded and pending items with marks shown | Pass |
| TC-AS-10 | S | Foreign instructor cannot grade | Instructor B opens instructor A's submission | 403 / ownership error | Pass |

---

## 7. Announcements and Discussions

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-DS-01 | F | Post announcement | Instructor posts title and message | Announcement visible on course page | Pass |
| TC-DS-02 | F | Create thread | Enrolled student submits a discussion thread | Thread listed with author and timestamp | Pass |
| TC-DS-03 | F | Reply to thread | Student opens thread and posts a reply | Reply appended in chronological order | Pass |
| TC-DS-04 | S | Non-participant blocked | Non-enrolled user opens the discussion URL | Access denied | Pass |
| TC-DS-05 | F | Instructor moderation | Instructor deletes a thread/reply | Content removed; list refreshed | Pass |

---

## 8. Notifications

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-NT-01 | F | Notification on enrollment | Student enrolls | New notification in bell menu | Pass |
| TC-NT-02 | F | Notification on grading | Instructor grades submission | Student notification with marks | Pass |
| TC-NT-03 | F | Notification on quiz submission | Student submits quiz | Notification with percentage | Pass |
| TC-NT-04 | F | Unread badge | Two unread notifications | Badge shows 2 | Pass |
| TC-NT-05 | F | Mark all read | Click "Mark all read" | Badge disappears; items styled as read | Pass |

---

## 9. Certificates

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-CT-01 | F | Certificate issued on completion | Complete all lessons | Exactly one certificate created; notification sent | Pass (automated) |
| TC-CT-02 | F | No duplicate certificate | Revisit a completed lesson | Still exactly one certificate | Pass |
| TC-CT-03 | F | Download PDF | Open My Certificates; click Download | `application/pdf` response; valid PDF with name/course | Pass |
| TC-CT-04 | F | Verify certificate | Enter certificate number on `/verify-certificate` | "Certificate verified" with student and course details | Pass |
| TC-CT-05 | F | Unknown certificate | Enter random number | "No certificate was found" message | Pass |
| TC-CT-06 | S | Certificate ownership | Student B requests student A's certificate download URL | Access denied | Pass |

---

## 10. Admin, Analytics and Non-Functional

| ID | Type | Title | Steps | Expected Result | Status |
| --- | --- | --- | --- | --- | --- |
| TC-AD-01 | F | User list | Admin opens `/admin/users` | All users with role/status and actions | Pass |
| TC-AD-02 | F | Create user | Admin creates instructor account | Account created; can sign in | Pass |
| TC-AD-03 | F | Toggle account | Disable then enable a student | Login blocked while disabled; restored afterwards | Pass |
| TC-AD-04 | F | Change role | Promote student to instructor | New role effective on next login | Pass |
| TC-AD-05 | S | Self-protection | Admin attempts to disable/demote self | Business error; no change | Pass |
| TC-AD-06 | F | Last admin protection | Attempt to demote the only admin | Business error | Pass |
| TC-AD-07 | F | Dashboard metrics | Open `/admin/dashboard` | Counts for users, courses, enrollments, completions, quizzes | Pass |
| TC-AD-08 | F | Analytics charts | Open `/admin/analytics` | Enrollment distribution and average progress displayed | Pass |
| TC-AD-09 | N | Responsive layout | Open catalogue at 375 px width | Cards stack; navigation collapses | Pass |
| TC-AD-10 | N | Error pages | Trigger 404 and 403 | Branded error pages with navigation | Pass |
| TC-AD-11 | N | Clean startup | Run `mvn spring-boot:run -Dspring-boot.run.profiles=dev` | Application starts; demo data seeded once | Pass |
| TC-AD-12 | N | Automated build | Run `mvn test` | 15 tests pass; build success | Pass |

---

## 11. Automated Test Traceability

| Automated test | Covers |
| --- | --- |
| `CampusLmsApplicationTests.contextLoads` | Full Spring context, JPA mappings, security configuration |
| `LmsFlowIntegrationTest.studentCompletesCourseAndReceivesCertificate` | Enrollment, progress 50/100, completion, certificate issue/download/verify |
| `LmsFlowIntegrationTest.quizIsScoredAndAttemptIsPersisted` | Attempt lifecycle, correct scoring, answer persistence |
| `LmsFlowIntegrationTest.wrongQuizAnswerScoresZero` | Incorrect scoring |
| `LmsFlowIntegrationTest.assignmentCanBeSubmittedAndGraded` | File submission, grading, feedback |
| `LmsFlowIntegrationTest.gradingAboveMaximumMarksIsRejected` | Grading boundary validation |
| `LmsFlowIntegrationTest.unenrolledStudentCannotOpenLessons` | Enrollment authorization |
| `LmsFlowIntegrationTest.anotherInstructorCannotEditTheCourse` | Course ownership authorization |
| `LmsFlowIntegrationTest.unpublishedCourseIsHiddenFromCatalogue` | Catalogue visibility and enrollment guard |
| `LmsFlowIntegrationTest.blockedFileTypesAreRejected` | Upload security |
| `PublicPagesTest.homePageRendersWithoutCourses` | Home template robustness with an empty database |
| `PublicPagesTest.catalogueAndAuthPagesRender` | Catalogue, login, registration, certificate verification |
| `PublicPagesTest.protectedPagesRedirectAnonymousUsersToLogin` | Authentication entry point for all roles |
| `PublicPagesTest.studentCanSignIn` | Form login |
| `PublicPagesTest.studentCannotOpenAdminArea` | Role-based authorization |

---

## 12. How to Reproduce

```powershell
cd campus-lms
mvn test
```

Expected: `Tests run: 15, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

For manual testing, start the application and use the demo credentials listed at the top of this document. See `docs/SETUP_AND_DEMO.md` for a guided demo script.
