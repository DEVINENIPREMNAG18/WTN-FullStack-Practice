package com.lms.assessment.service;

import com.lms.assessment.model.Assessment;
import com.lms.assessment.model.Submission;
import com.lms.assessment.repository.AssessmentRepository;
import com.lms.assessment.repository.SubmissionRepository;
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
class AssessmentServiceTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private AssessmentService service;

    @Test
    void submitQuiz_ShouldMarkPassedAndPublishKafka_WhenScoreMeetsPassingMarks() {
        Assessment quiz = new Assessment();
        quiz.setId(1L);
        quiz.setCourseId(1L);
        quiz.setCourseTitle("Java Programming");
        quiz.setTitle("Java Core Quiz 1");
        quiz.setType("QUIZ");
        quiz.setTotalMarks(100);
        quiz.setPassingMarks(60);

        Submission attempt = new Submission();
        attempt.setStudentId(2L);
        attempt.setStudentName("Prem Nag");
        attempt.setScore(85);

        when(assessmentRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(submissionRepository.save(any(Submission.class))).thenAnswer(inv -> {
            Submission s = inv.getArgument(0);
            s.setId(100L);
            return s;
        });

        Submission saved = service.submit(1L, attempt);

        assertTrue(saved.isPassed());
        assertEquals("GRADED", saved.getStatus());
        verify(kafkaTemplate, times(1)).send(eq("assessment-completed"), anyString());
    }
}
