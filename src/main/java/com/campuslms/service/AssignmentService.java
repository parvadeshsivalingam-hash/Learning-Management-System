package com.campuslms.service;

import com.campuslms.dto.AssignmentForm;
import com.campuslms.dto.GradeForm;
import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Assignment;
import com.campuslms.model.Course;
import com.campuslms.model.Submission;
import com.campuslms.model.User;
import com.campuslms.repository.AssignmentRepository;
import com.campuslms.repository.SubmissionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final SecurityService securityService;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             SubmissionRepository submissionRepository,
                             CourseService courseService,
                             EnrollmentService enrollmentService,
                             SecurityService securityService,
                             FileStorageService fileStorageService,
                             NotificationService notificationService) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.securityService = securityService;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Assignment create(Long courseId, AssignmentForm form, User instructor) {
        Course course = courseService.getOwnedCourse(courseId, instructor);
        Assignment assignment = new Assignment();
        assignment.setCourse(course);
        applyForm(assignment, form);
        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment update(Long assignmentId, AssignmentForm form, User instructor) {
        Assignment assignment = getForInstructor(assignmentId, instructor);
        applyForm(assignment, form);
        return assignmentRepository.save(assignment);
    }

    @Transactional
    public void delete(Long assignmentId, User instructor) {
        Assignment assignment = getForInstructor(assignmentId, instructor);
        List<Submission> submissions = submissionRepository.findByAssignmentOrderBySubmittedAtDesc(assignment);
        for (Submission submission : submissions) {
            fileStorageService.delete(submission.getStoredFileName());
        }
        submissionRepository.deleteAll(submissions);
        assignmentRepository.delete(assignment);
    }

    @Transactional(readOnly = true)
    public Assignment getForInstructor(Long id, User instructor) {
        Assignment assignment = getById(id);
        securityService.requireCourseOwner(assignment.getCourse(), instructor);
        return assignment;
    }

    @Transactional(readOnly = true)
    public Assignment getForStudent(Long id, User student) {
        Assignment assignment = getById(id);
        enrollmentService.requireEnrollment(assignment.getCourse(), student);
        return assignment;
    }

    @Transactional(readOnly = true)
    public Assignment getById(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found."));
    }

    @Transactional(readOnly = true)
    public List<Assignment> forCourse(Course course) {
        return assignmentRepository.findByCourseOrderByDueDateAsc(course);
    }

    @Transactional
    public Submission submit(Long assignmentId, User student, MultipartFile file) {
        Assignment assignment = getForStudent(assignmentId, student);
        if (assignment.isOverdue()) {
            throw new BusinessException("The due date for this assignment has passed.");
        }
        Submission submission = submissionRepository.findByAssignmentAndStudent(assignment, student)
                .orElseGet(Submission::new);
        if (submission.isGraded()) {
            throw new BusinessException("Your submission has already been graded and cannot be replaced.");
        }

        FileStorageService.StoredFile stored = fileStorageService.store(file, "submissions");
        if (submission.getStoredFileName() != null) {
            fileStorageService.delete(submission.getStoredFileName());
        }
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setFileName(stored.originalName());
        submission.setStoredFileName(stored.storedName());
        submission.setContentType(stored.contentType());
        submission.setFileSize(stored.size());
        submission.setSubmittedAt(LocalDateTime.now());
        Submission saved = submissionRepository.save(submission);

        notificationService.notify(assignment.getCourse().getInstructor(),
                student.getFullName() + " submitted " + assignment.getTitle() + ".",
                "/instructor/assignments/" + assignment.getId() + "/submissions");
        return saved;
    }

    @Transactional
    public Submission grade(Long submissionId, GradeForm form, User instructor) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found."));
        securityService.requireCourseOwner(submission.getAssignment().getCourse(), instructor);
        if (form.getMarks() > submission.getAssignment().getMaxMarks()) {
            throw new BusinessException("Marks cannot exceed the assignment maximum of "
                    + submission.getAssignment().getMaxMarks() + ".");
        }
        submission.setMarks(form.getMarks());
        submission.setFeedback(form.getFeedback());
        submission.setGradedAt(LocalDateTime.now());
        submission.setGradedBy(instructor);
        Submission saved = submissionRepository.save(submission);

        notificationService.notify(submission.getStudent(),
                "Your submission for " + submission.getAssignment().getTitle() + " was graded: "
                        + saved.getMarks() + "/" + submission.getAssignment().getMaxMarks() + ".",
                "/student/grades");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Submission> submissionsForAssignment(Assignment assignment) {
        return submissionRepository.findByAssignmentOrderBySubmittedAtDesc(assignment);
    }

    @Transactional(readOnly = true)
    public Submission submissionFor(Assignment assignment, User student) {
        return submissionRepository.findByAssignmentAndStudent(assignment, student).orElse(null);
    }

    @Transactional(readOnly = true)
    public Submission getSubmissionForDownload(Long submissionId, User viewer) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found."));
        boolean owner = submission.getStudent().getId().equals(viewer.getId());
        if (!owner && !securityService.isAdmin(viewer)
                && !submission.getAssignment().getCourse().isOwnedBy(viewer)) {
            throw new BusinessException("You cannot download this submission.");
        }
        return submission;
    }

    @Transactional(readOnly = true)
    public List<Submission> forStudent(User student) {
        return submissionRepository.findByStudentOrderBySubmittedAtDesc(student);
    }

    @Transactional(readOnly = true)
    public List<Assignment> upcomingForStudent(User student, int limit) {
        List<Long> courseIds = enrollmentService.forStudent(student).stream()
                .map(enrollment -> enrollment.getCourse().getId())
                .toList();
        if (courseIds.isEmpty()) {
            return List.of();
        }
        return assignmentRepository.findUpcoming(courseIds, LocalDateTime.now(), PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public Submission submissionById(Long submissionId) {
        return submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found."));
    }

    @Transactional(readOnly = true)
    public long pendingForAssignment(Assignment assignment) {
        return submissionRepository.countByAssignmentAndMarksIsNull(assignment);
    }

    @Transactional(readOnly = true)
    public long pendingForInstructor(User instructor) {
        return submissionRepository.countPendingByInstructor(instructor);
    }

    @Transactional(readOnly = true)
    public long countForAssignment(Assignment assignment) {
        return submissionRepository.findByAssignmentOrderBySubmittedAtDesc(assignment).size();
    }

    @Transactional(readOnly = true)
    public long countForStudent(User student) {
        return submissionRepository.countByStudent(student);
    }

    private void applyForm(Assignment assignment, AssignmentForm form) {
        assignment.setTitle(form.getTitle().trim());
        assignment.setDescription(form.getDescription().trim());
        assignment.setDueDate(form.getDueDate());
        assignment.setMaxMarks(form.getMaxMarks());
    }
}
