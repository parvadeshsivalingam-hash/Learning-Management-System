package com.campuslms.web;

import com.campuslms.model.User;
import com.campuslms.service.NotificationService;
import com.campuslms.service.SecurityService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificationController {

    private final NotificationService notificationService;
    private final SecurityService securityService;

    public NotificationController(NotificationService notificationService, SecurityService securityService) {
        this.notificationService = notificationService;
        this.securityService = securityService;
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {
        User user = securityService.requireCurrentUser();
        model.addAttribute("notifications", notificationService.forUser(user));
        return "notifications";
    }

    @PostMapping("/notifications/read-all")
    public String markAllRead(RedirectAttributes redirectAttributes) {
        User user = securityService.requireCurrentUser();
        notificationService.markAllRead(user);
        redirectAttributes.addFlashAttribute("success", "All notifications marked as read.");
        return "redirect:/notifications";
    }
}
