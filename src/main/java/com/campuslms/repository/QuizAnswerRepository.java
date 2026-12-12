package com.campuslms.repository;

import com.campuslms.model.QuizAnswer;
import com.campuslms.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Long> {

    List<QuizAnswer> findByAttemptOrderByQuestionIdAsc(QuizAttempt attempt);
}
