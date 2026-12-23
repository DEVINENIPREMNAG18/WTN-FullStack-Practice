package com.lms.content.service;

import com.lms.content.exception.ContentNotFoundException;
import com.lms.content.model.LearningContent;
import com.lms.content.repository.LearningContentRepository;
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
class ContentServiceTest {

    @Mock
    private LearningContentRepository repository;

    @InjectMocks
    private ContentService service;

    @Test
    void addLinkContent_ShouldSaveVideoMetadata() {
        LearningContent content = new LearningContent();
        content.setId(1L);
        content.setCourseId(1L);
        content.setTitle("Java Streams Lecture");
        content.setContentType("VIDEO");
        content.setContentUrl("https://example.com/java-streams.mp4");

        when(repository.save(any(LearningContent.class))).thenReturn(content);

        LearningContent saved = service.addLinkContent(content);
        assertEquals("Java Streams Lecture", saved.getTitle());
        verify(repository, times(1)).save(content);
    }

    @Test
    void getByCourse_ShouldReturnCourseMaterials() {
        LearningContent doc = new LearningContent();
        doc.setTitle("Spring Boot Notes PDF");
        when(repository.findByCourseIdOrderByUploadedAtAsc(1L)).thenReturn(List.of(doc));

        List<LearningContent> list = service.getByCourse(1L);
        assertEquals(1, list.size());
    }

    @Test
    void getById_ShouldThrowNotFound_WhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ContentNotFoundException.class, () -> service.getById(99L));
    }
}
