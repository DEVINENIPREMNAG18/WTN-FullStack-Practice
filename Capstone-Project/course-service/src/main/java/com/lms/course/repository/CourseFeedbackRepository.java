package com.lms.course.repository;

import com.lms.course.model.CourseFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseFeedbackRepository extends JpaRepository<CourseFeedback, Long> {
    List<CourseFeedback> findByCourseIdOrderByCreatedAtDesc(Long courseId);
}
