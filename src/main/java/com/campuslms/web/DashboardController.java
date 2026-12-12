package com.campuslms.web;

import com.campuslms.model.Role;
import com.campuslms.model.User;
import com.campuslms.service.SecurityService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final SecurityService securityService;

    public DashboardController(SecurityService securityService) {
        this.securityService = securityService;
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        User user = securityService.currentUser();
        if (user == null) {
            return "redirect:/login";
        }
        if (user.getRole() == Role.ADMIN) {
            return "redirect:/admin/dashboard";
        }
        if (user.getRole() == Role.INSTRUCTOR) {
            return "redirect:/instructor/dashboard";
        }
        return "redirect:/student/dashboard";
    }
}
