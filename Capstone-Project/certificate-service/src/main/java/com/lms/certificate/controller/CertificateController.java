package com.lms.certificate.controller;

import com.lms.certificate.model.Certificate;
import com.lms.certificate.model.NotificationLog;
import com.lms.certificate.service.CertificateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/certificates")
@Tag(name = "Certificates & Notifications", description = "Course Completion Certificate Generation & Kafka Event Notification Logs")
public class CertificateController {

    private final CertificateService service;

    public CertificateController(CertificateService service) {
        this.service = service;
    }

    @PostMapping("/issue")
    @Operation(summary = "Manually issue a course completion certificate")
    public ResponseEntity<Certificate> issue(@RequestBody Map<String, Object> body) {
        Long studentId = Long.valueOf(body.get("studentId").toString());
        String studentName = body.getOrDefault("studentName", "Student #" + studentId).toString();
        Long courseId = Long.valueOf(body.get("courseId").toString());
        String courseTitle = body.getOrDefault("courseTitle", "Course #" + courseId).toString();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.issueCertificate(studentId, studentName, courseId, courseTitle, "MANUAL"));
    }

    @GetMapping
    @Operation(summary = "List all issued certificates")
    public ResponseEntity<List<Certificate>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "List all certificates earned by a student")
    public ResponseEntity<List<Certificate>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getByStudent(studentId));
    }

    @GetMapping("/verify/{code}")
    @Operation(summary = "Verify a certificate by its unique code")
    public ResponseEntity<Certificate> verify(@PathVariable String code) {
        return ResponseEntity.ok(service.verifyByCode(code));
    }

    @GetMapping("/notifications")
    @Operation(summary = "View all Kafka-driven LMS notifications (enrollments, completions, certificates)")
    public ResponseEntity<List<NotificationLog>> notifications() {
        return ResponseEntity.ok(service.getNotifications());
    }
}
