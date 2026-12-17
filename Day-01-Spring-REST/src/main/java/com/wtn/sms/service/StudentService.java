package com.wtn.sms.service;

import com.wtn.sms.model.Student;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class StudentService {
    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public StudentService() {
        create(new Student(null, "Aarav Sharma", "aarav.sharma@university.edu", "CSE", 8.9));
        create(new Student(null, "Priya Reddy", "priya.reddy@university.edu", "ECE", 9.2));
    }

    public List<Student> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Student create(Student student) {
        long id = idGenerator.getAndIncrement();
        student.setId(id);
        store.put(id, student);
        return student;
    }

    public Optional<Student> update(Long id, Student updated) {
        if (!store.containsKey(id)) return Optional.empty();
        updated.setId(id);
        store.put(id, updated);
        return Optional.of(updated);
    }

    public boolean delete(Long id) {
        return store.remove(id) != null;
    }
}
