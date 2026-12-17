package com.wtn.sms.student.controller;

import com.wtn.sms.student.entity.Student;
import com.wtn.sms.student.repository.StudentRepository;
import com.wtn.sms.student.service.StudentAcademicService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repo;
    private final StudentAcademicService academicService;

    public StudentController(StudentRepository repo, StudentAcademicService academicService) {
        this.repo = repo;
        this.academicService = academicService;
    }

    @GetMapping
    public Page<Student> list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (search.isBlank()) {
            return repo.findAll(PageRequest.of(page, size));
        }
        return repo.findByNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(search, search, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    @GetMapping("/{id}/profile")
    public Map<String, Object> getAcademicProfile(@PathVariable Long id) {
        return academicService.getAcademicProfile(id);
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicService.registerStudent(student));
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student updated) {
        Student existing = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setDepartment(updated.getDepartment());
        existing.setSemester(updated.getSemester());
        existing.setPhone(updated.getPhone());
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
