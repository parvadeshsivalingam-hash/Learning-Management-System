package com.campuslms.service;

import com.campuslms.dto.AnnouncementForm;
import com.campuslms.dto.ReplyForm;
import com.campuslms.dto.ThreadForm;
import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Announcement;
import com.campuslms.model.Course;
import com.campuslms.model.DiscussionReply;
import com.campuslms.model.DiscussionThread;
import com.campuslms.model.Enrollment;
import com.campuslms.model.User;
import com.campuslms.repository.AnnouncementRepository;
import com.campuslms.repository.DiscussionReplyRepository;
import com.campuslms.repository.DiscussionThreadRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InteractionService {

    private final AnnouncementRepository announcementRepository;
    private final DiscussionThreadRepository threadRepository;
    private final DiscussionReplyRepository replyRepository;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final SecurityService securityService;
    private final NotificationService notificationService;

    public InteractionService(AnnouncementRepository announcementRepository,
                              DiscussionThreadRepository threadRepository,
                              DiscussionReplyRepository replyRepository,
                              CourseService courseService,
                              EnrollmentService enrollmentService,
                              SecurityService securityService,
                              NotificationService notificationService) {
        this.announcementRepository = announcementRepository;
        this.threadRepository = threadRepository;
        this.replyRepository = replyRepository;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.securityService = securityService;
        this.notificationService = notificationService;
    }

    // ------------------------------------------------------------------
    // Announcements
    // ------------------------------------------------------------------

    @Transactional
    public Announcement postAnnouncement(Long courseId, AnnouncementForm form, User author) {
        Course course = courseService.getById(courseId);
        securityService.requireCourseOwner(course, author);
        Announcement announcement = new Announcement();
        announcement.setCourse(course);
        announcement.setAuthor(author);
        announcement.setTitle(form.getTitle().trim());
        announcement.setMessage(form.getMessage().trim());
        Announcement saved = announcementRepository.save(announcement);

        List<User> students = enrollmentService.forCourse(course).stream()
                .map(Enrollment::getStudent)
                .toList();
        notificationService.notifyAll(students,
                "New announcement in " + course.getTitle() + ": " + announcement.getTitle(),
                "/student/courses/" + course.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Announcement> announcementsFor(Course course) {
        return announcementRepository.findByCourseOrderByCreatedAtDesc(course);
    }

    @Transactional(readOnly = true)
    public List<Announcement> recentAnnouncementsForStudent(User student, int limit) {
        List<Long> courseIds = enrollmentService.forStudent(student).stream()
                .map(enrollment -> enrollment.getCourse().getId())
                .toList();
        if (courseIds.isEmpty()) {
            return List.of();
        }
        return announcementRepository.findForCourseIds(courseIds, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public Announcement getAnnouncementForUser(Long id, User user) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found."));
        boolean author = announcement.getAuthor().getId().equals(user.getId());
        if (!author && !securityService.isAdmin(user)
                && !announcement.getCourse().isOwnedBy(user)) {
            throw new BusinessException("You cannot access this announcement.");
        }
        return announcement;
    }

    @Transactional
    public void deleteAnnouncement(Long id, User user) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found."));
        boolean author = announcement.getAuthor().getId().equals(user.getId());
        if (!author && !securityService.isAdmin(user)
                && !announcement.getCourse().isOwnedBy(user)) {
            throw new BusinessException("You cannot delete this announcement.");
        }
        announcementRepository.delete(announcement);
    }

    @Transactional(readOnly = true)
    public long announcementCount(Course course) {
        return announcementRepository.countByCourse(course);
    }

    // ------------------------------------------------------------------
    // Discussion forum
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<DiscussionThread> threadsFor(Course course, User viewer) {
        securityService.requireCourseAccess(course, viewer);
        return threadRepository.findByCourseOrderByCreatedAtDesc(course);
    }

    @Transactional(readOnly = true)
    public List<DiscussionThread> recentThreadsForStudent(User student, int limit) {
        List<Long> courseIds = enrollmentService.forStudent(student).stream()
                .map(enrollment -> enrollment.getCourse().getId())
                .toList();
        if (courseIds.isEmpty()) {
            return List.of();
        }
        return threadRepository.findForCourseIds(courseIds, PageRequest.of(0, limit));
    }

    @Transactional
    public DiscussionThread createThread(Long courseId, ThreadForm form, User author) {
        Course course = courseService.getById(courseId);
        securityService.requireCourseAccess(course, author);
        DiscussionThread thread = new DiscussionThread();
        thread.setCourse(course);
        thread.setAuthor(author);
        thread.setTitle(form.getTitle().trim());
        thread.setBody(form.getBody().trim());
        DiscussionThread saved = threadRepository.save(thread);

        notificationService.notify(course.getInstructor(),
                author.getFullName() + " started a discussion in " + course.getTitle() + ": " + thread.getTitle(),
                "/courses/" + course.getId() + "/discussions/" + saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public DiscussionThread getThread(Long threadId, User viewer) {
        DiscussionThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResourceNotFoundException("Discussion thread not found."));
        securityService.requireCourseAccess(thread.getCourse(), viewer);
        return thread;
    }

    @Transactional(readOnly = true)
    public List<DiscussionReply> repliesFor(DiscussionThread thread) {
        return replyRepository.findByThreadOrderByCreatedAtAsc(thread);
    }

    @Transactional(readOnly = true)
    public long replyCount(DiscussionThread thread) {
        return replyRepository.countByThread(thread);
    }

    @Transactional
    public DiscussionReply reply(Long threadId, ReplyForm form, User author) {
        DiscussionThread thread = getThread(threadId, author);
        DiscussionReply reply = new DiscussionReply();
        reply.setThread(thread);
        reply.setAuthor(author);
        reply.setBody(form.getBody().trim());
        DiscussionReply saved = replyRepository.save(reply);

        if (!thread.getAuthor().getId().equals(author.getId())) {
            notificationService.notify(thread.getAuthor(),
                    author.getFullName() + " replied to your discussion: " + thread.getTitle(),
                    "/courses/" + thread.getCourse().getId() + "/discussions/" + thread.getId());
        }
        if (!thread.getCourse().getInstructor().getId().equals(author.getId())) {
            notificationService.notify(thread.getCourse().getInstructor(),
                    author.getFullName() + " replied in " + thread.getCourse().getTitle() + ": " + thread.getTitle(),
                    "/courses/" + thread.getCourse().getId() + "/discussions/" + thread.getId());
        }
        return saved;
    }

    @Transactional
    public void deleteThread(Long threadId, User user) {
        DiscussionThread thread = getThread(threadId, user);
        boolean author = thread.getAuthor().getId().equals(user.getId());
        if (!author && !securityService.isAdmin(user)
                && !thread.getCourse().isOwnedBy(user)) {
            throw new BusinessException("You cannot delete this discussion.");
        }
        replyRepository.deleteAll(replyRepository.findByThreadOrderByCreatedAtAsc(thread));
        threadRepository.delete(thread);
    }

    @Transactional(readOnly = true)
    public long threadCount(Course course) {
        return threadRepository.countByCourse(course);
    }
}
