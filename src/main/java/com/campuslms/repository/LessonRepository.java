package com.campuslms.repository;

import com.campuslms.model.Course;
import com.campuslms.model.Lesson;
import com.campuslms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseOrderByOrderIndexAsc(Course course);

    List<Lesson> findByCourseAndPublishedTrueOrderByOrderIndexAsc(Course course);

    Optional<Lesson> findByIdAndCourse(Long id, Course course);

    long countByCourse(Course course);

    long countByCourseAndPublishedTrue(Course course);

    @Query("select count(l) from Lesson l where l.course.instructor = :instructor")
    long countByCourseInstructor(@Param("instructor") User instructor);
}
