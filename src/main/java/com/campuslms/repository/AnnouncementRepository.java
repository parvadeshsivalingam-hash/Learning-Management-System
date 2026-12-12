package com.campuslms.repository;

import com.campuslms.model.Announcement;
import com.campuslms.model.Course;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findByCourseOrderByCreatedAtDesc(Course course);

    long countByCourse(Course course);

    @Query("select a from Announcement a where a.course.id in :courseIds order by a.createdAt desc")
    List<Announcement> findForCourseIds(@Param("courseIds") Collection<Long> courseIds, Pageable pageable);
}
