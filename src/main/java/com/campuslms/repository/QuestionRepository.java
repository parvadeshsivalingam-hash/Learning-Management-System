package com.campuslms.repository;

import com.campuslms.model.Question;
import com.campuslms.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuizOrderByIdAsc(Quiz quiz);

    long countByQuiz(Quiz quiz);

    @Query("select coalesce(sum(q.marks), 0) from Question q where q.quiz = :quiz")
    int totalMarks(@Param("quiz") Quiz quiz);
}
