package com.campuslms.service;

import com.campuslms.dto.AdminStats;
import com.campuslms.dto.ChartPoint;
import com.campuslms.dto.InstructorStats;
import com.campuslms.model.AttemptStatus;
import com.campuslms.model.Course;
import com.campuslms.model.Enrollment;
import com.campuslms.model.Role;
import com.campuslms.model.User;
import com.campuslms.repository.AssignmentRepository;
import com.campuslms.repository.CertificateRepository;
import com.campuslms.repository.CourseRepository;
import com.campuslms.repository.DiscussionThreadRepository;
import com.campuslms.repository.EnrollmentRepository;
import com.campuslms.repository.LessonRepository;
import com.campuslms.repository.QuizAttemptRepository;
import com.campuslms.repository.QuizRepository;
import com.campuslms.repository.SubmissionRepository;
import com.campuslms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AnalyticsService {

    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final DiscussionThreadRepository threadRepository;
    private final CertificateRepository certificateRepository;

    public AnalyticsService(UserRepository userRepository,
                            CourseRepository courseRepository,
                            EnrollmentRepository enrollmentRepository,
                            LessonRepository lessonRepository,
                            QuizRepository quizRepository,
                            QuizAttemptRepository quizAttemptRepository,
                            AssignmentRepository assignmentRepository,
                            SubmissionRepository submissionRepository,
                            DiscussionThreadRepository threadRepository,
                            CertificateRepository certificateRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.threadRepository = threadRepository;
        this.certificateRepository = certificateRepository;
    }

    @Transactional(readOnly = true)
    public AdminStats adminStats() {
        return new AdminStats(
                userRepository.count(),
                userRepository.countByRole(Role.STUDENT),
                userRepository.countByRole(Role.INSTRUCTOR),
                courseRepository.count(),
                courseRepository.countByPublishedTrue(),
                courseRepository.findByPublishedFalseOrderByCreatedAtDesc().size(),
                enrollmentRepository.count(),
                enrollmentRepository.countByCompletedAtIsNotNull(),
                certificateRepository.count(),
                enrollmentRepository.averageProgress(),
                quizAttemptRepository.countByStatus(AttemptStatus.SUBMITTED),
                submissionRepository.countByMarksIsNull()
        );
    }

    @Transactional(readOnly = true)
    public InstructorStats instructorStats(User instructor) {
        List<Course> courses = courseRepository.findByInstructorOrderByCreatedAtDesc(instructor);
        long published = courses.stream().filter(Course::isPublished).count();
        return new InstructorStats(
                courses.size(),
                published,
                enrollmentRepository.countDistinctStudentsByInstructor(instructor),
                lessonRepository.countByCourseInstructor(instructor),
                quizRepository.countByCourseInstructor(instructor),
                assignmentRepository.countByCourseInstructor(instructor),
                submissionRepository.countPendingByInstructor(instructor),
                threadRepository.countByCourseInstructor(instructor),
                quizAttemptRepository.countSubmittedByInstructor(instructor)
        );
    }

    @Transactional(readOnly = true)
    public List<ChartPoint> enrollmentsByCourse() {
        List<ChartPoint> points = new ArrayList<>();
        for (Object[] row : enrollmentRepository.countGroupedByCourse()) {
            if (points.size() >= 8) {
                break;
            }
            points.add(new ChartPoint((String) row[0], (Long) row[1]));
        }
        return points;
    }

    @Transactional(readOnly = true)
    public List<ChartPoint> monthlyEnrollments() {
        YearMonth current = YearMonth.now();
        Map<YearMonth, Long> counts = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            counts.put(current.minusMonths(i), 0L);
        }
        for (Enrollment enrollment : enrollmentRepository.findAllByOrderByEnrolledAtAsc()) {
            if (enrollment.getEnrolledAt() == null) {
                continue;
            }
            YearMonth month = YearMonth.from(enrollment.getEnrolledAt());
            if (counts.containsKey(month)) {
                counts.put(month, counts.get(month) + 1);
            }
        }
        List<ChartPoint> points = new ArrayList<>();
        counts.forEach((month, value) -> points.add(new ChartPoint(month.format(MONTH_LABEL), value)));
        return points;
    }

    @Transactional(readOnly = true)
    public double completionRate() {
        long total = enrollmentRepository.count();
        if (total == 0) {
            return 0;
        }
        return enrollmentRepository.countByCompletedAtIsNotNull() * 100.0 / total;
    }

    @Transactional(readOnly = true)
    public double averageQuizPercentage() {
        Double average = quizAttemptRepository.averagePercentage();
        return average == null ? 0 : average * 100.0;
    }
}
