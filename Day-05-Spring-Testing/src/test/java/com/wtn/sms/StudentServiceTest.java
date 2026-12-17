package com.wtn.sms;

import com.wtn.sms.entity.Student;
import com.wtn.sms.repository.StudentRepository;
import com.wtn.sms.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void shouldReturnAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(
                new Student(1L, "Aarav", "aarav@uni.edu", "CSE", 9.0)
        ));

        List<Student> result = studentService.findAll();
        assertEquals(1, result.size());
        assertEquals("Aarav", result.get(0).getName());
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnStudentById() {
        Student s = new Student(1L, "Priya", "priya@uni.edu", "ECE", 9.3);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(s));

        Student found = studentService.findById(1L);
        assertEquals("Priya", found.getName());
    }

    @Test
    void shouldThrowWhenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> studentService.findById(99L));
    }
}
