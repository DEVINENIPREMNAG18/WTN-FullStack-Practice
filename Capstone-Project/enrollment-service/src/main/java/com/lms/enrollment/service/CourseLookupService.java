package com.lms.enrollment.service;

import com.lms.enrollment.client.CourseClient;
import com.lms.enrollment.dto.CourseSummaryDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CourseLookupService {

    private static final Logger log = LoggerFactory.getLogger(CourseLookupService.class);
    private final CourseClient courseClient;

    public CourseLookupService(CourseClient courseClient) {
        this.courseClient = courseClient;
    }

    @CircuitBreaker(name = "courseServiceCB", fallbackMethod = "courseFallback")
    public CourseSummaryDto fetchCourse(Long courseId) {
        return courseClient.getCourseById(courseId);
    }

    public CourseSummaryDto courseFallback(Long courseId, Throwable ex) {
        log.warn("Circuit breaker fallback triggered for courseId={}: {}", courseId, ex.getMessage());
        return new CourseSummaryDto(courseId, "Course #" + courseId + " (Fallback - CourseService Unavailable)", "General", "Pending Sync");
    }
}
