package com.wtn.sms.service;

import com.wtn.sms.entity.Student;
import com.wtn.sms.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository repo;

    public StudentService(StudentRepository repo) {
        this.repo = repo;
    }

    public List<Student> findAll() { return repo.findAll(); }

    public Student findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
    }

    public Student create(Student s) { return repo.save(s); }

    public void delete(Long id) { repo.deleteById(id); }
}
