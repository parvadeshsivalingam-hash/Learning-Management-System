package com.campuslms.repository;

import com.campuslms.model.AttemptStatus;
import com.campuslms.model.Quiz;
import com.campuslms.model.QuizAttempt;
import com.campuslms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByStudentOrderByStartedAtDesc(User student);

    List<QuizAttempt> findByQuizOrderBySubmittedAtDesc(Quiz quiz);

    List<QuizAttempt> findTop5ByStudentAndStatusOrderBySubmittedAtDesc(User student, AttemptStatus status);

    Optional<QuizAttempt> findFirstByQuizAndStudentAndStatusOrderByStartedAtDesc(Quiz quiz, User student, AttemptStatus status);

    Optional<QuizAttempt> findFirstByQuizAndStudentOrderByStartedAtDesc(Quiz quiz, User student);

    List<QuizAttempt> findByQuizAndStudentOrderByStartedAtDesc(Quiz quiz, User student);

    long countByStatus(AttemptStatus status);

    long countByStudent(User student);

    @Query("select count(a) from QuizAttempt a where a.quiz.course.instructor = :instructor and a.status = 'SUBMITTED'")
    long countSubmittedByInstructor(@Param("instructor") User instructor);

    @Query("select avg(a.score * 1.0 / a.totalMarks) from QuizAttempt a where a.status = 'SUBMITTED' and a.totalMarks > 0")
    Double averagePercentage();
}
