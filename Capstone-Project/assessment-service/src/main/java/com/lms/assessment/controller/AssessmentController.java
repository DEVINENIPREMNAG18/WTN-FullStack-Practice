package com.lms.assessment.controller;

import com.lms.assessment.model.Assessment;
import com.lms.assessment.model.Submission;
import com.lms.assessment.service.AssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments")
@Tag(name = "Assessments", description = "Assignments, Online Quizzes, Submissions, Grading, and Kafka Events")
public class AssessmentController {

    private final AssessmentService service;

    public AssessmentController(AssessmentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create an assignment or online quiz for a course")
    public ResponseEntity<Assessment> create(
            @Valid @RequestBody Assessment assessment,
            @RequestHeader(value = "X-User-Email", required = false) String userEmail) {
        if (assessment.getCreatedBy() == null && userEmail != null) {
            assessment.setCreatedBy(userEmail);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createAssessment(assessment));
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "List all assignments and quizzes for a course")
    public ResponseEntity<List<Assessment>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(service.getByCourse(courseId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get assessment details by ID")
    public ResponseEntity<Assessment> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Submit an assignment or quiz attempt (passing triggers Kafka assessment-completed event)")
    public ResponseEntity<Submission> submit(
            @PathVariable Long id,
            @RequestBody Submission submission,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (submission.getStudentId() == null && userId != null && !userId.isBlank()) {
            submission.setStudentId(Long.parseLong(userId));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submit(id, submission));
    }

    @PatchMapping("/submissions/{submissionId}/grade")
    @Operation(summary = "Grade a student assignment submission")
    public ResponseEntity<Submission> grade(
            @PathVariable Long submissionId,
            @RequestParam("score") int score) {
        return ResponseEntity.ok(service.gradeSubmission(submissionId, score));
    }

    @GetMapping("/submissions/student/{studentId}")
    @Operation(summary = "Get all submissions and quiz scores for a student")
    public ResponseEntity<List<Submission>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getByStudent(studentId));
    }

    @GetMapping("/{id}/submissions")
    @Operation(summary = "List all student submissions for an assessment")
    public ResponseEntity<List<Submission>> getByAssessment(@PathVariable Long id) {
        return ResponseEntity.ok(service.getByAssessment(id));
    }
}
