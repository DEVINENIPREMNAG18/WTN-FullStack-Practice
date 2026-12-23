package com.lms.content.repository;

import com.lms.content.model.LearningContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningContentRepository extends JpaRepository<LearningContent, Long> {
    List<LearningContent> findByCourseIdOrderByUploadedAtAsc(Long courseId);
}
