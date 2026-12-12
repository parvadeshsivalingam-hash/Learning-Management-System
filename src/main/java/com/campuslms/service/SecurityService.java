package com.campuslms.service;

import com.campuslms.model.Course;
import com.campuslms.model.Role;
import com.campuslms.model.User;
import com.campuslms.repository.EnrollmentRepository;
import com.campuslms.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class SecurityService {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public SecurityService(UserRepository userRepository, EnrollmentRepository enrollmentRepository) {
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }

    public User requireCurrentUser() {
        User user = currentUser();
        if (user == null) {
            throw new AccessDeniedException("You must be signed in to perform this action.");
        }
        return user;
    }

    public boolean isAdmin(User user) {
        return user != null && user.getRole() == Role.ADMIN;
    }

    public boolean isInstructor(User user) {
        return user != null && user.getRole() == Role.INSTRUCTOR;
    }

    public boolean isStudent(User user) {
        return user != null && user.getRole() == Role.STUDENT;
    }

    public boolean canAccessCourse(Course course, User user) {
        if (course == null || user == null) {
            return false;
        }
        if (isAdmin(user) || course.isOwnedBy(user)) {
            return true;
        }
        return enrollmentRepository.existsByCourseAndStudent(course, user);
    }

    public void requireCourseAccess(Course course, User user) {
        if (!canAccessCourse(course, user)) {
            throw new AccessDeniedException("You do not have access to this course.");
        }
    }

    public void requireCourseOwner(Course course, User user) {
        if (user == null || (!isAdmin(user) && !course.isOwnedBy(user))) {
            throw new AccessDeniedException("Only the course instructor can perform this action.");
        }
    }
}
