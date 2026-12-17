package com.wtn.sms.marks.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "marks")
public class MarkRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull private Long studentId;
    @NotNull private String courseCode;

    @Min(0) @Max(40)
    private Integer internalMarks;

    @Min(0) @Max(60)
    private Integer externalMarks;

    private Integer totalMarks;
    private String grade;

    @PrePersist
    @PreUpdate
    public void computeTotalAndGrade() {
        int i = internalMarks != null ? internalMarks : 0;
        int e = externalMarks != null ? externalMarks : 0;
        this.totalMarks = i + e;
        if (totalMarks >= 90) this.grade = "O";
        else if (totalMarks >= 80) this.grade = "A+";
        else if (totalMarks >= 70) this.grade = "A";
        else if (totalMarks >= 60) this.grade = "B+";
        else if (totalMarks >= 50) this.grade = "B";
        else this.grade = "F";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public Integer getInternalMarks() { return internalMarks; }
    public void setInternalMarks(Integer internalMarks) { this.internalMarks = internalMarks; }
    public Integer getExternalMarks() { return externalMarks; }
    public void setExternalMarks(Integer externalMarks) { this.externalMarks = externalMarks; }
    public Integer getTotalMarks() { return totalMarks; }
    public String getGrade() { return grade; }
}
