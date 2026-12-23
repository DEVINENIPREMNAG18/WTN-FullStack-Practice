package com.lms.assessment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.assessment.exception.ResourceNotFoundException;
import com.lms.assessment.model.Assessment;
import com.lms.assessment.model.Submission;
import com.lms.assessment.repository.AssessmentRepository;
import com.lms.assessment.repository.SubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AssessmentService {

    private static final Logger log = LoggerFactory.getLogger(AssessmentService.class);
    private static final String TOPIC_ASSESSMENT_COMPLETED = "assessment-completed";

    private final AssessmentRepository assessmentRepository;
    private final SubmissionRepository submissionRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AssessmentService(AssessmentRepository assessmentRepository,
                             SubmissionRepository submissionRepository,
                             KafkaTemplate<String, String> kafkaTemplate) {
        this.assessmentRepository = assessmentRepository;
        this.submissionRepository = submissionRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Assessment createAssessment(Assessment assessment) {
        assessment.setType(assessment.getType().toUpperCase());
        return assessmentRepository.save(assessment);
    }

    public List<Assessment> getByCourse(Long courseId) {
        return assessmentRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
    }

    public Assessment getById(Long id) {
        return assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found with ID: " + id));
    }

    public Submission submit(Long assessmentId, Submission submission) {
        Assessment assessment = getById(assessmentId);
        submission.setAssessmentId(assessmentId);
        submission.setCourseId(assessment.getCourseId());
        submission.setCourseTitle(assessment.getCourseTitle() != null ? assessment.getCourseTitle() : "Course #" + assessment.getCourseId());

        if ("QUIZ".equalsIgnoreCase(assessment.getType()) && submission.getScore() != null) {
            boolean passed = submission.getScore() >= assessment.getPassingMarks();
            submission.setPassed(passed);
            submission.setStatus("GRADED");
        } else if (submission.getScore() != null) {
            submission.setPassed(submission.getScore() >= assessment.getPassingMarks());
            submission.setStatus("GRADED");
        } else {
            submission.setStatus("SUBMITTED");
        }

        Submission saved = submissionRepository.save(submission);
        if (saved.isPassed()) {
            publishPassedEvent(saved, assessment.getTitle());
        }
        return saved;
    }

    public Submission gradeSubmission(Long submissionId, int score) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with ID: " + submissionId));
        Assessment assessment = getById(submission.getAssessmentId());

        submission.setScore(score);
        submission.setPassed(score >= assessment.getPassingMarks());
        submission.setStatus("GRADED");

        Submission saved = submissionRepository.save(submission);
        if (saved.isPassed()) {
            publishPassedEvent(saved, assessment.getTitle());
        }
        return saved;
    }

    public List<Submission> getByStudent(Long studentId) {
        return submissionRepository.findByStudentIdOrderBySubmittedAtDesc(studentId);
    }

    public List<Submission> getByAssessment(Long assessmentId) {
        getById(assessmentId);
        return submissionRepository.findByAssessmentIdOrderBySubmittedAtDesc(assessmentId);
    }

    private void publishPassedEvent(Submission saved, String assessmentTitle) {
        try {
            String json = objectMapper.writeValueAsString(Map.of(
                    "submissionId", saved.getId(),
                    "studentId", saved.getStudentId(),
                    "studentName", saved.getStudentName() != null ? saved.getStudentName() : "Student #" + saved.getStudentId(),
                    "courseId", saved.getCourseId(),
                    "courseTitle", saved.getCourseTitle(),
                    "assessmentTitle", assessmentTitle,
                    "score", saved.getScore()
            ));
            kafkaTemplate.send(TOPIC_ASSESSMENT_COMPLETED, json);
            log.info("Published Kafka event to {}: {}", TOPIC_ASSESSMENT_COMPLETED, json);
        } catch (Exception ex) {
            log.warn("Kafka publish failed for assessment-completed: {}", ex.getMessage());
        }
    }
}
