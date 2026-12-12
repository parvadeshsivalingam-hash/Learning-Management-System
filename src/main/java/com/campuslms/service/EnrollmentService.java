package com.campuslms.service;

import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Course;
import com.campuslms.model.Enrollment;
import com.campuslms.model.EnrollmentStatus;
import com.campuslms.model.Lesson;
import com.campuslms.model.LessonProgress;
import com.campuslms.model.User;
import com.campuslms.repository.EnrollmentRepository;
import com.campuslms.repository.LessonProgressRepository;
import com.campuslms.repository.LessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final CourseService courseService;
    private final CertificateService certificateService;
    private final NotificationService notificationService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             LessonRepository lessonRepository,
                             LessonProgressRepository lessonProgressRepository,
                             CourseService courseService,
                             CertificateService certificateService,
                             NotificationService notificationService) {
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.courseService = courseService;
        this.certificateService = certificateService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Enrollment enroll(Long courseId, User student) {
        Course course = courseService.getVisibleCourse(courseId, student);
        if (!course.isPublished()) {
            throw new BusinessException("This course is not open for enrollment yet.");
        }
        Optional<Enrollment> existing = enrollmentRepository.findByCourseAndStudent(course, student);
        if (existing.isPresent()) {
            return existing.get();
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setStudent(student);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        Enrollment saved = enrollmentRepository.save(enrollment);
        notificationService.notify(student,
                "You enrolled in " + course.getTitle() + ". Start your first lesson today!",
                "/student/courses/" + course.getId());
        return saved;
    }

    @Transactional
    public Enrollment markLessonComplete(Long lessonId, User student) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));
        if (!lesson.isPublished()) {
            throw new ResourceNotFoundException("Lesson not found.");
        }
        Enrollment enrollment = requireEnrollment(lesson.getCourse(), student);
        if (!lessonProgressRepository.existsByEnrollmentAndLesson(enrollment, lesson)) {
            LessonProgress progress = new LessonProgress();
            progress.setEnrollment(enrollment);
            progress.setLesson(lesson);
            lessonProgressRepository.save(progress);
        }

        long total = lessonRepository.countByCourseAndPublishedTrue(lesson.getCourse());
        long completed = lessonProgressRepository.countByEnrollment(enrollment);
        int percent = total == 0 ? 0 : (int) Math.round(completed * 100.0 / total);
        percent = Math.min(100, percent);
        enrollment.setProgress(percent);

        if (percent >= 100 && enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());
            enrollmentRepository.save(enrollment);
            certificateService.issueIfEligible(enrollment);
        } else {
            enrollmentRepository.save(enrollment);
        }
        return enrollment;
    }

    @Transactional(readOnly = true)
    public Enrollment requireEnrollment(Course course, User student) {
        return enrollmentRepository.findByCourseAndStudent(course, student)
                .orElseThrow(() -> new BusinessException("You are not enrolled in this course."));
    }

    @Transactional(readOnly = true)
    public Optional<Enrollment> findEnrollment(Course course, User student) {
        return enrollmentRepository.findByCourseAndStudent(course, student);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> forStudent(User student) {
        return enrollmentRepository.findByStudentOrderByEnrolledAtDesc(student);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> forCourse(Course course) {
        return enrollmentRepository.findByCourseOrderByEnrolledAtDesc(course);
    }

    @Transactional(readOnly = true)
    public Set<Long> completedLessonIds(Enrollment enrollment) {
        return lessonProgressRepository.findByEnrollment(enrollment).stream()
                .map(progress -> progress.getLesson().getId())
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public long countForCourse(Course course) {
        return enrollmentRepository.countByCourse(course);
    }

    @Transactional(readOnly = true)
    public List<User> studentsForCourse(Course course) {
        return enrollmentRepository.findByCourseOrderByEnrolledAtDesc(course).stream()
                .map(Enrollment::getStudent)
                .toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return enrollmentRepository.count();
    }

    @Transactional(readOnly = true)
    public long completedCount() {
        return enrollmentRepository.countByCompletedAtIsNotNull();
    }

    @Transactional(readOnly = true)
    public double averageProgress() {
        return enrollmentRepository.averageProgress();
    }

    @Transactional(readOnly = true)
    public long distinctStudentsForInstructor(User instructor) {
        return enrollmentRepository.countDistinctStudentsByInstructor(instructor);
    }
}
