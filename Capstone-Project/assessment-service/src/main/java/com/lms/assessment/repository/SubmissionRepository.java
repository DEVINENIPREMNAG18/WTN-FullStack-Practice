package com.lms.assessment.repository;

import com.lms.assessment.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByStudentIdOrderBySubmittedAtDesc(Long studentId);
    List<Submission> findByAssessmentIdOrderBySubmittedAtDesc(Long assessmentId);
}
