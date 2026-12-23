package com.lms.enrollment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.enrollment.dto.CourseSummaryDto;
import com.lms.enrollment.dto.EnrollmentRequest;
import com.lms.enrollment.exception.DuplicateEnrollmentException;
import com.lms.enrollment.exception.EnrollmentNotFoundException;
import com.lms.enrollment.model.Enrollment;
import com.lms.enrollment.repository.EnrollmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class EnrollmentService {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentService.class);
    private static final String TOPIC_ENROLLED = "course-enrolled";
    private static final String TOPIC_COMPLETED = "course-completed";

    private final EnrollmentRepository repository;
    private final CourseLookupService courseLookupService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public EnrollmentService(EnrollmentRepository repository,
                             CourseLookupService courseLookupService,
                             KafkaTemplate<String, String> kafkaTemplate) {
        this.repository = repository;
        this.courseLookupService = courseLookupService;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Enrollment enroll(EnrollmentRequest request) {
        if (repository.existsByStudentIdAndCourseId(request.getStudentId(), request.getCourseId())) {
            throw new DuplicateEnrollmentException("Student is already enrolled in course ID: " + request.getCourseId());
        }

        CourseSummaryDto course = courseLookupService.fetchCourse(request.getCourseId());

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(request.getStudentId());
        enrollment.setStudentName(request.getStudentName() != null ? request.getStudentName() : "Student #" + request.getStudentId());
        enrollment.setCourseId(request.getCourseId());
        enrollment.setCourseTitle(course.getTitle());
        enrollment.setProgressPercentage(0);
        enrollment.setStatus("ENROLLED");

        Enrollment saved = repository.save(enrollment);
        publishEvent(TOPIC_ENROLLED, Map.of(
                "enrollmentId", saved.getId(),
                "studentId", saved.getStudentId(),
                "studentName", saved.getStudentName(),
                "courseId", saved.getCourseId(),
                "courseTitle", saved.getCourseTitle()
        ));
        return saved;
    }

    public List<Enrollment> getAll() {
        return repository.findAll();
    }

    public List<Enrollment> getByStudent(Long studentId) {
        return repository.findByStudentId(studentId);
    }

    public List<Enrollment> getByCourse(Long courseId) {
        return repository.findByCourseId(courseId);
    }

    public Enrollment updateProgress(Long enrollmentId, int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Progress percentage must be between 0 and 100");
        }
        Enrollment existing = repository.findById(enrollmentId)
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment not found with ID: " + enrollmentId));

        existing.setProgressPercentage(percentage);
        if (percentage == 100) {
            existing.setStatus("COMPLETED");
            existing.setCompletedAt(LocalDateTime.now());
        } else if (percentage > 0) {
            existing.setStatus("IN_PROGRESS");
        }

        Enrollment saved = repository.save(existing);
        if (percentage == 100) {
            publishEvent(TOPIC_COMPLETED, Map.of(
                    "enrollmentId", saved.getId(),
                    "studentId", saved.getStudentId(),
                    "studentName", saved.getStudentName(),
                    "courseId", saved.getCourseId(),
                    "courseTitle", saved.getCourseTitle()
            ));
        }
        return saved;
    }

    public void deleteEnrollment(Long id) {
        Enrollment existing = repository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment not found with ID: " + id));
        repository.delete(existing);
    }

    private void publishEvent(String topic, Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(topic, json);
            log.info("Published Kafka event to {}: {}", topic, json);
        } catch (Exception ex) {
            log.warn("Kafka publish skipped/failed for topic {}: {}", topic, ex.getMessage());
        }
    }
}
