package com.wtn.sms.course.controller;

import com.wtn.sms.course.entity.Course;
import com.wtn.sms.course.entity.Enrollment;
import com.wtn.sms.course.repository.CourseRepository;
import com.wtn.sms.course.repository.EnrollmentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CourseController {

    private final CourseRepository courseRepo;
    private final EnrollmentRepository enrollmentRepo;

    public CourseController(CourseRepository courseRepo, EnrollmentRepository enrollmentRepo) {
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
    }

    @GetMapping("/courses")
    public List<Course> getAllCourses() {
        return courseRepo.findAll();
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(@Valid @RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseRepo.save(course));
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enrollments/student/{studentId}")
    public List<Enrollment> getStudentEnrollments(@PathVariable Long studentId) {
        return enrollmentRepo.findByStudentId(studentId);
    }

    @PostMapping("/enrollments")
    public ResponseEntity<Enrollment> enroll(@RequestBody Enrollment enrollment) {
        Course course = courseRepo.findById(enrollment.getCourseId()).orElseThrow();
        enrollment.setCourseCode(course.getCourseCode());
        enrollment.setCourseTitle(course.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentRepo.save(enrollment));
    }
}
