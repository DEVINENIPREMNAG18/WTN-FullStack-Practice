package com.wtn.sms.controller;

import com.wtn.sms.entity.Course;
import com.wtn.sms.entity.Department;
import com.wtn.sms.entity.Student;
import com.wtn.sms.repository.CourseRepository;
import com.wtn.sms.repository.DepartmentRepository;
import com.wtn.sms.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AdvancedStudentController {

    private final StudentRepository studentRepo;
    private final DepartmentRepository deptRepo;
    private final CourseRepository courseRepo;

    public AdvancedStudentController(StudentRepository studentRepo, DepartmentRepository deptRepo, CourseRepository courseRepo) {
        this.studentRepo = studentRepo;
        this.deptRepo = deptRepo;
        this.courseRepo = courseRepo;
    }

    @PostMapping("/departments")
    public ResponseEntity<Department> createDepartment(@RequestBody Department dept) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deptRepo.save(dept));
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseRepo.save(course));
    }

    @PostMapping("/students")
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentRepo.save(student));
    }

    @PostMapping("/students/{studentId}/enroll/{courseId}")
    public ResponseEntity<Student> enrollCourse(@PathVariable Long studentId, @PathVariable Long courseId) {
        Student student = studentRepo.findById(studentId).orElseThrow();
        Course course = courseRepo.findById(courseId).orElseThrow();
        student.getCourses().add(course);
        return ResponseEntity.ok(studentRepo.save(student));
    }

    @GetMapping("/students/paged")
    public Page<Student> getPagedStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "cgpa") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        return studentRepo.findAll(PageRequest.of(page, size, sort));
    }

    @GetMapping("/students/search")
    public Page<Student> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return studentRepo.searchStudents(keyword, PageRequest.of(page, size));
    }

    @GetMapping("/students/top")
    public List<Student> topPerformers(@RequestParam(defaultValue = "8.5") Double minCgpa) {
        return studentRepo.findTopPerformers(minCgpa);
    }
}
