package com.campuslms.service;

import com.campuslms.dto.CourseForm;
import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Course;
import com.campuslms.model.User;
import com.campuslms.repository.CourseRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final SecurityService securityService;

    public CourseService(CourseRepository courseRepository, SecurityService securityService) {
        this.courseRepository = courseRepository;
        this.securityService = securityService;
    }

    @Transactional(readOnly = true)
    public List<Course> searchPublished(String query, String category) {
        String q = (query == null || query.isBlank()) ? null : query.trim();
        String cat = (category == null || category.isBlank()) ? null : category.trim();
        return courseRepository.searchPublished(q, cat, Pageable.unpaged());
    }

    @Transactional(readOnly = true)
    public List<Course> publishedCourses() {
        return courseRepository.findByPublishedTrueOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Course> featuredCourses() {
        return courseRepository.findTop6ByPublishedTrueOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Course> instructorCourses(User instructor) {
        return courseRepository.findByInstructorOrderByCreatedAtDesc(instructor);
    }

    @Transactional(readOnly = true)
    public List<Course> allCourses() {
        return courseRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Course> pendingCourses() {
        return courseRepository.findByPublishedFalseOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<String> categories() {
        return courseRepository.findPublishedCategories();
    }

    @Transactional(readOnly = true)
    public Course getById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
    }

    @Transactional(readOnly = true)
    public Course getVisibleCourse(Long id, User viewer) {
        Course course = getById(id);
        if (course.isPublished() || securityService.canAccessCourse(course, viewer)) {
            return course;
        }
        throw new ResourceNotFoundException("Course not found.");
    }

    @Transactional(readOnly = true)
    public Course getOwnedCourse(Long id, User instructor) {
        Course course = getById(id);
        securityService.requireCourseOwner(course, instructor);
        return course;
    }

    @Transactional
    public Course create(CourseForm form, User instructor) {
        if (instructor == null) {
            throw new BusinessException("An instructor account is required to create a course.");
        }
        Course course = new Course();
        applyForm(course, form);
        course.setInstructor(instructor);
        course.setPublished(false);
        return courseRepository.save(course);
    }

    @Transactional
    public Course update(Long id, CourseForm form, User instructor) {
        Course course = getOwnedCourse(id, instructor);
        applyForm(course, form);
        return courseRepository.save(course);
    }

    @Transactional
    public void setPublished(Long id, boolean published) {
        Course course = getById(id);
        course.setPublished(published);
        courseRepository.save(course);
    }

    private void applyForm(Course course, CourseForm form) {
        course.setTitle(form.getTitle().trim());
        course.setDescription(form.getDescription().trim());
        course.setCategory(form.getCategory().trim());
        course.setLevel(form.getLevel());
        course.setThumbnailUrl(form.getThumbnailUrl() == null || form.getThumbnailUrl().isBlank()
                ? null : form.getThumbnailUrl().trim());
        course.setDurationHours(form.getDurationHours());
    }

    @Transactional(readOnly = true)
    public long count() {
        return courseRepository.count();
    }

    @Transactional(readOnly = true)
    public long countPublished() {
        return courseRepository.countByPublishedTrue();
    }

    @Transactional(readOnly = true)
    public long countByInstructor(User instructor) {
        return courseRepository.countByInstructor(instructor);
    }
}
