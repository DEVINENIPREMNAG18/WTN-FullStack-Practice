package com.lms.certificate.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.certificate.service.CertificateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LmsEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(LmsEventConsumer.class);
    private final CertificateService certificateService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LmsEventConsumer(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @KafkaListener(topics = "course-enrolled", groupId = "lms-certificate-group")
    public void onCourseEnrolled(String payload) {
        log.info("Kafka received [course-enrolled]: {}", payload);
        certificateService.logNotification("course-enrolled", payload);
    }

    @KafkaListener(topics = "course-completed", groupId = "lms-certificate-group")
    public void onCourseCompleted(String payload) {
        log.info("Kafka received [course-completed]: {}", payload);
        certificateService.logNotification("course-completed", payload);
        issueFromPayload(payload, "KAFKA_COURSE_COMPLETED");
    }

    @KafkaListener(topics = "assessment-completed", groupId = "lms-certificate-group")
    public void onAssessmentCompleted(String payload) {
        log.info("Kafka received [assessment-completed]: {}", payload);
        certificateService.logNotification("assessment-completed", payload);
        issueFromPayload(payload, "KAFKA_ASSESSMENT_PASSED");
    }

    private void issueFromPayload(String payload, String source) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            Long studentId = node.path("studentId").asLong();
            String studentName = node.path("studentName").asText("Student #" + studentId);
            Long courseId = node.path("courseId").asLong();
            String courseTitle = node.path("courseTitle").asText("Course #" + courseId);
            if (studentId > 0 && courseId > 0) {
                certificateService.issueCertificate(studentId, studentName, courseId, courseTitle, source);
            }
        } catch (Exception ex) {
            log.error("Failed to parse Kafka event payload: {}", ex.getMessage());
        }
    }
}
