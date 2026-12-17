package com.wtn.sms.student.service;

import com.wtn.sms.student.client.CourseClient;
import com.wtn.sms.student.client.MarksClient;
import com.wtn.sms.student.entity.Student;
import com.wtn.sms.student.repository.StudentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StudentAcademicService {

    private static final Logger log = LoggerFactory.getLogger(StudentAcademicService.class);
    private final StudentRepository repo;
    private final CourseClient courseClient;
    private final MarksClient marksClient;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public StudentAcademicService(StudentRepository repo, CourseClient courseClient, MarksClient marksClient,
                                  KafkaTemplate<String, String> kafkaTemplate) {
        this.repo = repo;
        this.courseClient = courseClient;
        this.marksClient = marksClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Student registerStudent(Student student) {
        Student saved = repo.save(student);
        try {
            String payload = String.format("STUDENT_REGISTERED:%d:%s:%s", saved.getId(), saved.getRollNumber(), saved.getEmail());
            kafkaTemplate.send("student-events", String.valueOf(saved.getId()), payload);
        } catch (Exception ex) {
            log.warn("Kafka unavailable; student saved without event dispatch: {}", ex.getMessage());
        }
        return saved;
    }

    @CircuitBreaker(name = "academicSummaryCB", fallbackMethod = "academicSummaryFallback")
    public Map<String, Object> getAcademicProfile(Long studentId) {
        Student student = repo.findById(studentId).orElseThrow();
        List<Map<String, Object>> enrollments = courseClient.getStudentEnrollments(studentId);
        Map<String, Object> report = marksClient.getPerformanceReport(studentId);
        return Map.of("student", student, "enrollments", enrollments, "performance", report);
    }

    public Map<String, Object> academicSummaryFallback(Long studentId, Throwable ex) {
        Student student = repo.findById(studentId).orElseThrow();
        return Map.of(
                "student", student,
                "enrollments", List.of(),
                "performance", Map.of("status", "FALLBACK", "message", "Downstream service temporarily unavailable")
        );
    }
}
