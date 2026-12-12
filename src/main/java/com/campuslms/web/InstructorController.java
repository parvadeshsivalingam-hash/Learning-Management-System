package com.campuslms.web;

import com.campuslms.dto.AnnouncementForm;
import com.campuslms.dto.AssignmentForm;
import com.campuslms.dto.CourseForm;
import com.campuslms.dto.GradeForm;
import com.campuslms.dto.LessonForm;
import com.campuslms.dto.QuestionForm;
import com.campuslms.dto.QuizForm;
import com.campuslms.exception.BusinessException;
import com.campuslms.model.Announcement;
import com.campuslms.model.Assignment;
import com.campuslms.model.AttemptStatus;
import com.campuslms.model.Course;
import com.campuslms.model.Enrollment;
import com.campuslms.model.Lesson;
import com.campuslms.model.Question;
import com.campuslms.model.Quiz;
import com.campuslms.model.QuizAttempt;
import com.campuslms.model.Role;
import com.campuslms.model.Submission;
import com.campuslms.model.User;
import com.campuslms.service.AnalyticsService;
import com.campuslms.service.AssignmentService;
import com.campuslms.service.CourseService;
import com.campuslms.service.EnrollmentService;
import com.campuslms.service.InteractionService;
import com.campuslms.service.LessonService;
import com.campuslms.service.MaterialService;
import com.campuslms.service.NotificationService;
import com.campuslms.service.QuizService;
import com.campuslms.service.SecurityService;
import com.campuslms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/instructor")
public class InstructorController {

    private final CourseService courseService;
    private final LessonService lessonService;
    private final MaterialService materialService;
    private final QuizService quizService;
    private final AssignmentService assignmentService;
    private final InteractionService interactionService;
    private final EnrollmentService enrollmentService;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final SecurityService securityService;

    public InstructorController(CourseService courseService,
                                LessonService lessonService,
                                MaterialService materialService,
                                QuizService quizService,
                                AssignmentService assignmentService,
                                InteractionService interactionService,
                                EnrollmentService enrollmentService,
                                AnalyticsService analyticsService,
                                NotificationService notificationService,
                                UserService userService,
                                SecurityService securityService) {
        this.courseService = courseService;
        this.lessonService = lessonService;
        this.materialService = materialService;
        this.quizService = quizService;
        this.assignmentService = assignmentService;
        this.interactionService = interactionService;
        this.enrollmentService = enrollmentService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
        this.userService = userService;
        this.securityService = securityService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User instructor = securityService.requireCurrentUser();
        List<Course> courses = courseService.instructorCourses(instructor);
        addCourseSummary(model, courses);
        model.addAttribute("stats", analyticsService.instructorStats(instructor));
        model.addAttribute("courses", courses);
        return "instructor/dashboard";
    }

    @GetMapping("/courses")
    public String courses(Model model) {
        User instructor = securityService.requireCurrentUser();
        List<Course> courses = courseService.instructorCourses(instructor);
        addCourseSummary(model, courses);
        model.addAttribute("courses", courses);
        return "instructor/courses";
    }

    private void addCourseSummary(Model model, List<Course> courses) {
        Map<Long, Long> lessonCounts = new LinkedHashMap<>();
        Map<Long, Long> studentCounts = new LinkedHashMap<>();
        Map<Long, Long> quizCounts = new LinkedHashMap<>();
        Map<Long, Long> assignmentCounts = new LinkedHashMap<>();
        for (Course course : courses) {
            lessonCounts.put(course.getId(), lessonService.count(course));
            studentCounts.put(course.getId(), enrollmentService.countForCourse(course));
            quizCounts.put(course.getId(), (long) quizService.forCourse(course).size());
            assignmentCounts.put(course.getId(), (long) assignmentService.forCourse(course).size());
        }
        model.addAttribute("lessonCounts", lessonCounts);
        model.addAttribute("studentCounts", studentCounts);
        model.addAttribute("quizCounts", quizCounts);
        model.addAttribute("assignmentCounts", assignmentCounts);
    }

