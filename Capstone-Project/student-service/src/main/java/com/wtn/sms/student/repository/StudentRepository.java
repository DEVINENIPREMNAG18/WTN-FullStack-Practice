package com.wtn.sms.student.repository;

import com.wtn.sms.student.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Page<Student> findByNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(String name, String dept, Pageable pageable);
}
