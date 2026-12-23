package com.lms.enrollment.controller;

import com.lms.enrollment.dto.EnrollmentRequest;
import com.lms.enrollment.model.Enrollment;
import com.lms.enrollment.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
@Tag(name = "Enrollments", description = "Course Enrollment, Progress Tracking, OpenFeign + Resilience4J, and Kafka Events")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Enroll a student in a course (uses OpenFeign + Resilience4J + Kafka)")
    public ResponseEntity<Enrollment> enroll(
            @Valid @RequestBody EnrollmentRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (request.getStudentId() == null && userId != null && !userId.isBlank()) {
            request.setStudentId(Long.parseLong(userId));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.enroll(request));
    }

    @GetMapping
    @Operation(summary = "List all enrollments")
    public ResponseEntity<List<Enrollment>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "List all courses a student is enrolled in")
    public ResponseEntity<List<Enrollment>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getByStudent(studentId));
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "List all students enrolled in a course")
    public ResponseEntity<List<Enrollment>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(service.getByCourse(courseId));
    }

    @PatchMapping("/{id}/progress")
    @Operation(summary = "Update student learning progress (0-100); 100 triggers Kafka course-completed event")
    public ResponseEntity<Enrollment> updateProgress(
            @PathVariable Long id,
            @RequestParam("percentage") int percentage) {
        return ResponseEntity.ok(service.updateProgress(id, percentage));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel an enrollment")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        service.deleteEnrollment(id);
        return ResponseEntity.ok(Map.of("message", "Enrollment removed successfully"));
    }
}
