package com.campuslms.repository;

import com.campuslms.model.Certificate;
import com.campuslms.model.Course;
import com.campuslms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    List<Certificate> findByStudentOrderByIssuedAtDesc(User student);

    Optional<Certificate> findByStudentAndCourse(User student, Course course);

    Optional<Certificate> findByCertificateNumber(String certificateNumber);

    boolean existsByStudentAndCourse(User student, Course course);

    long countByStudent(User student);
}
