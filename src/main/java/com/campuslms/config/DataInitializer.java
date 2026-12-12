package com.campuslms.config;

import com.campuslms.dto.AnnouncementForm;
import com.campuslms.dto.AssignmentForm;
import com.campuslms.dto.CourseForm;
import com.campuslms.dto.LessonForm;
import com.campuslms.dto.QuestionForm;
import com.campuslms.dto.QuizForm;
import com.campuslms.dto.ReplyForm;
import com.campuslms.dto.ThreadForm;
import com.campuslms.model.Assignment;
import com.campuslms.model.Course;
import com.campuslms.model.DiscussionThread;
import com.campuslms.model.Enrollment;
import com.campuslms.model.Lesson;
import com.campuslms.model.Question;
import com.campuslms.model.Quiz;
import com.campuslms.model.Role;
import com.campuslms.model.User;
import com.campuslms.repository.CourseRepository;
import com.campuslms.repository.EnrollmentRepository;
import com.campuslms.repository.LessonRepository;
import com.campuslms.repository.UserRepository;
import com.campuslms.service.AssignmentService;
import com.campuslms.service.CourseService;
import com.campuslms.service.EnrollmentService;
import com.campuslms.service.InteractionService;
import com.campuslms.service.QuizService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final QuizService quizService;
    private final AssignmentService assignmentService;
    private final InteractionService interactionService;

    public DataInitializer(UserRepository userRepository,
                           CourseRepository courseRepository,
                           LessonRepository lessonRepository,
                           EnrollmentRepository enrollmentRepository,
                           PasswordEncoder passwordEncoder,
                           CourseService courseService,
                           EnrollmentService enrollmentService,
                           QuizService quizService,
                           AssignmentService assignmentService,
                           InteractionService interactionService) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.quizService = quizService;
        this.assignmentService = assignmentService;
        this.interactionService = interactionService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = createUser("Aarav Mehta", "admin@campuslearn.com", "Admin@123", Role.ADMIN);
        User priya = createUser("Dr. Priya Sharma", "priya@campuslearn.com", "Instructor@123", Role.INSTRUCTOR);
        User rahul = createUser("Rahul Verma", "rahul@campuslearn.com", "Instructor@123", Role.INSTRUCTOR);
        User ananya = createUser("Ananya Singh", "ananya@campuslearn.com", "Student@123", Role.STUDENT);
        User karan = createUser("Karan Patel", "karan@campuslearn.com", "Student@123", Role.STUDENT);
        User meera = createUser("Meera Iyer", "meera@campuslearn.com", "Student@123", Role.STUDENT);

        Course java = createCourse(priya, "Java & Spring Boot Full Stack",
                "Build production-ready web applications with Java, Spring Boot, Spring Data JPA, Spring Security and PostgreSQL. "
                        + "This course follows a project-based approach and ends with a deployable learning management system.",
                "Programming", "Intermediate", 48, true);
        addLessons(java,
                new String[]{
                        "Course roadmap and environment setup",
                        "Java refresher: OOP and collections",
                        "Building your first Spring Boot REST API",
                        "Spring Data JPA and PostgreSQL",
                        "Spring Security: authentication and roles",
                        "Thymeleaf templates and Bootstrap",
                        "Testing, packaging and deployment"
                },
                new String[]{
                        "Understand the project structure, install JDK 17, Maven, PostgreSQL and an IDE, then create your first Spring Boot application.",
                        "Revise classes, interfaces, inheritance, collections, streams, exceptions and modern Java features used in Spring applications.",
                        "Create controllers, services and DTOs. Learn HTTP methods, status codes, validation and exception handling.",
                        "Model entities, write repositories, configure PostgreSQL, manage relationships and use transactions correctly.",
                        "Secure the application with form login, BCrypt password hashing, role-based access control and CSRF protection.",
                        "Render dynamic pages with Thymeleaf, reusable fragments, Bootstrap components and server-side validation.",
                        "Write unit and integration tests, package a runnable JAR, configure profiles and deploy the application."
                });

        Course dsa = createCourse(priya, "Data Structures & Algorithms Essentials",
                "Master arrays, linked lists, stacks, queues, trees, graphs and the most important searching and sorting algorithms. "
                        + "Includes complexity analysis and interview-style problem solving.",
                "Computer Science", "Beginner", 36, true);
        addLessons(dsa,
                new String[]{
                        "Complexity analysis and Big-O notation",
                        "Arrays, strings and two-pointer patterns",
                        "Linked lists, stacks and queues",
                        "Trees, binary search trees and heaps",
                        "Graphs, BFS, DFS and shortest paths",
                        "Sorting and searching algorithms"
                },
                new String[]{
                        "Learn how to measure time and space complexity and compare algorithms using asymptotic notation.",
                        "Solve array and string problems using traversal, prefix sums, sliding windows and two-pointer techniques.",
                        "Implement linked lists, stacks and queues and understand where each structure is the right choice.",
                        "Build binary trees, traverse them, implement a binary search tree and use priority queues.",
                        "Represent graphs with adjacency lists and matrices, then traverse them with BFS and DFS.",
                        "Compare bubble, selection, insertion, merge, quick sort and binary search with practical examples."
                });

        Course dbms = createCourse(rahul, "Database Management Systems",
                "Learn relational database design, SQL, normalization, transactions and indexing using PostgreSQL. "
                        + "Includes hands-on schema design for a learning management system.",
                "Computer Science", "Beginner", 30, true);
        addLessons(dbms,
                new String[]{
                        "Introduction to databases and the relational model",
                        "Entity-relationship modelling",
                        "SQL: DDL, DML and joins",
                        "Normalization and functional dependencies",
                        "Transactions, ACID properties and indexing"
                },
                new String[]{
                        "Understand why databases are needed and how tables, rows, keys and relationships model real-world data.",
                        "Convert requirements into entities, attributes, relationships, cardinalities and a clean ER diagram.",
                        "Create tables, insert and update data, write joins, aggregate data and use subqueries.",
                        "Apply 1NF, 2NF, 3NF and BCNF to remove redundancy and update anomalies.",
                        "Understand transactions, isolation levels, locks and how indexes improve query performance."
                });

        Course web = createCourse(rahul, "Web Development with HTML, CSS & JavaScript",
                "Start from the fundamentals of the web and build responsive, interactive pages. "
                        + "A perfect foundation before moving to a server-side framework.",
                "Web Development", "Beginner", 24, true);
        addLessons(web,
                new String[]{
                        "How the web works: HTTP, browsers and servers",
                        "Semantic HTML and accessible forms",
                        "CSS layout: flexbox, grid and responsive design",
                        "JavaScript essentials and DOM manipulation",
                        "Fetch API and working with JSON"
                },
                new String[]{
                        "Follow a request from the browser to the server and learn the role of HTTP methods, headers and status codes.",
                        "Write semantic, accessible HTML and build forms with labels, validation and useful input types.",
                        "Create responsive layouts with flexbox, CSS grid, media queries and modern spacing systems.",
                        "Use variables, functions, arrays, objects, events and the DOM to make pages interactive.",
                        "Call backend APIs with fetch, handle async responses and render data dynamically."
                });

        Course cloud = createCourse(priya, "Cloud Computing Foundations",
                "Understand cloud service models, virtualization, deployment strategies and the shared responsibility model. "
                        + "Includes a practical introduction to deploying Spring Boot applications.",
                "Cloud", "Intermediate", 20, true);
        addLessons(cloud,
                new String[]{
                        "Cloud computing models and benefits",
                        "IaaS, PaaS and SaaS",
                        "Virtualization and containers",
                        "Deploying a Spring Boot application"
                },
                new String[]{
                        "Learn the essential characteristics of cloud computing, elasticity, scalability and pay-as-you-go pricing.",
                        "Compare infrastructure, platform and software as a service with real-world examples.",
                        "Understand virtual machines, containers and orchestration at a conceptual level.",
                        "Package a Spring Boot application, configure environment variables and deploy it to a cloud platform."
                });

        Course microservices = createCourse(rahul, "Advanced Microservices Architecture",
                "A draft course covering service discovery, API gateways, distributed tracing and event-driven communication.",
                "Programming", "Advanced", 28, false);
        addLessons(microservices,
                new String[]{
                        "Monoliths vs microservices",
                        "Service discovery and API gateways",
                        "Event-driven communication with message brokers"
                },
                new String[]{
                        "Compare architectural styles and identify when microservices are actually the right choice.",
                        "Understand how services find each other and how a gateway centralises routing and security.",
                        "Learn asynchronous communication patterns, queues, topics and eventual consistency."
                });

        // Enrollments and progress
        Enrollment ananyaJava = enrollmentService.enroll(java.getId(), ananya);
        completeLessons(ananyaJava, 4);

        Enrollment ananyaDsa = enrollmentService.enroll(dsa.getId(), ananya);
        completeLessons(ananyaDsa, 3);

        Enrollment ananyaCloud = enrollmentService.enroll(cloud.getId(), ananya);
        completeLessons(ananyaCloud, 4);

        Enrollment karanJava = enrollmentService.enroll(java.getId(), karan);
        completeLessons(karanJava, 2);

        Enrollment karanWeb = enrollmentService.enroll(web.getId(), karan);
        completeLessons(karanWeb, 1);

        Enrollment meeraDbms = enrollmentService.enroll(dbms.getId(), meera);
        completeLessons(meeraDbms, 2);

        // Quizzes
        Quiz javaQuiz = createQuiz(java, priya, "Java & Spring Boot Fundamentals",
                "A short quiz covering annotations, dependency injection, JPA, security and Thymeleaf.", 15, true);
        addQuestion(javaQuiz, "Which annotation marks the main class of a Spring Boot application?",
                "@SpringBootApplication", "@EnableAutoConfiguration", "@ComponentScan", "@RestController", "A", 2);
        addQuestion(javaQuiz, "Which interface is commonly used to access the database in Spring Data JPA?",
                "JpaRepository", "DatabaseTemplate", "EntityManagerFactory", "JdbcConnection", "A", 2);
        addQuestion(javaQuiz, "Which Spring Security component is used to hash passwords?",
                "BCryptPasswordEncoder", "PasswordHasher", "SecureEncoder", "HashService", "A", 2);
        addQuestion(javaQuiz, "What does the @Transactional annotation control?",
                "Transaction boundaries", "HTML rendering", "Dependency injection", "HTTP routing", "A", 2);
        addQuestion(javaQuiz, "Which template engine is commonly used with Spring Boot?",
                "Thymeleaf", "Handlebars", "EJS", "Blade", "A", 2);

        Quiz dsaQuiz = createQuiz(dsa, priya, "Data Structures Quick Check",
                "Test your understanding of complexity, linked lists, trees and graphs.", 10, true);
        addQuestion(dsaQuiz, "What is the average time complexity of binary search?",
                "O(log n)", "O(n)", "O(n log n)", "O(1)", "A", 2);
        addQuestion(dsaQuiz, "Which data structure follows the FIFO principle?",
                "Queue", "Stack", "Tree", "Graph", "A", 2);
        addQuestion(dsaQuiz, "Which traversal visits the root node first?",
                "Preorder", "Inorder", "Postorder", "Level order", "A", 2);
        addQuestion(dsaQuiz, "Which algorithm is used to find the shortest path in a weighted graph?",
                "Dijkstra's algorithm", "Bubble sort", "Binary search", "Quick sort", "A", 2);

        Quiz dbmsQuiz = createQuiz(dbms, rahul, "SQL & Normalization Check",
                "Practice keys, joins, normalization and transaction concepts.", 10, true);
        addQuestion(dbmsQuiz, "Which key uniquely identifies each row in a table?",
                "Primary key", "Foreign key", "Candidate key", "Composite key", "A", 2);
        addQuestion(dbmsQuiz, "Which normal form removes partial dependencies?",
                "Second normal form", "First normal form", "Third normal form", "BCNF", "A", 2);
        addQuestion(dbmsQuiz, "Which SQL clause filters rows after grouping?",
                "HAVING", "WHERE", "ORDER BY", "LIMIT", "A", 2);
        addQuestion(dbmsQuiz, "What does the I in ACID stand for?",
                "Isolation", "Integrity", "Indexing", "Iteration", "A", 2);

        Quiz draftQuiz = createQuiz(microservices, rahul, "Microservices Readiness Check",
                "Draft quiz for the upcoming microservices course.", 10, false);
        addQuestion(draftQuiz, "Which pattern hides internal services behind a single entry point?",
                "API gateway", "Singleton", "Observer", "Adapter", "A", 2);

        // One submitted attempt so analytics and result pages have demonstration data.
        submitDemoAttempt(dsaQuiz, ananya, 3);
        submitDemoAttempt(javaQuiz, ananya, 4);

        // Assignments
        createAssignment(java, "Build a Student Management REST API",
                "Create a Spring Boot REST API for students and courses. Include validation, service layer, "
                        + "JPA repositories, PostgreSQL configuration and at least five endpoints. Submit a ZIP file with source code and a short README.",
                10, 100);
        createAssignment(dsa, "Implement a Binary Search Tree",
                "Implement insert, search, delete and all three depth-first traversals. Include a short complexity analysis "
                        + "and test cases. Submit the source file or a PDF report.",
                7, 50);
        createAssignment(dbms, "Design an ER Diagram for a Library",
                "Model books, members, loans, fines and reservations. Show cardinalities and convert the ER diagram into "
                        + "a normalized relational schema in 3NF. Submit a PDF.",
                5, 40);
        createAssignment(web, "Responsive Personal Portfolio",
                "Build a responsive portfolio page using semantic HTML, CSS grid or flexbox and a small JavaScript interaction. "
                        + "Submit the HTML, CSS and JavaScript files in a ZIP archive.",
                12, 60);

        // Announcements
        announce(java, priya, "Welcome to Java & Spring Boot",
                "Welcome! Start with the environment setup lesson, then work through the Java refresher. "
                        + "Post your questions in the discussion forum. The first quiz is now available.");
        announce(java, priya, "Live doubt session on Saturday",
                "We will review Spring Data JPA relationships and database configuration this Saturday at 11:00 AM. "
                        + "Bring your questions and screenshots of any errors.");
        announce(dsa, priya, "Week 1 plan",
                "This week focuses on complexity analysis, arrays and linked lists. Complete the practice problems before the weekend.");
        announce(dbms, rahul, "ER diagram assignment released",
                "The library ER diagram assignment is available. Read the requirements carefully and submit a single PDF before the due date.");
        announce(cloud, priya, "Deployment walkthrough added",
                "A new lesson on deploying a Spring Boot application is now available. Complete all four lessons to unlock your certificate.");

        // Discussions
        DiscussionThread thread1 = createThread(java, ananya, "How do I connect Spring Boot to PostgreSQL?",
                "I have added the PostgreSQL driver and configured the datasource, but the application fails on startup. "
                        + "Should I create the database manually or can Hibernate create it?");
        reply(thread1, priya, "Create the empty database once (createdb campus_lms), then let Hibernate update the schema with "
                + "spring.jpa.hibernate.ddl-auto=update. Verify that PostgreSQL is running on port 8082 and that DB_USERNAME and DB_PASSWORD are correct.");
        reply(thread1, karan, "I also had this issue. Creating the database before the first start fixed it for me.");

        DiscussionThread thread2 = createThread(dsa, ananya, "Best way to practice recursion?",
                "I understand the theory but struggle to write recursive solutions from scratch. What practice routine worked for you?");
        reply(thread2, priya, "Start with one pattern at a time: base case, recursive call, and combine. Draw the recursion tree for "
                + "small inputs, then solve 3 to 4 problems on the same pattern before moving on.");

        DiscussionThread thread3 = createThread(dbms, meera, "Difference between 3NF and BCNF?",
                "The definitions look similar. Can someone explain the difference with a simple example?");
        reply(thread3, rahul, "3NF allows a non-trivial dependency X -> A when X is a superkey or A is prime. BCNF is stricter: "
                + "every determinant must be a superkey. A classic exception is a table where a non-key attribute determines part of a composite key.");
    }

    private User createUser(String fullName, String email, String rawPassword, Role role) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        user.setBio(role == Role.INSTRUCTOR
                ? "Passionate educator with industry experience in software engineering."
                : "Curious learner building strong foundations in computer science.");
        return userRepository.save(user);
    }

    private Course createCourse(User instructor, String title, String description, String category,
                                String level, int hours, boolean publish) {
        CourseForm form = new CourseForm();
        form.setTitle(title);
        form.setDescription(description);
        form.setCategory(category);
        form.setLevel(level);
        form.setDurationHours(hours);
        Course course = courseService.create(form, instructor);
        if (publish) {
            courseService.setPublished(course.getId(), true);
            course = courseService.getById(course.getId());
        }
        return course;
    }

    private void addLessons(Course course, String[] titles, String[] contents) {
        for (int i = 0; i < titles.length; i++) {
            LessonForm form = new LessonForm();
            form.setTitle(titles[i]);
            form.setContent(contents[i] + "\n\nKey takeaways:\n"
                    + "• Understand the core concept and where it fits in a real application.\n"
                    + "• Follow the demonstration and reproduce it in your own project.\n"
                    + "• Complete the checkpoint activity before moving to the next lesson.");
            form.setOrderIndex(i + 1);
            form.setPublished(true);
            Lesson lesson = new Lesson();
            lesson.setCourse(course);
            lesson.setTitle(form.getTitle());
            lesson.setContent(form.getContent());
            lesson.setOrderIndex(form.getOrderIndex());
            lesson.setPublished(true);
            lessonRepository.save(lesson);
        }
    }

    private void completeLessons(Enrollment enrollment, int count) {
        List<Lesson> lessons = lessonRepository
                .findByCourseAndPublishedTrueOrderByOrderIndexAsc(enrollment.getCourse());
        for (int i = 0; i < Math.min(count, lessons.size()); i++) {
            enrollmentService.markLessonComplete(lessons.get(i).getId(), enrollment.getStudent());
        }
    }

    private Quiz createQuiz(Course course, User instructor, String title, String description,
                            int minutes, boolean published) {
        QuizForm form = new QuizForm();
        form.setTitle(title);
        form.setDescription(description);
        form.setDurationMinutes(minutes);
        form.setPublished(published);
        return quizService.create(course.getId(), form, instructor);
    }

    private void addQuestion(Quiz quiz, String text, String a, String b, String c, String d,
                             String correct, int marks) {
        QuestionForm form = new QuestionForm();
        form.setQuestionText(text);
        form.setOptionA(a);
        form.setOptionB(b);
        form.setOptionC(c);
        form.setOptionD(d);
        form.setCorrectOption(correct);
        form.setMarks(marks);
        quizService.addQuestion(quiz.getId(), form, quiz.getCourse().getInstructor());
    }

    private void submitDemoAttempt(Quiz quiz, User student, int correctAnswers) {
        List<Question> questions = quizService.questions(quiz);
        Map<Long, String> answers = new LinkedHashMap<>();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            if (i < correctAnswers) {
                answers.put(question.getId(), question.getCorrectOption());
            } else {
                answers.put(question.getId(), "B".equals(question.getCorrectOption()) ? "C" : "B");
            }
        }
        quizService.startAttempt(quiz.getId(), student);
        quizService.submit(quiz.getId(), student, answers);
    }

    private void createAssignment(Course course, String title, String description, int days, int maxMarks) {
        AssignmentForm form = new AssignmentForm();
        form.setTitle(title);
        form.setDescription(description);
        form.setDueDate(LocalDateTime.now().plusDays(days).withHour(23).withMinute(59).withSecond(0).withNano(0));
        form.setMaxMarks(maxMarks);
        assignmentService.create(course.getId(), form, course.getInstructor());
    }

    private void announce(Course course, User author, String title, String message) {
        AnnouncementForm form = new AnnouncementForm();
        form.setTitle(title);
        form.setMessage(message);
        interactionService.postAnnouncement(course.getId(), form, author);
    }

    private DiscussionThread createThread(Course course, User author, String title, String body) {
        ThreadForm form = new ThreadForm();
        form.setTitle(title);
        form.setBody(body);
        return interactionService.createThread(course.getId(), form, author);
    }

    private void reply(DiscussionThread thread, User author, String body) {
        ReplyForm form = new ReplyForm();
        form.setBody(body);
        interactionService.reply(thread.getId(), form, author);
    }
}
