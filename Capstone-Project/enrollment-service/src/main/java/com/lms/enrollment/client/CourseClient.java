package com.lms.enrollment.client;

import com.lms.enrollment.dto.CourseSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "COURSE-SERVICE")
public interface CourseClient {

    @GetMapping("/api/courses/{id}")
    CourseSummaryDto getCourseById(@PathVariable("id") Long id);
}
