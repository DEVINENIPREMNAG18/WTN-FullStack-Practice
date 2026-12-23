package com.lms.content.service;

import com.lms.content.exception.ContentNotFoundException;
import com.lms.content.model.LearningContent;
import com.lms.content.repository.LearningContentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ContentService {

    private final LearningContentRepository repository;

    @Value("${lms.upload-dir:./uploads}")
    private String uploadDir;

    public ContentService(LearningContentRepository repository) {
        this.repository = repository;
    }

    public LearningContent addLinkContent(LearningContent content) {
        return repository.save(content);
    }

    public LearningContent uploadFileContent(Long courseId, String title, String description,
                                             String contentType, String uploadedBy, MultipartFile file) {
        try {
            Path dirPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dirPath);

            String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "material.bin";
            String safeFileName = UUID.randomUUID() + "_" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path target = dirPath.resolve(safeFileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            LearningContent content = new LearningContent();
            content.setCourseId(courseId);
            content.setTitle(title);
            content.setDescription(description);
            content.setContentType(contentType != null ? contentType.toUpperCase() : "DOCUMENT");
            content.setFileName(originalName);
            content.setStoredFilePath(target.toString());
            content.setUploadedBy(uploadedBy);

            LearningContent saved = repository.save(content);
            saved.setContentUrl("/api/content/" + saved.getId() + "/download");
            return repository.save(saved);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store uploaded file: " + ex.getMessage(), ex);
        }
    }

    public List<LearningContent> getByCourse(Long courseId) {
        return repository.findByCourseIdOrderByUploadedAtAsc(courseId);
    }

    public LearningContent getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ContentNotFoundException("Learning content not found with ID: " + id));
    }

    public Resource loadFileAsResource(Long id) {
        LearningContent content = getById(id);
        if (content.getStoredFilePath() == null) {
            throw new ContentNotFoundException("No uploaded file stored for content ID: " + id);
        }
        try {
            Path path = Paths.get(content.getStoredFilePath()).toAbsolutePath().normalize();
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists()) {
                throw new ContentNotFoundException("File missing on disk for content ID: " + id);
            }
            return resource;
        } catch (IOException ex) {
            throw new RuntimeException("Could not read file: " + ex.getMessage(), ex);
        }
    }

    public void deleteContent(Long id) {
        LearningContent existing = getById(id);
        repository.delete(existing);
    }
}
