package com.campuslms.service;

import com.campuslms.dto.LessonForm;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Course;
import com.campuslms.model.Lesson;
import com.campuslms.model.User;
import com.campuslms.repository.LessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final SecurityService securityService;

    public LessonService(LessonRepository lessonRepository,
                         CourseService courseService,
                         EnrollmentService enrollmentService,
                         SecurityService securityService) {
        this.lessonRepository = lessonRepository;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.securityService = securityService;
    }

    @Transactional(readOnly = true)
    public List<Lesson> publishedLessons(Course course) {
        return lessonRepository.findByCourseAndPublishedTrueOrderByOrderIndexAsc(course);
    }

    @Transactional(readOnly = true)
    public List<Lesson> allLessons(Course course) {
        return lessonRepository.findByCourseOrderByOrderIndexAsc(course);
    }

    @Transactional(readOnly = true)
    public Lesson getForStudent(Long lessonId, User student) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));
        if (!lesson.isPublished()) {
            throw new ResourceNotFoundException("Lesson not found.");
        }
        enrollmentService.requireEnrollment(lesson.getCourse(), student);
        return lesson;
    }

    @Transactional(readOnly = true)
    public Lesson getForInstructor(Long lessonId, User instructor) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));
        securityService.requireCourseOwner(lesson.getCourse(), instructor);
        return lesson;
    }

    @Transactional
    public Lesson create(Long courseId, LessonForm form, User instructor) {
        Course course = courseService.getOwnedCourse(courseId, instructor);
        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        applyForm(lesson, form);
        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson update(Long lessonId, LessonForm form, User instructor) {
        Lesson lesson = getForInstructor(lessonId, instructor);
        applyForm(lesson, form);
        return lessonRepository.save(lesson);
    }

    @Transactional
    public void delete(Long lessonId, User instructor) {
        Lesson lesson = getForInstructor(lessonId, instructor);
        lessonRepository.delete(lesson);
    }

    @Transactional(readOnly = true)
    public long count(Course course) {
        return lessonRepository.countByCourse(course);
    }

    @Transactional(readOnly = true)
    public long publishedCount(Course course) {
        return lessonRepository.countByCourseAndPublishedTrue(course);
    }

    private void applyForm(Lesson lesson, LessonForm form) {
        lesson.setTitle(form.getTitle().trim());
        lesson.setContent(form.getContent().trim());
        lesson.setVideoUrl(form.getVideoUrl() == null || form.getVideoUrl().isBlank()
                ? null : form.getVideoUrl().trim());
        lesson.setOrderIndex(form.getOrderIndex());
        lesson.setPublished(form.isPublished());
    }
}
