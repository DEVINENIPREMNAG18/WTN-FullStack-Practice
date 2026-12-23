package com.lms.course.repository;

import com.lms.course.model.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructorId(Long instructorId);
    Page<Course> findByCategoryIgnoreCase(String category, Pageable pageable);
    Page<Course> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);
}
