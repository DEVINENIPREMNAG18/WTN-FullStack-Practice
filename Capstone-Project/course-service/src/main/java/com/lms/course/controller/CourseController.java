package com.lms.course.controller;

import com.lms.course.model.Course;
import com.lms.course.model.CourseFeedback;
import com.lms.course.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Course Management, Search, Pagination, and Feedback & Ratings APIs")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    @Operation(summary = "Create a new course (INSTRUCTOR or ADMIN)")
    public ResponseEntity<Course> createCourse(
            @Valid @RequestBody Course course,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (course.getInstructorId() == null && userId != null && !userId.isBlank()) {
            course.setInstructorId(Long.parseLong(userId));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(course, userRole));
    }

    @GetMapping
    @Operation(summary = "List courses with optional search, category filter, and pagination")
    public ResponseEntity<Page<Course>> getCourses(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(courseService.getCourses(keyword, category, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single course by ID")
    public ResponseEntity<Course> getById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @GetMapping("/instructor/{instructorId}")
    @Operation(summary = "List courses created by a specific instructor")
    public ResponseEntity<List<Course>> getByInstructor(@PathVariable Long instructorId) {
        return ResponseEntity.ok(courseService.getByInstructor(instructorId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a course (INSTRUCTOR or ADMIN)")
    public ResponseEntity<Course> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody Course course,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        return ResponseEntity.ok(courseService.updateCourse(id, course, userRole));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a course (INSTRUCTOR or ADMIN)")
    public ResponseEntity<Map<String, String>> deleteCourse(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        courseService.deleteCourse(id, userRole);
        return ResponseEntity.ok(Map.of("message", "Course deleted successfully"));
    }

    @PostMapping("/{id}/feedback")
    @Operation(summary = "Submit student feedback and rating (1-5) for a course")
    public ResponseEntity<CourseFeedback> addFeedback(
            @PathVariable Long id,
            @Valid @RequestBody CourseFeedback feedback,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (feedback.getStudentId() == null && userId != null && !userId.isBlank()) {
            feedback.setStudentId(Long.parseLong(userId));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.addFeedback(id, feedback));
    }

    @GetMapping("/{id}/feedback")
    @Operation(summary = "Get all feedback and ratings for a course")
    public ResponseEntity<List<CourseFeedback>> getFeedback(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getFeedbackForCourse(id));
    }
}
