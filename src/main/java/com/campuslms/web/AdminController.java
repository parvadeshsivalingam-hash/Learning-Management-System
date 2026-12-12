package com.campuslms.web;

import com.campuslms.dto.AdminStats;
import com.campuslms.dto.AdminUserForm;
import com.campuslms.dto.ChartPoint;
import com.campuslms.exception.BusinessException;
import com.campuslms.model.Course;
import com.campuslms.model.Role;
import com.campuslms.model.User;
import com.campuslms.service.AnalyticsService;
import com.campuslms.service.CourseService;
import com.campuslms.service.EnrollmentService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AnalyticsService analyticsService;
    private final SecurityService securityService;

    public AdminController(UserService userService,
                           CourseService courseService,
                           EnrollmentService enrollmentService,
                           AnalyticsService analyticsService,
                           SecurityService securityService) {
        this.userService = userService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.analyticsService = analyticsService;
        this.securityService = securityService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        AdminStats stats = analyticsService.adminStats();
        model.addAttribute("stats", stats);
        model.addAttribute("pendingCourses", courseService.pendingCourses());
        model.addAttribute("recentUsers", userService.findAll().stream().limit(5).toList());
        model.addAttribute("recentCourses", courseService.allCourses().stream().limit(5).toList());
        model.addAttribute("completionRate", analyticsService.completionRate());
        model.addAttribute("averageQuiz", analyticsService.averageQuizPercentage());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @GetMapping("/users/new")
    public String newUser(Model model) {
        model.addAttribute("userForm", new AdminUserForm());
        model.addAttribute("roles", Role.values());
        return "admin/user-form";
    }

    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute("userForm") AdminUserForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Role.values());
            return "admin/user-form";
        }
        try {
            User user = userService.createFromAdminForm(form);
            redirectAttributes.addFlashAttribute("success",
                    user.getFullName() + " was added as " + user.getRoleLabel() + ".");
            return "redirect:/admin/users";
        } catch (BusinessException ex) {
            bindingResult.rejectValue("email", "email.exists", ex.getMessage());
            model.addAttribute("roles", Role.values());
            return "admin/user-form";
        }
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User admin = securityService.requireCurrentUser();
        try {
            userService.toggleEnabled(id, admin);
            redirectAttributes.addFlashAttribute("success", "Account status updated.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam Role role,
                             RedirectAttributes redirectAttributes) {
        User admin = securityService.requireCurrentUser();
        try {
            userService.changeRole(id, role, admin);
            redirectAttributes.addFlashAttribute("success", "User role updated.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/courses")
    public String courses(Model model) {
        List<Course> courses = courseService.allCourses();
        Map<Long, Long> enrollmentCounts = new LinkedHashMap<>();
        for (Course course : courses) {
            enrollmentCounts.put(course.getId(), enrollmentService.countForCourse(course));
        }
        model.addAttribute("courses", courses);
        model.addAttribute("enrollmentCounts", enrollmentCounts);
        return "admin/courses";
    }

    @PostMapping("/courses/{id}/publish")
    public String publish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Course course = courseService.getById(id);
        courseService.setPublished(id, true);
        redirectAttributes.addFlashAttribute("success", course.getTitle() + " is now published.");
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/{id}/unpublish")
    public String unpublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Course course = courseService.getById(id);
        courseService.setPublished(id, false);
        redirectAttributes.addFlashAttribute("success", course.getTitle() + " was moved back to draft.");
        return "redirect:/admin/courses";
    }

    @GetMapping("/analytics")
    public String analytics(Model model) {
        AdminStats stats = analyticsService.adminStats();
        List<ChartPoint> courseEnrollments = analyticsService.enrollmentsByCourse();
        List<ChartPoint> monthly = analyticsService.monthlyEnrollments();

        model.addAttribute("stats", stats);
        model.addAttribute("courseLabels", courseEnrollments.stream().map(ChartPoint::label).toList());
        model.addAttribute("courseValues", courseEnrollments.stream().map(ChartPoint::value).toList());
        model.addAttribute("monthLabels", monthly.stream().map(ChartPoint::label).toList());
        model.addAttribute("monthValues", monthly.stream().map(ChartPoint::value).toList());
        model.addAttribute("completionRate", analyticsService.completionRate());
        model.addAttribute("averageQuiz", analyticsService.averageQuizPercentage());
        return "admin/analytics";
    }
}
