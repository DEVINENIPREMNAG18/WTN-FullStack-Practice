package com.lms.course.service;

import com.lms.course.exception.CourseNotFoundException;
import com.lms.course.exception.ForbiddenActionException;
import com.lms.course.model.Course;
import com.lms.course.model.CourseFeedback;
import com.lms.course.repository.CourseFeedbackRepository;
import com.lms.course.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseFeedbackRepository feedbackRepository;

    @InjectMocks
    private CourseService courseService;

    private Course javaCourse;

    @BeforeEach
    void setUp() {
        javaCourse = new Course();
        javaCourse.setId(1L);
        javaCourse.setTitle("Java Programming");
        javaCourse.setDescription("Core Java, Spring Boot, and Microservices");
        javaCourse.setCategory("Programming");
        javaCourse.setInstructorId(1L);
        javaCourse.setInstructorName("Dr. Ravi Kumar");
    }

    @Test
    void createCourse_ShouldSucceed_ForInstructor() {
        when(courseRepository.save(any(Course.class))).thenReturn(javaCourse);
        Course created = courseService.createCourse(javaCourse, "INSTRUCTOR");
        assertEquals("Java Programming", created.getTitle());
    }

    @Test
    void createCourse_ShouldThrowForbidden_ForStudent() {
        assertThrows(ForbiddenActionException.class,
                () -> courseService.createCourse(javaCourse, "STUDENT"));
        verify(courseRepository, never()).save(any());
    }

    @Test
    void getCourseById_ShouldThrowNotFound_WhenMissing() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(CourseNotFoundException.class, () -> courseService.getCourseById(99L));
    }

    @Test
    void addFeedback_ShouldRecalculateAverageRating() {
        CourseFeedback fb = new CourseFeedback();
        fb.setStudentId(2L);
        fb.setRating(5);
        fb.setComment("Excellent Java course!");

        when(courseRepository.findById(1L)).thenReturn(Optional.of(javaCourse));
        when(feedbackRepository.save(any(CourseFeedback.class))).thenReturn(fb);
        when(feedbackRepository.findByCourseIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(fb));
        when(courseRepository.save(any(Course.class))).thenReturn(javaCourse);

        courseService.addFeedback(1L, fb);
        assertEquals(5.0, javaCourse.getAverageRating());
    }
}
