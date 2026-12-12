package com.campuslms.service;

import com.campuslms.dto.QuestionForm;
import com.campuslms.dto.QuizForm;
import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.AttemptStatus;
import com.campuslms.model.Course;
import com.campuslms.model.Question;
import com.campuslms.model.Quiz;
import com.campuslms.model.QuizAnswer;
import com.campuslms.model.QuizAttempt;
import com.campuslms.model.User;
import com.campuslms.repository.QuestionRepository;
import com.campuslms.repository.QuizAnswerRepository;
import com.campuslms.repository.QuizAttemptRepository;
import com.campuslms.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAnswerRepository answerRepository;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final SecurityService securityService;
    private final NotificationService notificationService;

    public QuizService(QuizRepository quizRepository,
                       QuestionRepository questionRepository,
                       QuizAttemptRepository attemptRepository,
                       QuizAnswerRepository answerRepository,
                       CourseService courseService,
                       EnrollmentService enrollmentService,
                       SecurityService securityService,
                       NotificationService notificationService) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.securityService = securityService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Quiz create(Long courseId, QuizForm form, User instructor) {
        Course course = courseService.getOwnedCourse(courseId, instructor);
        Quiz quiz = new Quiz();
        quiz.setCourse(course);
        applyForm(quiz, form);
        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz update(Long quizId, QuizForm form, User instructor) {
        Quiz quiz = getForInstructor(quizId, instructor);
        applyForm(quiz, form);
        return quizRepository.save(quiz);
    }

    @Transactional
    public void togglePublished(Long quizId, User instructor) {
        Quiz quiz = getForInstructor(quizId, instructor);
        quiz.setPublished(!quiz.isPublished());
        quizRepository.save(quiz);
    }

    @Transactional(readOnly = true)
    public Quiz getForInstructor(Long quizId, User instructor) {
        Quiz quiz = getById(quizId);
        securityService.requireCourseOwner(quiz.getCourse(), instructor);
        return quiz;
    }

    @Transactional(readOnly = true)
    public Quiz getForStudent(Long quizId, User student) {
        Quiz quiz = getById(quizId);
        if (!quiz.isPublished() && !securityService.isAdmin(student) && !quiz.getCourse().isOwnedBy(student)) {
            throw new ResourceNotFoundException("Quiz not found.");
        }
        if (securityService.isStudent(student)) {
            enrollmentService.requireEnrollment(quiz.getCourse(), student);
        }
        return quiz;
    }

    @Transactional(readOnly = true)
    public Quiz getById(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
    }

    @Transactional(readOnly = true)
    public List<Quiz> forCourse(Course course) {
        return quizRepository.findByCourseOrderByCreatedAtDesc(course);
    }

    @Transactional(readOnly = true)
    public List<Quiz> publishedForCourse(Course course) {
        return quizRepository.findByCourseAndPublishedTrueOrderByCreatedAtDesc(course);
    }

    @Transactional(readOnly = true)
    public List<Question> questions(Quiz quiz) {
        return questionRepository.findByQuizOrderByIdAsc(quiz);
    }

    @Transactional(readOnly = true)
    public long questionCount(Quiz quiz) {
        return questionRepository.countByQuiz(quiz);
    }

    @Transactional(readOnly = true)
    public int totalMarks(Quiz quiz) {
        return questionRepository.totalMarks(quiz);
    }

    @Transactional(readOnly = true)
    public Question questionForInstructor(Long questionId, User instructor) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found."));
        securityService.requireCourseOwner(question.getQuiz().getCourse(), instructor);
        return question;
    }

    @Transactional
    public Question addQuestion(Long quizId, QuestionForm form, User instructor) {
        Quiz quiz = getForInstructor(quizId, instructor);
        Question question = new Question();
        question.setQuiz(quiz);
        applyQuestion(question, form);
        return questionRepository.save(question);
    }

    @Transactional
    public Question updateQuestion(Long questionId, QuestionForm form, User instructor) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found."));
        securityService.requireCourseOwner(question.getQuiz().getCourse(), instructor);
        applyQuestion(question, form);
        return questionRepository.save(question);
    }

    @Transactional
    public void deleteQuestion(Long questionId, User instructor) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found."));
        securityService.requireCourseOwner(question.getQuiz().getCourse(), instructor);
        questionRepository.delete(question);
    }

    @Transactional
    public QuizAttempt startAttempt(Long quizId, User student) {
        Quiz quiz = getForStudent(quizId, student);
        int total = totalMarks(quiz);
        if (total <= 0) {
            throw new BusinessException("This quiz does not have any questions yet.");
        }
        return attemptRepository
                .findFirstByQuizAndStudentAndStatusOrderByStartedAtDesc(quiz, student, AttemptStatus.IN_PROGRESS)
                .orElseGet(() -> {
                    QuizAttempt attempt = new QuizAttempt();
                    attempt.setQuiz(quiz);
                    attempt.setStudent(student);
                    attempt.setTotalMarks(total);
                    attempt.setStatus(AttemptStatus.IN_PROGRESS);
                    return attemptRepository.save(attempt);
                });
    }

    @Transactional
    public QuizAttempt submit(Long quizId, User student, Map<Long, String> answers) {
        Quiz quiz = getForStudent(quizId, student);
        QuizAttempt attempt = attemptRepository
                .findFirstByQuizAndStudentAndStatusOrderByStartedAtDesc(quiz, student, AttemptStatus.IN_PROGRESS)
                .orElseThrow(() -> new BusinessException("No active quiz attempt was found. Please start the quiz again."));

        List<Question> questions = questions(quiz);
        int score = 0;
        for (Question question : questions) {
            String selected = normalizeOption(answers.get(question.getId()));
            boolean correct = selected != null && selected.equals(question.getCorrectOption());
            if (correct) {
                score += question.getMarks();
            }
            QuizAnswer answer = new QuizAnswer();
            answer.setAttempt(attempt);
            answer.setQuestion(question);
            answer.setSelectedOption(selected);
            answer.setCorrect(correct);
            answerRepository.save(answer);
        }

        attempt.setScore(score);
        attempt.setTotalMarks(questions.stream().mapToInt(Question::getMarks).sum());
        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(LocalDateTime.now());
        attemptRepository.save(attempt);

        notificationService.notify(student,
                "Quiz submitted: " + quiz.getTitle() + ". You scored " + attempt.getPercentage() + "%.",
                "/student/attempts/" + attempt.getId());
        return attempt;
    }

    @Transactional(readOnly = true)
    public QuizAttempt getAttempt(Long attemptId, User viewer) {
        QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found."));
        boolean owner = attempt.getStudent().getId().equals(viewer.getId());
        if (!owner && !securityService.isAdmin(viewer)
                && !attempt.getQuiz().getCourse().isOwnedBy(viewer)) {
            throw new BusinessException("You cannot view this quiz attempt.");
        }
        return attempt;
    }

    @Transactional(readOnly = true)
    public List<QuizAnswer> answers(QuizAttempt attempt) {
        return answerRepository.findByAttemptOrderByQuestionIdAsc(attempt);
    }

    @Transactional(readOnly = true)
    public List<QuizAttempt> attemptsForStudent(User student) {
        return attemptRepository.findByStudentOrderByStartedAtDesc(student);
    }

    @Transactional(readOnly = true)
    public List<QuizAttempt> recentSubmissions(User student) {
        return attemptRepository.findTop5ByStudentAndStatusOrderBySubmittedAtDesc(student, AttemptStatus.SUBMITTED);
    }

    @Transactional(readOnly = true)
    public List<QuizAttempt> attemptsForQuiz(Quiz quiz) {
        return attemptRepository.findByQuizOrderBySubmittedAtDesc(quiz);
    }

    @Transactional(readOnly = true)
    public QuizAttempt latestAttempt(Quiz quiz, User student) {
        return attemptRepository.findFirstByQuizAndStudentOrderByStartedAtDesc(quiz, student).orElse(null);
    }

    @Transactional(readOnly = true)
    public long submittedCount() {
        return attemptRepository.countByStatus(AttemptStatus.SUBMITTED);
    }

    @Transactional(readOnly = true)
    public long submittedCountForInstructor(User instructor) {
        return attemptRepository.countSubmittedByInstructor(instructor);
    }

    @Transactional(readOnly = true)
    public double averagePercentage() {
        Double average = attemptRepository.averagePercentage();
        return average == null ? 0 : average * 100.0;
    }

    private String normalizeOption(String option) {
        if (option == null) {
            return null;
        }
        String normalized = option.trim().toUpperCase(Locale.ROOT);
        return normalized.matches("[A-D]") ? normalized : null;
    }

    private void applyForm(Quiz quiz, QuizForm form) {
        quiz.setTitle(form.getTitle().trim());
        quiz.setDescription(form.getDescription());
        quiz.setDurationMinutes(form.getDurationMinutes());
        quiz.setPublished(form.isPublished());
    }

    private void applyQuestion(Question question, QuestionForm form) {
        question.setQuestionText(form.getQuestionText().trim());
        question.setOptionA(form.getOptionA().trim());
        question.setOptionB(form.getOptionB().trim());
        question.setOptionC(form.getOptionC().trim());
        question.setOptionD(form.getOptionD().trim());
        question.setCorrectOption(form.getCorrectOption());
        question.setMarks(form.getMarks());
    }
}
