package com.wtn.sms.student.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.Map;

@FeignClient(name = "COURSE-SERVICE")
public interface CourseClient {
    @GetMapping("/api/enrollments/student/{studentId}")
    List<Map<String, Object>> getStudentEnrollments(@PathVariable("studentId") Long studentId);
}
