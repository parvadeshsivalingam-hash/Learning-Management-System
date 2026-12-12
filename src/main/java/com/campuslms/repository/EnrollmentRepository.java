package com.campuslms.repository;

import com.campuslms.model.Course;
import com.campuslms.model.Enrollment;
import com.campuslms.model.EnrollmentStatus;
import com.campuslms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudentOrderByEnrolledAtDesc(User student);

    List<Enrollment> findByCourseOrderByEnrolledAtDesc(Course course);

    Optional<Enrollment> findByCourseAndStudent(Course course, User student);

    boolean existsByCourseAndStudent(Course course, User student);

    long countByCourse(Course course);

    long countByStudent(User student);

    long countByStatus(EnrollmentStatus status);

    long countByCompletedAtIsNotNull();

    @Query("select coalesce(avg(e.progress), 0) from Enrollment e")
    double averageProgress();

    @Query("select count(distinct e.student.id) from Enrollment e where e.course.instructor = :instructor")
    long countDistinctStudentsByInstructor(@Param("instructor") User instructor);

    @Query("select count(e) from Enrollment e where e.course.instructor = :instructor")
    long countByCourseInstructor(@Param("instructor") User instructor);

    @Query("select e.course.title, count(e) from Enrollment e group by e.course.id, e.course.title order by count(e) desc")
    List<Object[]> countGroupedByCourse();

    List<Enrollment> findAllByOrderByEnrolledAtAsc();
}
