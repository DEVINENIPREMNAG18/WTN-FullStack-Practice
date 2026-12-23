package com.lms.content.controller;

import com.lms.content.model.LearningContent;
import com.lms.content.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/content")
@Tag(name = "Learning Content", description = "Course Video and Document Upload & Retrieval APIs")
public class ContentController {

    private final ContentService service;

    public ContentController(ContentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Add a video or document link to a course")
    public ResponseEntity<LearningContent> addLink(
            @Valid @RequestBody LearningContent content,
            @RequestHeader(value = "X-User-Email", required = false) String userEmail) {
        if (content.getUploadedBy() == null && userEmail != null) {
            content.setUploadedBy(userEmail);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addLinkContent(content));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a video or document file for a course")
    public ResponseEntity<LearningContent> uploadFile(
            @RequestParam("courseId") Long courseId,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "contentType", defaultValue = "DOCUMENT") String contentType,
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "X-User-Email", required = false) String userEmail) {
        LearningContent saved = service.uploadFileContent(
                courseId, title, description, contentType,
                userEmail != null ? userEmail : "instructor@lms.edu", file);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "List all videos and documents for a course")
    public ResponseEntity<List<LearningContent>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(service.getByCourse(courseId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get content metadata by ID")
    public ResponseEntity<LearningContent> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download an uploaded learning material file")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        LearningContent meta = service.getById(id);
        Resource resource = service.loadFileAsResource(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + meta.getFileName())
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete learning content")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        service.deleteContent(id);
        return ResponseEntity.ok(Map.of("message", "Content deleted successfully"));
    }
}