    @GetMapping("/courses/new")
    public String newCourse(Model model) {
        model.addAttribute("courseForm", new CourseForm());
        model.addAttribute("courseId", null);
        return "instructor/course-form";
    }

    @PostMapping("/courses")
    public String createCourse(@Valid @ModelAttribute("courseForm") CourseForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("courseId", null);
            return "instructor/course-form";
        }
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.create(form, instructor);
        redirectAttributes.addFlashAttribute("success",
                "Course created as a draft. Add lessons and assessments, then request admin approval.");
        return "redirect:/instructor/courses/" + course.getId();
    }

    @GetMapping("/courses/{id}/edit")
    public String editCourse(@PathVariable Long id, Model model) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(id, instructor);
        model.addAttribute("courseId", course.getId());
        model.addAttribute("courseForm", toForm(course));
        return "instructor/course-form";
    }

    @PostMapping("/courses/{id}")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("courseForm") CourseForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("courseId", id);
            return "instructor/course-form";
        }
        User instructor = securityService.requireCurrentUser();
        courseService.update(id, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Course details updated.");
        return "redirect:/instructor/courses/" + id;
    }

    @GetMapping("/courses/{id}")
    public String manageCourse(@PathVariable Long id, Model model) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(id, instructor);
        List<Quiz> quizzes = quizService.forCourse(course);
        List<Assignment> assignments = assignmentService.forCourse(course);

        Map<Long, Long> questionCounts = new LinkedHashMap<>();
        for (Quiz quiz : quizzes) {
            questionCounts.put(quiz.getId(), quizService.questionCount(quiz));
        }
        Map<Long, Long> submissionCounts = new LinkedHashMap<>();
        Map<Long, Long> pendingCounts = new LinkedHashMap<>();
        for (Assignment assignment : assignments) {
            submissionCounts.put(assignment.getId(), assignmentService.countForAssignment(assignment));
            pendingCounts.put(assignment.getId(), assignmentService.pendingForAssignment(assignment));
        }

        model.addAttribute("course", course);
        model.addAttribute("lessons", lessonService.allLessons(course));
        model.addAttribute("materials", materialService.forCourse(course));
        model.addAttribute("quizzes", quizzes);
        model.addAttribute("questionCounts", questionCounts);
        model.addAttribute("assignments", assignments);
        model.addAttribute("submissionCounts", submissionCounts);
        model.addAttribute("pendingCounts", pendingCounts);
        model.addAttribute("announcements", interactionService.announcementsFor(course));
        model.addAttribute("enrollments", enrollmentService.forCourse(course));
        model.addAttribute("announcementForm", new AnnouncementForm());
        return "instructor/course-manage";
    }

    @PostMapping("/courses/{id}/request-publish")
    public String requestPublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(id, instructor);
        if (course.isPublished()) {
            redirectAttributes.addFlashAttribute("error", "This course is already published.");
            return "redirect:/instructor/courses/" + id;
        }
        List<User> admins = userService.findByRole(Role.ADMIN);
        notificationService.notifyAll(admins,
                "Course review requested: " + course.getTitle() + " by " + instructor.getFullName() + ".",
                "/admin/courses");
        redirectAttributes.addFlashAttribute("success",
                "Review request sent to the administrator. You will be notified after approval.");
        return "redirect:/instructor/courses/" + id;
    }

    // ------------------------------------------------------------------
    // Lessons
    // ------------------------------------------------------------------

    @GetMapping("/courses/{courseId}/lessons/new")
    public String newLesson(@PathVariable Long courseId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(courseId, instructor);
        LessonForm form = new LessonForm();
        form.setOrderIndex((int) lessonService.count(course) + 1);
        model.addAttribute("course", course);
        model.addAttribute("lessonId", null);
        model.addAttribute("lessonForm", form);
        return "instructor/lesson-form";
    }

    @PostMapping("/courses/{courseId}/lessons")
    public String createLesson(@PathVariable Long courseId,
                               @Valid @ModelAttribute("lessonForm") LessonForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(courseId, instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", course);
            model.addAttribute("lessonId", null);
            return "instructor/lesson-form";
        }
        lessonService.create(courseId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Lesson added.");
        return "redirect:/instructor/courses/" + courseId;
    }

    @GetMapping("/lessons/{lessonId}/edit")
    public String editLesson(@PathVariable Long lessonId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Lesson lesson = lessonService.getForInstructor(lessonId, instructor);
        model.addAttribute("course", lesson.getCourse());
        model.addAttribute("lessonId", lesson.getId());
        model.addAttribute("lessonForm", toForm(lesson));
        return "instructor/lesson-form";
    }

    @PostMapping("/lessons/{lessonId}")
    public String updateLesson(@PathVariable Long lessonId,
                               @Valid @ModelAttribute("lessonForm") LessonForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Lesson lesson = lessonService.getForInstructor(lessonId, instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", lesson.getCourse());
            model.addAttribute("lessonId", lessonId);
            return "instructor/lesson-form";
        }
        lessonService.update(lessonId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Lesson updated.");
        return "redirect:/instructor/courses/" + lesson.getCourse().getId();
    }

    @PostMapping("/lessons/{lessonId}/delete")
    public String deleteLesson(@PathVariable Long lessonId, RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Lesson lesson = lessonService.getForInstructor(lessonId, instructor);
        Long courseId = lesson.getCourse().getId();
        try {
            lessonService.delete(lessonId, instructor);
            redirectAttributes.addFlashAttribute("success", "Lesson deleted.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error",
                    "This lesson could not be deleted because students have already completed it.");
        }
        return "redirect:/instructor/courses/" + courseId;
    }

    // ------------------------------------------------------------------
    // Materials
    // ------------------------------------------------------------------

    @PostMapping("/courses/{courseId}/materials")
    public String uploadMaterial(@PathVariable Long courseId,
                                 @RequestParam("file") MultipartFile file,
                                 RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        try {
            materialService.upload(courseId, file, instructor);
            redirectAttributes.addFlashAttribute("success", "Study material uploaded.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/instructor/courses/" + courseId;
    }

    @PostMapping("/materials/{materialId}/delete")
    public String deleteMaterial(@PathVariable Long materialId, RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        var material = materialService.getForDownload(materialId, instructor);
        Long courseId = material.getCourse().getId();
        materialService.delete(materialId, instructor);
        redirectAttributes.addFlashAttribute("success", "Material deleted.");
        return "redirect:/instructor/courses/" + courseId;
    }

    // ------------------------------------------------------------------
    // Quizzes
    // ------------------------------------------------------------------

    @GetMapping("/courses/{courseId}/quizzes/new")
    public String newQuiz(@PathVariable Long courseId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(courseId, instructor);
        model.addAttribute("course", course);
        model.addAttribute("quizId", null);
        model.addAttribute("quizForm", new QuizForm());
        return "instructor/quiz-form";
    }

    @PostMapping("/courses/{courseId}/quizzes")
    public String createQuiz(@PathVariable Long courseId,
                             @Valid @ModelAttribute("quizForm") QuizForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(courseId, instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", course);
            model.addAttribute("quizId", null);
            return "instructor/quiz-form";
        }
        Quiz quiz = quizService.create(courseId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Quiz created. Add questions before publishing.");
        return "redirect:/instructor/quizzes/" + quiz.getId();
    }

    @GetMapping("/quizzes/{quizId}")
    public String manageQuiz(@PathVariable Long quizId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Quiz quiz = quizService.getForInstructor(quizId, instructor);
        List<QuizAttempt> attempts = quizService.attemptsForQuiz(quiz).stream()
                .filter(attempt -> attempt.getStatus() == AttemptStatus.SUBMITTED)
                .toList();
        model.addAttribute("quiz", quiz);
        model.addAttribute("course", quiz.getCourse());
        model.addAttribute("questions", quizService.questions(quiz));
        model.addAttribute("totalMarks", quizService.totalMarks(quiz));
        model.addAttribute("attempts", attempts);
        model.addAttribute("questionForm", new QuestionForm());
        return "instructor/quiz-manage";
    }

    @GetMapping("/quizzes/{quizId}/edit")
    public String editQuiz(@PathVariable Long quizId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Quiz quiz = quizService.getForInstructor(quizId, instructor);
        model.addAttribute("course", quiz.getCourse());
        model.addAttribute("quizId", quiz.getId());
        model.addAttribute("quizForm", toForm(quiz));
        return "instructor/quiz-form";
    }

    @PostMapping("/quizzes/{quizId}")
    public String updateQuiz(@PathVariable Long quizId,
                             @Valid @ModelAttribute("quizForm") QuizForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Quiz quiz = quizService.getForInstructor(quizId, instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", quiz.getCourse());
            model.addAttribute("quizId", quizId);
            return "instructor/quiz-form";
        }
        quizService.update(quizId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Quiz updated.");
        return "redirect:/instructor/quizzes/" + quizId;
    }

    @PostMapping("/quizzes/{quizId}/toggle")
    public String toggleQuiz(@PathVariable Long quizId, RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Quiz quiz = quizService.getForInstructor(quizId, instructor);
        if (!quiz.isPublished() && quizService.questionCount(quiz) == 0) {
            redirectAttributes.addFlashAttribute("error", "Add at least one question before publishing.");
            return "redirect:/instructor/quizzes/" + quizId;
        }
        quizService.togglePublished(quizId, instructor);
        redirectAttributes.addFlashAttribute("success",
                "Quiz " + (quiz.isPublished() ? "unpublished" : "published") + ".");
        return "redirect:/instructor/quizzes/" + quizId;
    }

    @GetMapping("/quizzes/{quizId}/questions/new")
    public String newQuestion(@PathVariable Long quizId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Quiz quiz = quizService.getForInstructor(quizId, instructor);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questionId", null);
        model.addAttribute("questionForm", new QuestionForm());
        return "instructor/question-form";
    }

    @PostMapping("/quizzes/{quizId}/questions")
    public String createQuestion(@PathVariable Long quizId,
                                 @Valid @ModelAttribute("questionForm") QuestionForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Quiz quiz = quizService.getForInstructor(quizId, instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("quiz", quiz);
            model.addAttribute("questionId", null);
            return "instructor/question-form";
        }
        quizService.addQuestion(quizId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Question added.");
        return "redirect:/instructor/quizzes/" + quizId;
    }

    @GetMapping("/questions/{questionId}/edit")
    public String editQuestion(@PathVariable Long questionId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Question question = quizService.questionForInstructor(questionId, instructor);
        model.addAttribute("quiz", question.getQuiz());
        model.addAttribute("questionId", questionId);
        model.addAttribute("questionForm", toForm(question));
        return "instructor/question-form";
    }

    @PostMapping("/questions/{questionId}")
    public String updateQuestion(@PathVariable Long questionId,
                                 @Valid @ModelAttribute("questionForm") QuestionForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Question question = quizService.questionForInstructor(questionId, instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("quiz", question.getQuiz());
            model.addAttribute("questionId", questionId);
            return "instructor/question-form";
        }
        quizService.updateQuestion(questionId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Question updated.");
        return "redirect:/instructor/quizzes/" + question.getQuiz().getId();
    }

    @PostMapping("/questions/{questionId}/delete")
    public String deleteQuestion(@PathVariable Long questionId, RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Question question = quizService.questionForInstructor(questionId, instructor);
        Long quizId = question.getQuiz().getId();
        quizService.deleteQuestion(questionId, instructor);
        redirectAttributes.addFlashAttribute("success", "Question deleted.");
        return "redirect:/instructor/quizzes/" + quizId;
    }

    // ------------------------------------------------------------------
    // Assignments and grading
    // ------------------------------------------------------------------

    @GetMapping("/courses/{courseId}/assignments/new")
    public String newAssignment(@PathVariable Long courseId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(courseId, instructor);
        AssignmentForm form = new AssignmentForm();
        form.setDueDate(java.time.LocalDateTime.now().plusDays(7).withHour(23).withMinute(59));
        model.addAttribute("course", course);
        model.addAttribute("assignmentId", null);
        model.addAttribute("assignmentForm", form);
        return "instructor/assignment-form";
    }

    @PostMapping("/courses/{courseId}/assignments")
    public String createAssignment(@PathVariable Long courseId,
                                   @Valid @ModelAttribute("assignmentForm") AssignmentForm form,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Course course = courseService.getOwnedCourse(courseId, instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", course);
            model.addAttribute("assignmentId", null);
            return "instructor/assignment-form";
        }
        assignmentService.create(courseId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Assignment created.");
        return "redirect:/instructor/courses/" + courseId;
    }

    @GetMapping("/assignments/{assignmentId}/edit")
    public String editAssignment(@PathVariable Long assignmentId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Assignment assignment = assignmentService.getForInstructor(assignmentId, instructor);
        model.addAttribute("course", assignment.getCourse());
        model.addAttribute("assignmentId", assignment.getId());
        model.addAttribute("assignmentForm", toForm(assignment));
        return "instructor/assignment-form";
    }

    @PostMapping("/assignments/{assignmentId}")
    public String updateAssignment(@PathVariable Long assignmentId,
                                   @Valid @ModelAttribute("assignmentForm") AssignmentForm form,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Assignment assignment = assignmentService.getForInstructor(assignmentId, instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", assignment.getCourse());
            model.addAttribute("assignmentId", assignmentId);
            return "instructor/assignment-form";
        }
        assignmentService.update(assignmentId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Assignment updated.");
        return "redirect:/instructor/courses/" + assignment.getCourse().getId();
    }

    @PostMapping("/assignments/{assignmentId}/delete")
    public String deleteAssignment(@PathVariable Long assignmentId, RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Assignment assignment = assignmentService.getForInstructor(assignmentId, instructor);
        Long courseId = assignment.getCourse().getId();
        assignmentService.delete(assignmentId, instructor);
        redirectAttributes.addFlashAttribute("success", "Assignment and its submissions were deleted.");
        return "redirect:/instructor/courses/" + courseId;
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public String submissions(@PathVariable Long assignmentId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Assignment assignment = assignmentService.getForInstructor(assignmentId, instructor);
        model.addAttribute("assignment", assignment);
        model.addAttribute("course", assignment.getCourse());
        model.addAttribute("submissions", assignmentService.submissionsForAssignment(assignment));
        return "instructor/submissions";
    }

    @GetMapping("/submissions/{submissionId}/grade")
    public String gradeForm(@PathVariable Long submissionId, Model model) {
        User instructor = securityService.requireCurrentUser();
        Submission submission = assignmentService.submissionById(submissionId);
        securityService.requireCourseOwner(submission.getAssignment().getCourse(), instructor);
        GradeForm form = new GradeForm();
        form.setMarks(submission.getMarks());
        form.setFeedback(submission.getFeedback());
        model.addAttribute("submission", submission);
        model.addAttribute("assignment", submission.getAssignment());
        model.addAttribute("gradeForm", form);
        return "instructor/grade-submission";
    }

    @PostMapping("/submissions/{submissionId}/grade")
    public String gradeSubmission(@PathVariable Long submissionId,
                                  @Valid @ModelAttribute("gradeForm") GradeForm form,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        Submission submission = assignmentService.submissionById(submissionId);
        securityService.requireCourseOwner(submission.getAssignment().getCourse(), instructor);
        if (bindingResult.hasErrors()) {
            model.addAttribute("submission", submission);
            model.addAttribute("assignment", submission.getAssignment());
            return "instructor/grade-submission";
        }
        try {
            assignmentService.grade(submissionId, form, instructor);
            redirectAttributes.addFlashAttribute("success", "Submission graded and the student was notified.");
            return "redirect:/instructor/assignments/" + submission.getAssignment().getId() + "/submissions";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("submission", submission);
            model.addAttribute("assignment", submission.getAssignment());
            return "instructor/grade-submission";
        }
    }

    // ------------------------------------------------------------------
    // Announcements
    // ------------------------------------------------------------------

    @PostMapping("/courses/{courseId}/announcements")
    public String postAnnouncement(@PathVariable Long courseId,
                                   @Valid @ModelAttribute("announcementForm") AnnouncementForm form,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Announcement title and message are required.");
            return "redirect:/instructor/courses/" + courseId;
        }
        interactionService.postAnnouncement(courseId, form, instructor);
        redirectAttributes.addFlashAttribute("success", "Announcement posted and students notified.");
        return "redirect:/instructor/courses/" + courseId;
    }

    @PostMapping("/announcements/{announcementId}/delete")
    public String deleteAnnouncement(@PathVariable Long announcementId, RedirectAttributes redirectAttributes) {
        User instructor = securityService.requireCurrentUser();
        try {
            Announcement announcement = interactionService.getAnnouncementForUser(announcementId, instructor);
            Long courseId = announcement.getCourse().getId();
            interactionService.deleteAnnouncement(announcementId, instructor);
            redirectAttributes.addFlashAttribute("success", "Announcement deleted.");
            return "redirect:/instructor/courses/" + courseId;
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/instructor/dashboard";
        }
    }

    // ------------------------------------------------------------------
    // Mapping helpers
    // ------------------------------------------------------------------

    private CourseForm toForm(Course course) {
        CourseForm form = new CourseForm();
        form.setTitle(course.getTitle());
        form.setDescription(course.getDescription());
        form.setCategory(course.getCategory());
        form.setLevel(course.getLevel());
        form.setThumbnailUrl(course.getThumbnailUrl());
        form.setDurationHours(course.getDurationHours());
        return form;
    }

    private LessonForm toForm(Lesson lesson) {
        LessonForm form = new LessonForm();
        form.setTitle(lesson.getTitle());
        form.setContent(lesson.getContent());
        form.setVideoUrl(lesson.getVideoUrl());
        form.setOrderIndex(lesson.getOrderIndex());
        form.setPublished(lesson.isPublished());
        return form;
    }

    private QuizForm toForm(Quiz quiz) {
        QuizForm form = new QuizForm();
        form.setTitle(quiz.getTitle());
        form.setDescription(quiz.getDescription());
        form.setDurationMinutes(quiz.getDurationMinutes());
        form.setPublished(quiz.isPublished());
        return form;
    }

    private QuestionForm toForm(Question question) {
        QuestionForm form = new QuestionForm();
        form.setQuestionText(question.getQuestionText());
        form.setOptionA(question.getOptionA());
        form.setOptionB(question.getOptionB());
        form.setOptionC(question.getOptionC());
        form.setOptionD(question.getOptionD());
        form.setCorrectOption(question.getCorrectOption());
        form.setMarks(question.getMarks());
        return form;
    }

    private AssignmentForm toForm(Assignment assignment) {
        AssignmentForm form = new AssignmentForm();
        form.setTitle(assignment.getTitle());
        form.setDescription(assignment.getDescription());
        form.setDueDate(assignment.getDueDate());
        form.setMaxMarks(assignment.getMaxMarks());
        return form;
    }
}
