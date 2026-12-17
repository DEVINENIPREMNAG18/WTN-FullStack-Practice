package com.wtn.sms.student.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "MARKS-SERVICE")
public interface MarksClient {
    @GetMapping("/api/reports/student/{studentId}")
    Map<String, Object> getPerformanceReport(@PathVariable("studentId") Long studentId);
}
