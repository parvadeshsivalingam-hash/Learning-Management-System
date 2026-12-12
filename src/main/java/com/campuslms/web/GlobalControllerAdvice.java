package com.campuslms.web;

import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Notification;
import com.campuslms.model.User;
import com.campuslms.service.NotificationService;
import com.campuslms.service.SecurityService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

import java.time.Year;
import java.util.List;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final SecurityService securityService;
    private final NotificationService notificationService;

    public GlobalControllerAdvice(SecurityService securityService, NotificationService notificationService) {
        this.securityService = securityService;
        this.notificationService = notificationService;
    }

    @ModelAttribute("currentUser")
    public User currentUser() {
        return securityService.currentUser();
    }

    @ModelAttribute("unreadNotifications")
    public long unreadNotifications() {
        User user = securityService.currentUser();
        return user == null ? 0 : notificationService.unreadCount(user);
    }

    @ModelAttribute("recentNotifications")
    public List<Notification> recentNotifications() {
        User user = securityService.currentUser();
        return user == null ? List.of() : notificationService.recentForUser(user);
    }

    @ModelAttribute("currentYear")
    public int currentYear() {
        return Year.now().getValue();
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException ex) {
        ModelAndView model = new ModelAndView("error/404");
        model.addObject("message", ex.getMessage());
        model.setStatus(org.springframework.http.HttpStatus.NOT_FOUND);
        return model;
    }

    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusiness(BusinessException ex) {
        ModelAndView model = new ModelAndView("error/400");
        model.addObject("message", ex.getMessage());
        model.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST);
        return model;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied(AccessDeniedException ex) {
        ModelAndView model = new ModelAndView("error/403");
        model.addObject("message", ex.getMessage());
        model.setStatus(org.springframework.http.HttpStatus.FORBIDDEN);
        return model;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView handleUploadTooLarge(MaxUploadSizeExceededException ex) {
        ModelAndView model = new ModelAndView("error/400");
        model.addObject("message", "The uploaded file is too large. The maximum size is 20 MB.");
        model.setStatus(org.springframework.http.HttpStatus.BAD_REQUEST);
        return model;
    }
}
