package com.campuslms.repository;

import com.campuslms.model.Assignment;
import com.campuslms.model.Course;
import com.campuslms.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseOrderByDueDateAsc(Course course);

    long countByCourse(Course course);

    @Query("select count(a) from Assignment a where a.course.instructor = :instructor")
    long countByCourseInstructor(@Param("instructor") User instructor);

    @Query("""
            select a from Assignment a
            where a.course.id in :courseIds and a.dueDate >= :now
            order by a.dueDate asc
            """)
    List<Assignment> findUpcoming(@Param("courseIds") Collection<Long> courseIds,
                                  @Param("now") LocalDateTime now,
                                  Pageable pageable);
}
