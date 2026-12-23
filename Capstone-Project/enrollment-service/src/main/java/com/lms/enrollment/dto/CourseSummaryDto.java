package com.lms.enrollment.dto;

public class CourseSummaryDto {
    private Long id;
    private String title;
    private String category;
    private String instructorName;

    public CourseSummaryDto() {}

    public CourseSummaryDto(Long id, String title, String category, String instructorName) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.instructorName = instructorName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
}
