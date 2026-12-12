package com.campuslms.service;

import com.campuslms.dto.AssignmentForm;
import com.campuslms.dto.CourseForm;
import com.campuslms.dto.GradeForm;
import com.campuslms.dto.LessonForm;
import com.campuslms.dto.QuestionForm;
import com.campuslms.dto.QuizForm;
import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.AttemptStatus;
import com.campuslms.model.Certificate;
import com.campuslms.model.Course;
import com.campuslms.model.Enrollment;
import com.campuslms.model.EnrollmentStatus;
import com.campuslms.model.Lesson;
import com.campuslms.model.Question;
import com.campuslms.model.Quiz;
import com.campuslms.model.QuizAttempt;
import com.campuslms.model.Role;
import com.campuslms.model.Submission;
import com.campuslms.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LmsFlowIntegrationTest {

    @Autowired
    private UserService userService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private LessonService lessonService;
    @Autowired
    private EnrollmentService enrollmentService;
    @Autowired
    private QuizService quizService;
    @Autowired
    private AssignmentService assignmentService;
    @Autowired
    private CertificateService certificateService;
    @Autowired
    private FileStorageService fileStorageService;

    private User instructor;
    private User student;
    private User otherStudent;

    @BeforeEach
    void setUp() {
        instructor = userService.createUser("Priya Sharma", "priya.test@campuslearn.com", "Instructor@123", Role.INSTRUCTOR);
        student = userService.createUser("Ananya Rao", "ananya.test@campuslearn.com", "Student@123", Role.STUDENT);
        otherStudent = userService.createUser("Rahul Mehta", "rahul.test@campuslearn.com", "Student@123", Role.STUDENT);
    }

    @Test
    void studentCompletesCourseAndReceivesCertificate() {
        Course course = createPublishedCourse("Java Basics", 2);

        Enrollment enrollment = enrollmentService.enroll(course.getId(), student);
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(enrollment.getProgress()).isZero();

        List<Lesson> lessons = lessonService.publishedLessons(course);
        assertThat(lessons).hasSize(2);

        enrollmentService.markLessonComplete(lessons.get(0).getId(), student);
        Enrollment halfway = enrollmentService.findEnrollment(course, student).orElseThrow();
        assertThat(halfway.getProgress()).isEqualTo(50);

        enrollmentService.markLessonComplete(lessons.get(1).getId(), student);
        Enrollment completed = enrollmentService.findEnrollment(course, student).orElseThrow();
        assertThat(completed.getProgress()).isEqualTo(100);
        assertThat(completed.getStatus()).isEqualTo(EnrollmentStatus.COMPLETED);
        assertThat(completed.getCompletedAt()).isNotNull();

        Certificate certificate = certificateService.findForStudentAndCourse(student, course);
        assertThat(certificate).isNotNull();
        assertThat(certificate.getCertificateNumber()).startsWith("CL-");
        assertThat(certificateService.generatePdf(certificate)).isNotEmpty();

        Certificate verified = certificateService.verify(certificate.getCertificateNumber().toLowerCase());
        assertThat(verified.getId()).isEqualTo(certificate.getId());
    }

    @Test
    void quizIsScoredAndAttemptIsPersisted() {
        Course course = createPublishedCourse("Spring Boot", 0);
        enrollmentService.enroll(course.getId(), student);

        Quiz quiz = createQuiz(course, true);
        Question question = addQuestion(quiz, "B", 5);

        QuizAttempt attempt = quizService.startAttempt(quiz.getId(), student);
        assertThat(attempt.getStatus()).isEqualTo(AttemptStatus.IN_PROGRESS);

        QuizAttempt submitted = quizService.submit(quiz.getId(), student,
                Map.of(question.getId(), "B"));
        assertThat(submitted.getStatus()).isEqualTo(AttemptStatus.SUBMITTED);
        assertThat(submitted.getScore()).isEqualTo(5);
        assertThat(submitted.getTotalMarks()).isEqualTo(5);
        assertThat(submitted.getPercentage()).isEqualTo(100);
        assertThat(quizService.answers(submitted)).hasSize(1);
    }

    @Test
    void wrongQuizAnswerScoresZero() {
        Course course = createPublishedCourse("Databases", 0);
        enrollmentService.enroll(course.getId(), student);

        Quiz quiz = createQuiz(course, true);
        Question question = addQuestion(quiz, "C", 10);

        quizService.startAttempt(quiz.getId(), student);
        QuizAttempt submitted = quizService.submit(quiz.getId(), student,
                Map.of(question.getId(), "A"));

        assertThat(submitted.getScore()).isZero();
        assertThat(submitted.getPercentage()).isZero();
    }

    @Test
    void assignmentCanBeSubmittedAndGraded() {
        Course course = createPublishedCourse("Web Development", 0);
        enrollmentService.enroll(course.getId(), student);

        AssignmentForm form = new AssignmentForm();
        form.setTitle("Portfolio page");
        form.setDescription("Build a responsive portfolio page with semantic HTML.");
        form.setDueDate(LocalDateTime.now().plusDays(7));
        form.setMaxMarks(50);
        var assignment = assignmentService.create(course.getId(), form, instructor);

        MockMultipartFile file = new MockMultipartFile(
                "file", "portfolio.zip", "application/zip",
                "dummy content".getBytes(StandardCharsets.UTF_8));
        Submission submission = assignmentService.submit(assignment.getId(), student, file);
        assertThat(submission.getFileName()).isEqualTo("portfolio.zip");
        assertThat(submission.isGraded()).isFalse();

        GradeForm gradeForm = new GradeForm();
        gradeForm.setMarks(45);
        gradeForm.setFeedback("Great layout and accessibility.");
        Submission graded = assignmentService.grade(submission.getId(), gradeForm, instructor);

        assertThat(graded.getMarks()).isEqualTo(45);
        assertThat(graded.getGradedAt()).isNotNull();
        assertThat(graded.getFeedback()).contains("Great layout");
    }

    @Test
    void gradingAboveMaximumMarksIsRejected() {
        Course course = createPublishedCourse("Testing", 0);
        enrollmentService.enroll(course.getId(), student);

        AssignmentForm form = new AssignmentForm();
        form.setTitle("Unit testing exercise");
        form.setDescription("Write JUnit tests for a small service class.");
        form.setDueDate(LocalDateTime.now().plusDays(3));
        form.setMaxMarks(20);
        var assignment = assignmentService.create(course.getId(), form, instructor);

        MockMultipartFile file = new MockMultipartFile(
                "file", "tests.pdf", "application/pdf", "pdf".getBytes(StandardCharsets.UTF_8));
        Submission submission = assignmentService.submit(assignment.getId(), student, file);

        GradeForm gradeForm = new GradeForm();
        gradeForm.setMarks(25);

        assertThatThrownBy(() -> assignmentService.grade(submission.getId(), gradeForm, instructor))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("cannot exceed");
    }

    @Test
    void unenrolledStudentCannotOpenLessons() {
        Course course = createPublishedCourse("Cyber Security", 1);
        Lesson lesson = lessonService.publishedLessons(course).get(0);

        assertThatThrownBy(() -> lessonService.getForStudent(lesson.getId(), otherStudent))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not enrolled");
    }

    @Test
    void anotherInstructorCannotEditTheCourse() {
        Course course = createPublishedCourse("Operating Systems", 1);
        User secondInstructor = userService.createUser(
                "Vikram Singh", "vikram.test@campuslearn.com", "Instructor@123", Role.INSTRUCTOR);

        assertThatThrownBy(() -> courseService.getOwnedCourse(course.getId(), secondInstructor))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only the course instructor");
    }

    @Test
    void unpublishedCourseIsHiddenFromCatalogue() {
        CourseForm form = new CourseForm();
        form.setTitle("Draft Course In Progress");
        form.setDescription("This course is intentionally left unpublished while it is being prepared.");
        form.setCategory("Programming");
        form.setLevel("Beginner");
        form.setDurationHours(8);
        Course draft = courseService.create(form, instructor);

        assertThat(courseService.searchPublished("Draft Course", null))
                .noneMatch(course -> course.getId().equals(draft.getId()));
        assertThatThrownBy(() -> enrollmentService.enroll(draft.getId(), student))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Course not found");
    }

    @Test
    void blockedFileTypesAreRejected() {
        MockMultipartFile executable = new MockMultipartFile(
                "file", "malware.exe", "application/octet-stream", "binary".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> fileStorageService.store(executable, "submissions"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not allowed");
    }

    private Course createPublishedCourse(String title, int lessonCount) {
        CourseForm form = new CourseForm();
        form.setTitle(title);
        form.setDescription("A complete " + title + " course with practical demonstrations and exercises.");
        form.setCategory("Programming");
        form.setLevel("Beginner");
        form.setDurationHours(12);
        Course course = courseService.create(form, instructor);

        for (int i = 1; i <= lessonCount; i++) {
            LessonForm lessonForm = new LessonForm();
            lessonForm.setTitle(title + " - Lesson " + i);
            lessonForm.setContent("Lesson content for " + title + " part " + i + ".");
            lessonForm.setOrderIndex(i);
            lessonForm.setPublished(true);
            lessonService.create(course.getId(), lessonForm, instructor);
        }
        courseService.setPublished(course.getId(), true);
        return courseService.getById(course.getId());
    }

    private Quiz createQuiz(Course course, boolean published) {
        QuizForm form = new QuizForm();
        form.setTitle(course.getTitle() + " Quiz");
        form.setDescription("Check your understanding.");
        form.setDurationMinutes(15);
        form.setPublished(published);
        return quizService.create(course.getId(), form, instructor);
    }

    private Question addQuestion(Quiz quiz, String correctOption, int marks) {
        QuestionForm form = new QuestionForm();
        form.setQuestionText("Which keyword is used for a class in Java?");
        form.setOptionA("object");
        form.setOptionB("class");
        form.setOptionC("new");
        form.setOptionD("static");
        form.setCorrectOption(correctOption);
        form.setMarks(marks);
        return quizService.addQuestion(quiz.getId(), form, instructor);
    }
}
