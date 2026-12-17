package com.wtn.sms.controller;

import com.wtn.sms.entity.Student;
import com.wtn.sms.exception.DuplicateResourceException;
import com.wtn.sms.exception.ResourceNotFoundException;
import com.wtn.sms.repository.StudentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
@Tag(name = "Student Management API", description = "Validated CRUD operations with global exception handling")
public class StudentController {

    private final StudentRepository repo;

    public StudentController(StudentRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    @Operation(summary = "List all students")
    public List<Student> getAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student by ID")
    public Student getById(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    @PostMapping
    @Operation(summary = "Register a new student")
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        if (repo.existsByEmail(student.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + student.getEmail());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(student));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing student")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student updated) {
        Student existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setDepartment(updated.getDepartment());
        existing.setCgpa(updated.getCgpa());
        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Student existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        repo.delete(existing);
        return ResponseEntity.noContent().build();
    }
}
