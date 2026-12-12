package com.campuslms.repository;

import com.campuslms.model.Enrollment;
import com.campuslms.model.Lesson;
import com.campuslms.model.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    List<LessonProgress> findByEnrollment(Enrollment enrollment);

    boolean existsByEnrollmentAndLesson(Enrollment enrollment, Lesson lesson);

    Optional<LessonProgress> findByEnrollmentAndLesson(Enrollment enrollment, Lesson lesson);

    long countByEnrollment(Enrollment enrollment);
}
