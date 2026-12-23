package com.lms.certificate.repository;

import com.lms.certificate.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByStudentIdOrderByIssuedAtDesc(Long studentId);
    Optional<Certificate> findByCertificateCode(String certificateCode);
    Optional<Certificate> findByStudentIdAndCourseId(Long studentId, Long courseId);
}
