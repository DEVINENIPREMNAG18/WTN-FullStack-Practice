package com.wtn.sms;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wtn.sms.controller.StudentController;
import com.wtn.sms.entity.Student;
import com.wtn.sms.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;

    @Test
    void shouldListStudents() throws Exception {
        when(studentService.findAll()).thenReturn(List.of(
                new Student(1L, "Aarav", "aarav@uni.edu", "CSE", 8.8)
        ));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Aarav"));
    }

    @Test
    void shouldCreateValidStudent() throws Exception {
        Student payload = new Student(null, "Meera", "meera@uni.edu", "IT", 9.1);
        Student saved = new Student(2L, "Meera", "meera@uni.edu", "IT", 9.1);
        when(studentService.create(any(Student.class))).thenReturn(saved);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }
}
