package com.campuslms.repository;

import com.campuslms.model.Course;
import com.campuslms.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByPublishedTrueOrderByCreatedAtDesc();

    List<Course> findTop6ByPublishedTrueOrderByCreatedAtDesc();

    List<Course> findByInstructorOrderByCreatedAtDesc(User instructor);

    List<Course> findAllByOrderByCreatedAtDesc();

    List<Course> findByPublishedFalseOrderByCreatedAtDesc();

    long countByPublishedTrue();

    long countByInstructor(User instructor);

    @Query("""
            select c from Course c
            where c.published = true
              and (:q is null or lower(c.title) like lower(cast(concat('%', :q, '%') as string))
                   or lower(c.category) like lower(cast(concat('%', :q, '%') as string))
                   or lower(c.description) like lower(cast(concat('%', :q, '%') as string)))
              and (:category is null or c.category = :category)
            order by c.createdAt desc
            """)
    List<Course> searchPublished(@Param("q") String q, @Param("category") String category, Pageable pageable);

    @Query("select distinct c.category from Course c where c.published = true order by c.category")
    List<String> findPublishedCategories();
}
