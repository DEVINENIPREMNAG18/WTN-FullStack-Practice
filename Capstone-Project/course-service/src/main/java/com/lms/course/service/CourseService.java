package com.lms.course.service;

import com.lms.course.exception.CourseNotFoundException;
import com.lms.course.exception.ForbiddenActionException;
import com.lms.course.model.Course;
import com.lms.course.model.CourseFeedback;
import com.lms.course.repository.CourseFeedbackRepository;
import com.lms.course.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseFeedbackRepository feedbackRepository;

    public CourseService(CourseRepository courseRepository,
                         CourseFeedbackRepository feedbackRepository) {
        this.courseRepository = courseRepository;
        this.feedbackRepository = feedbackRepository;
    }

    public Course createCourse(Course course, String userRole) {
        if (userRole != null && !userRole.isBlank()
                && !userRole.equalsIgnoreCase("INSTRUCTOR")
                && !userRole.equalsIgnoreCase("ADMIN")) {
            throw new ForbiddenActionException("Only INSTRUCTOR or ADMIN can create courses");
        }
        return courseRepository.save(course);
    }

    public Page<Course> getCourses(String keyword, String category, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (keyword != null && !keyword.isBlank()) {
            return courseRepository.findByTitleContainingIgnoreCase(keyword, pageable);
        }
        if (category != null && !category.isBlank()) {
            return courseRepository.findByCategoryIgnoreCase(category, pageable);
        }
        return courseRepository.findAll(pageable);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course not found with ID: " + id));
    }

    public List<Course> getByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId);
    }

    public Course updateCourse(Long id, Course updated, String userRole) {
        if (userRole != null && !userRole.isBlank()
                && !userRole.equalsIgnoreCase("INSTRUCTOR")
                && !userRole.equalsIgnoreCase("ADMIN")) {
            throw new ForbiddenActionException("Only INSTRUCTOR or ADMIN can update courses");
        }
        Course existing = getCourseById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setLevel(updated.getLevel());
        existing.setDurationHours(updated.getDurationHours());
        existing.setPublished(updated.isPublished());
        return courseRepository.save(existing);
    }

    public void deleteCourse(Long id, String userRole) {
        if (userRole != null && !userRole.isBlank()
                && !userRole.equalsIgnoreCase("INSTRUCTOR")
                && !userRole.equalsIgnoreCase("ADMIN")) {
            throw new ForbiddenActionException("Only INSTRUCTOR or ADMIN can delete courses");
        }
        Course existing = getCourseById(id);
        courseRepository.delete(existing);
    }

    public CourseFeedback addFeedback(Long courseId, CourseFeedback feedback) {
        Course course = getCourseById(courseId);
        feedback.setCourseId(courseId);
        CourseFeedback saved = feedbackRepository.save(feedback);

        List<CourseFeedback> all = feedbackRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
        double avg = all.stream().mapToInt(CourseFeedback::getRating).average().orElse(0.0);
        course.setAverageRating(Math.round(avg * 10.0) / 10.0);
        courseRepository.save(course);

        return saved;
    }

    public List<CourseFeedback> getFeedbackForCourse(Long courseId) {
        getCourseById(courseId);
        return feedbackRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
    }
}
