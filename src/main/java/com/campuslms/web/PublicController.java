package com.campuslms.web;

import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Certificate;
import com.campuslms.model.Course;
import com.campuslms.model.Enrollment;
import com.campuslms.model.Role;
import com.campuslms.model.User;
import com.campuslms.service.CertificateService;
import com.campuslms.service.CourseService;
import com.campuslms.service.EnrollmentService;
import com.campuslms.service.InteractionService;
import com.campuslms.service.LessonService;
import com.campuslms.service.MaterialService;
import com.campuslms.service.QuizService;
import com.campuslms.service.SecurityService;
import com.campuslms.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicController {

    private final CourseService courseService;
    private final UserService userService;
    private final LessonService lessonService;
    private final MaterialService materialService;
    private final EnrollmentService enrollmentService;
    private final QuizService quizService;
    private final CertificateService certificateService;
    private final InteractionService interactionService;
    private final SecurityService securityService;

    public PublicController(CourseService courseService,
                            UserService userService,
                            LessonService lessonService,
                            MaterialService materialService,
                            EnrollmentService enrollmentService,
                            QuizService quizService,
                            CertificateService certificateService,
                            InteractionService interactionService,
                            SecurityService securityService) {
        this.courseService = courseService;
        this.userService = userService;
        this.lessonService = lessonService;
        this.materialService = materialService;
        this.enrollmentService = enrollmentService;
        this.quizService = quizService;
        this.certificateService = certificateService;
        this.interactionService = interactionService;
        this.securityService = securityService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredCourses", courseService.featuredCourses());
        model.addAttribute("publishedCourses", courseService.countPublished());
        model.addAttribute("students", userService.countByRole(Role.STUDENT));
        model.addAttribute("instructors", userService.countByRole(Role.INSTRUCTOR));
        model.addAttribute("categories", courseService.categories());
        return "home";
    }

    @GetMapping("/courses")
    public String catalog(@RequestParam(required = false) String q,
                          @RequestParam(required = false) String category,
                          Model model) {
        model.addAttribute("courses", courseService.searchPublished(q, category));
        model.addAttribute("categories", courseService.categories());
        model.addAttribute("query", q == null ? "" : q);
        model.addAttribute("selectedCategory", category == null ? "" : category);
        return "catalog";
    }

    @GetMapping("/courses/{id}")
    public String courseDetail(@PathVariable Long id, Model model) {
        User viewer = securityService.currentUser();
        Course course = courseService.getVisibleCourse(id, viewer);
        model.addAttribute("course", course);
        model.addAttribute("lessons", lessonService.publishedLessons(course));
        model.addAttribute("materials", materialService.forCourse(course));
        model.addAttribute("publishedQuizzes", quizService.publishedForCourse(course));
        model.addAttribute("studentCount", enrollmentService.countForCourse(course));
        model.addAttribute("announcementCount", interactionService.announcementCount(course));
        model.addAttribute("threadCount", interactionService.threadCount(course));

        Enrollment enrollment = null;
        Certificate certificate = null;
        if (viewer != null && viewer.getRole() == Role.STUDENT) {
            enrollment = enrollmentService.findEnrollment(course, viewer).orElse(null);
            certificate = certificateService.findForStudentAndCourse(viewer, course);
        }
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("certificate", certificate);
        model.addAttribute("isOwner", viewer != null && course.isOwnedBy(viewer));
        return "course-detail";
    }

    @GetMapping("/verify-certificate")
    public String verifyCertificate(@RequestParam(required = false) String number, Model model) {
        model.addAttribute("number", number == null ? "" : number);
        if (number != null && !number.isBlank()) {
            try {
                Certificate certificate = certificateService.verify(number);
                model.addAttribute("certificate", certificate);
            } catch (BusinessException | ResourceNotFoundException ex) {
                model.addAttribute("verifyError", ex.getMessage());
            }
        }
        return "certificate/verify";
    }
}
