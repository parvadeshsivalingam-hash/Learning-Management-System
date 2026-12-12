package com.campuslms.repository;

import com.campuslms.model.Course;
import com.campuslms.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByCourseOrderByUploadedAtDesc(Course course);

    long countByCourse(Course course);
}
