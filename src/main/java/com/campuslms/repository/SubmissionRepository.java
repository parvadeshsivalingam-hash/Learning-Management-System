package com.campuslms.repository;

import com.campuslms.model.Assignment;
import com.campuslms.model.Submission;
import com.campuslms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByAssignmentOrderBySubmittedAtDesc(Assignment assignment);

    Optional<Submission> findByAssignmentAndStudent(Assignment assignment, User student);

    List<Submission> findByStudentOrderBySubmittedAtDesc(User student);

    long countByStudent(User student);

    long countByAssignmentAndMarksIsNull(Assignment assignment);

    @Query("select count(s) from Submission s where s.assignment.course.instructor = :instructor and s.marks is null")
    long countPendingByInstructor(@Param("instructor") User instructor);

    long countByMarksIsNull();

    long countByMarksIsNotNull();
}
