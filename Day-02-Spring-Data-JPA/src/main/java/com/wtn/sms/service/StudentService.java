package com.wtn.sms.service;

import com.wtn.sms.entity.Student;
import com.wtn.sms.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {
    private final StudentRepository repo;

    public StudentService(StudentRepository repo) {
        this.repo = repo;
    }

    public List<Student> getAll() { return repo.findAll(); }
    public Optional<Student> getById(Long id) { return repo.findById(id); }
    public List<Student> getByDepartment(String dept) { return repo.findByDepartmentIgnoreCase(dept); }
    public Student save(Student s) { return repo.save(s); }

    public Optional<Student> update(Long id, Student updated) {
        return repo.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setEmail(updated.getEmail());
            existing.setDepartment(updated.getDepartment());
            existing.setCgpa(updated.getCgpa());
            return repo.save(existing);
        });
    }

    public boolean delete(Long id) {
        if (!repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }
}
