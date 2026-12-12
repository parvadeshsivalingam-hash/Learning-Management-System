package com.campuslms.repository;

import com.campuslms.model.Course;
import com.campuslms.model.DiscussionThread;
import com.campuslms.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DiscussionThreadRepository extends JpaRepository<DiscussionThread, Long> {

    List<DiscussionThread> findByCourseOrderByCreatedAtDesc(Course course);

    long countByCourse(Course course);

    @Query("select count(t) from DiscussionThread t where t.course.instructor = :instructor")
    long countByCourseInstructor(@Param("instructor") User instructor);

    @Query("select t from DiscussionThread t where t.course.id in :courseIds order by t.createdAt desc")
    List<DiscussionThread> findForCourseIds(@Param("courseIds") Collection<Long> courseIds, Pageable pageable);
}
