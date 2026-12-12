package com.campuslms.web;

import com.campuslms.exception.BusinessException;
import com.campuslms.model.Assignment;
import com.campuslms.model.AttemptStatus;
import com.campuslms.model.Certificate;
import com.campuslms.model.Course;
import com.campuslms.model.Enrollment;
import com.campuslms.model.Lesson;
import com.campuslms.model.Quiz;
import com.campuslms.model.QuizAttempt;
import com.campuslms.model.Submission;
import com.campuslms.model.User;
import com.campuslms.service.AssignmentService;
import com.campuslms.service.CertificateService;
import com.campuslms.service.CourseService;
import com.campuslms.service.EnrollmentService;
import com.campuslms.service.InteractionService;
import com.campuslms.service.LessonService;
import com.campuslms.service.NotificationService;
import com.campuslms.service.QuizService;
import com.campuslms.service.SecurityService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final LessonService lessonService;
    private final QuizService quizService;
    private final AssignmentService assignmentService;
    private final CertificateService certificateService;
    private final InteractionService interactionService;
    private final NotificationService notificationService;
    private final SecurityService securityService;

    public StudentController(CourseService courseService,
                             EnrollmentService enrollmentService,
                             LessonService lessonService,
                             QuizService quizService,
                             AssignmentService assignmentService,
                             CertificateService certificateService,
                             InteractionService interactionService,
                             NotificationService notificationService,
                             SecurityService securityService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.lessonService = lessonService;
        this.quizService = quizService;
        this.assignmentService = assignmentService;
        this.certificateService = certificateService;
        this.interactionService = interactionService;
        this.notificationService = notificationService;
        this.securityService = securityService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User student = securityService.requireCurrentUser();
        List<Enrollment> enrollments = enrollmentService.forStudent(student);
        Set<Long> enrolledCourseIds = enrollments.stream()
                .map(enrollment -> enrollment.getCourse().getId())
                .collect(Collectors.toSet());

        List<Course> recommendations = courseService.publishedCourses().stream()
                .filter(course -> !enrolledCourseIds.contains(course.getId()))
                .limit(3)
                .toList();

        model.addAttribute("enrollments", enrollments);
        model.addAttribute("recommendations", recommendations);
        model.addAttribute("upcomingAssignments", assignmentService.upcomingForStudent(student, 5));
        model.addAttribute("recentAttempts", quizService.recentSubmissions(student));
        model.addAttribute("announcements", interactionService.recentAnnouncementsForStudent(student, 3));
        model.addAttribute("certificateCount", certificateService.forStudent(student).size());
        model.addAttribute("completedCourses", enrollments.stream()
                .filter(enrollment -> enrollment.getProgress() >= 100)
                .count());
        return "student/dashboard";
    }

    @GetMapping("/courses")
    public String myCourses(Model model) {
        User student = securityService.requireCurrentUser();
        model.addAttribute("enrollments", enrollmentService.forStudent(student));
        return "student/my-courses";
    }

    @GetMapping("/courses/{courseId}")
    public String courseHome(@PathVariable Long courseId, Model model) {
        User student = securityService.requireCurrentUser();
        Course course = courseService.getVisibleCourse(courseId, student);
        Enrollment enrollment = enrollmentService.requireEnrollment(course, student);
        List<Lesson> lessons = lessonService.publishedLessons(course);
        Set<Long> completed = enrollmentService.completedLessonIds(enrollment);

        List<Quiz> quizzes = quizService.publishedForCourse(course);
        Map<Long, QuizAttempt> latestAttempts = new LinkedHashMap<>();
        for (Quiz quiz : quizzes) {
            latestAttempts.put(quiz.getId(), quizService.latestAttempt(quiz, student));
        }
        Map<Long, Long> questionCounts = new LinkedHashMap<>();
        for (Quiz quiz : quizzes) {
            questionCounts.put(quiz.getId(), quizService.questionCount(quiz));
        }

        List<Assignment> assignments = assignmentService.forCourse(course);
        Map<Long, Submission> submissions = new LinkedHashMap<>();
        for (Assignment assignment : assignments) {
            submissions.put(assignment.getId(), assignmentService.submissionFor(assignment, student));
        }

        model.addAttribute("course", course);
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("lessons", lessons);
        model.addAttribute("completedLessonIds", completed);
        model.addAttribute("quizzes", quizzes);
        model.addAttribute("latestAttempts", latestAttempts);
        model.addAttribute("questionCounts", questionCounts);
        model.addAttribute("assignments", assignments);
        model.addAttribute("submissions", submissions);
        model.addAttribute("announcements", interactionService.announcementsFor(course));
        model.addAttribute("threads", interactionService.threadsFor(course, student));
        model.addAttribute("certificate", certificateService.findForStudentAndCourse(student, course));
        return "student/course";
    }

    @PostMapping("/courses/{courseId}/enroll")
    public String enroll(@PathVariable Long courseId, RedirectAttributes redirectAttributes) {
        User student = securityService.requireCurrentUser();
        Enrollment enrollment = enrollmentService.enroll(courseId, student);
        redirectAttributes.addFlashAttribute("success", "You are enrolled in " + enrollment.getCourse().getTitle() + ".");
        return "redirect:/student/courses/" + courseId;
    }

    @GetMapping("/lessons/{lessonId}")
    public String lesson(@PathVariable Long lessonId, Model model) {
        User student = securityService.requireCurrentUser();
        Lesson lesson = lessonService.getForStudent(lessonId, student);
        Course course = lesson.getCourse();
        Enrollment enrollment = enrollmentService.requireEnrollment(course, student);
        List<Lesson> lessons = lessonService.publishedLessons(course);
        Set<Long> completed = enrollmentService.completedLessonIds(enrollment);

        int index = -1;
        for (int i = 0; i < lessons.size(); i++) {
            if (lessons.get(i).getId().equals(lesson.getId())) {
                index = i;
                break;
            }
        }
        Lesson previous = index > 0 ? lessons.get(index - 1) : null;
        Lesson next = index >= 0 && index < lessons.size() - 1 ? lessons.get(index + 1) : null;

        model.addAttribute("lesson", lesson);
        model.addAttribute("course", course);
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("lessons", lessons);
        model.addAttribute("completedLessonIds", completed);
        model.addAttribute("previousLesson", previous);
        model.addAttribute("nextLesson", next);
        return "student/lesson";
    }

    @PostMapping("/lessons/{lessonId}/complete")
    public String completeLesson(@PathVariable Long lessonId, RedirectAttributes redirectAttributes) {
        User student = securityService.requireCurrentUser();
        Lesson lesson = lessonService.getForStudent(lessonId, student);
        Enrollment enrollment = enrollmentService.markLessonComplete(lessonId, student);

        List<Lesson> lessons = lessonService.publishedLessons(lesson.getCourse());
        Lesson next = null;
        boolean found = false;
        for (Lesson candidate : lessons) {
            if (found) {
                next = candidate;
                break;
            }
            if (candidate.getId().equals(lessonId)) {
                found = true;
            }
        }

        if (enrollment.getProgress() >= 100) {
            redirectAttributes.addFlashAttribute("success",
                    "Congratulations! You completed " + lesson.getCourse().getTitle()
                            + ". Your certificate is ready in My Certificates.");
            return "redirect:/student/courses/" + lesson.getCourse().getId();
        }
        redirectAttributes.addFlashAttribute("success",
                "Lesson marked complete. Course progress is now " + enrollment.getProgress() + "%.");
        return next == null
                ? "redirect:/student/courses/" + lesson.getCourse().getId()
                : "redirect:/student/lessons/" + next.getId();
    }

    @GetMapping("/quizzes/{quizId}")
    public String takeQuiz(@PathVariable Long quizId,
                           @RequestParam(defaultValue = "false") boolean retake,
                           Model model) {
        User student = securityService.requireCurrentUser();
        Quiz quiz = quizService.getForStudent(quizId, student);
        QuizAttempt latest = quizService.latestAttempt(quiz, student);

        if (latest != null && latest.getStatus() == AttemptStatus.SUBMITTED && !retake) {
            return "redirect:/student/attempts/" + latest.getId();
        }

        QuizAttempt attempt = (latest != null && latest.getStatus() == AttemptStatus.IN_PROGRESS)
                ? latest
                : quizService.startAttempt(quizId, student);

        long elapsed = Duration.between(attempt.getStartedAt(), LocalDateTime.now()).getSeconds();
        long remaining = Math.max(0, quiz.getDurationMinutes() * 60L - elapsed);

        model.addAttribute("quiz", quiz);
        model.addAttribute("attempt", attempt);
        model.addAttribute("questions", quizService.questions(quiz));
        model.addAttribute("remainingSeconds", remaining);
        model.addAttribute("course", quiz.getCourse());
        return "student/quiz";
    }

    @PostMapping("/quizzes/{quizId}/submit")
    public String submitQuiz(@PathVariable Long quizId,
                             @RequestParam Map<String, String> params,
                             RedirectAttributes redirectAttributes) {
        User student = securityService.requireCurrentUser();
        Map<Long, String> answers = new HashMap<>();
        params.forEach((key, value) -> {
            if (key.startsWith("q_")) {
                try {
                    answers.put(Long.parseLong(key.substring(2)), value);
                } catch (NumberFormatException ignored) {
                    // Ignore unrelated parameters.
                }
            }
        });
        try {
            QuizAttempt attempt = quizService.submit(quizId, student, answers);
            redirectAttributes.addFlashAttribute("success",
                    "Quiz submitted. Your score is " + attempt.getScore() + "/" + attempt.getTotalMarks()
                            + " (" + attempt.getPercentage() + "%).");
            return "redirect:/student/attempts/" + attempt.getId();
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/student/dashboard";
        }
    }

    @GetMapping("/attempts/{attemptId}")
    public String attemptResult(@PathVariable Long attemptId, Model model) {
        User student = securityService.requireCurrentUser();
        QuizAttempt attempt = quizService.getAttempt(attemptId, student);
        model.addAttribute("attempt", attempt);
        model.addAttribute("quiz", attempt.getQuiz());
        model.addAttribute("answers", quizService.answers(attempt));
        model.addAttribute("course", attempt.getQuiz().getCourse());
        return "student/quiz-result";
    }

    @GetMapping("/assignments/{assignmentId}")
    public String assignment(@PathVariable Long assignmentId, Model model) {
        User student = securityService.requireCurrentUser();
        Assignment assignment = assignmentService.getForStudent(assignmentId, student);
        model.addAttribute("assignment", assignment);
        model.addAttribute("course", assignment.getCourse());
        model.addAttribute("submission", assignmentService.submissionFor(assignment, student));
        return "student/assignment";
    }

    @PostMapping("/assignments/{assignmentId}/submit")
    public String submitAssignment(@PathVariable Long assignmentId,
                                   @RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes) {
        User student = securityService.requireCurrentUser();
        try {
            assignmentService.submit(assignmentId, student, file);
            redirectAttributes.addFlashAttribute("success", "Assignment submitted successfully.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/student/assignments/" + assignmentId;
    }

    @GetMapping("/grades")
    public String grades(Model model) {
        User student = securityService.requireCurrentUser();
        List<QuizAttempt> attempts = quizService.attemptsForStudent(student).stream()
                .filter(attempt -> attempt.getStatus() == AttemptStatus.SUBMITTED)
                .toList();
        model.addAttribute("attempts", attempts);
        model.addAttribute("submissions", assignmentService.forStudent(student));
        return "student/grades";
    }

    @GetMapping("/certificates")
    public String certificates(Model model) {
        User student = securityService.requireCurrentUser();
        model.addAttribute("certificates", certificateService.forStudent(student));
        return "student/certificates";
    }

    @GetMapping("/notifications")
    public String notifications() {
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/read-all")
    public String markAllNotificationsRead(RedirectAttributes redirectAttributes) {
        User student = securityService.requireCurrentUser();
        notificationService.markAllRead(student);
        redirectAttributes.addFlashAttribute("success", "All notifications marked as read.");
        return "redirect:/notifications";
    }
}
