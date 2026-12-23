package com.lms.enrollment.service;

import com.lms.enrollment.dto.CourseSummaryDto;
import com.lms.enrollment.dto.EnrollmentRequest;
import com.lms.enrollment.exception.DuplicateEnrollmentException;
import com.lms.enrollment.model.Enrollment;
import com.lms.enrollment.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository repository;

    @Mock
    private CourseLookupService courseLookupService;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private EnrollmentService service;

    @Test
    void enroll_ShouldSaveAndPublishKafkaEvent() {
        EnrollmentRequest req = new EnrollmentRequest();
        req.setStudentId(2L);
        req.setStudentName("Prem Nag");
        req.setCourseId(1L);

        Enrollment saved = new Enrollment();
        saved.setId(10L);
        saved.setStudentId(2L);
        saved.setStudentName("Prem Nag");
        saved.setCourseId(1L);
        saved.setCourseTitle("Java Programming");

        when(repository.existsByStudentIdAndCourseId(2L, 1L)).thenReturn(false);
        when(courseLookupService.fetchCourse(1L)).thenReturn(new CourseSummaryDto(1L, "Java Programming", "Programming", "Dr. Ravi"));
        when(repository.save(any(Enrollment.class))).thenReturn(saved);

        Enrollment result = service.enroll(req);

        assertEquals("Java Programming", result.getCourseTitle());
        verify(kafkaTemplate, times(1)).send(eq("course-enrolled"), anyString());
    }

    @Test
    void enroll_ShouldThrowDuplicate_WhenAlreadyEnrolled() {
        EnrollmentRequest req = new EnrollmentRequest();
        req.setStudentId(2L);
        req.setCourseId(1L);

        when(repository.existsByStudentIdAndCourseId(2L, 1L)).thenReturn(true);
        assertThrows(DuplicateEnrollmentException.class, () -> service.enroll(req));
    }

    @Test
    void updateProgress_ShouldMarkCompletedAndPublishKafka_When100() {
        Enrollment existing = new Enrollment();
        existing.setId(10L);
        existing.setStudentId(2L);
        existing.setStudentName("Prem Nag");
        existing.setCourseId(1L);
        existing.setCourseTitle("Java Programming");

        when(repository.findById(10L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        Enrollment updated = service.updateProgress(10L, 100);

        assertEquals("COMPLETED", updated.getStatus());
        assertNotNull(updated.getCompletedAt());
        verify(kafkaTemplate, times(1)).send(eq("course-completed"), anyString());
    }
}
