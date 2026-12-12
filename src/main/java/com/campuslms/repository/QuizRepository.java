package com.campuslms.repository;

import com.campuslms.model.Course;
import com.campuslms.model.Quiz;
import com.campuslms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByCourseOrderByCreatedAtDesc(Course course);

    List<Quiz> findByCourseAndPublishedTrueOrderByCreatedAtDesc(Course course);

    long countByCourse(Course course);

    long countByCourseAndPublishedTrue(Course course);

    @Query("select count(q) from Quiz q where q.course.instructor = :instructor")
    long countByCourseInstructor(@Param("instructor") User instructor);

    @Query("select count(q) from Quiz q where q.course.instructor = :instructor and q.published = true")
    long countPublishedByCourseInstructor(@Param("instructor") User instructor);
}
