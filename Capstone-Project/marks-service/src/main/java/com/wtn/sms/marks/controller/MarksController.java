package com.wtn.sms.marks.controller;

import com.wtn.sms.marks.entity.AttendanceRecord;
import com.wtn.sms.marks.entity.MarkRecord;
import com.wtn.sms.marks.repository.AttendanceRepository;
import com.wtn.sms.marks.repository.MarkRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MarksController {

    private final MarkRepository markRepo;
    private final AttendanceRepository attendanceRepo;

    public MarksController(MarkRepository markRepo, AttendanceRepository attendanceRepo) {
        this.markRepo = markRepo;
        this.attendanceRepo = attendanceRepo;
    }

    @GetMapping("/marks")
    public List<MarkRecord> getAllMarks() { return markRepo.findAll(); }

    @GetMapping("/marks/student/{studentId}")
    public List<MarkRecord> getMarksByStudent(@PathVariable Long studentId) {
        return markRepo.findByStudentId(studentId);
    }

    @PostMapping("/marks")
    public ResponseEntity<MarkRecord> saveMarks(@Valid @RequestBody MarkRecord record) {
        return ResponseEntity.status(HttpStatus.CREATED).body(markRepo.save(record));
    }

    @GetMapping("/attendance/student/{studentId}")
    public List<AttendanceRecord> getAttendance(@PathVariable Long studentId) {
        return attendanceRepo.findByStudentId(studentId);
    }

    @PostMapping("/attendance")
    public ResponseEntity<AttendanceRecord> markAttendance(@RequestBody AttendanceRecord record) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceRepo.save(record));
    }

    @GetMapping("/reports/student/{studentId}")
    public Map<String, Object> getPerformanceReport(@PathVariable Long studentId) {
        List<MarkRecord> marks = markRepo.findByStudentId(studentId);
        List<AttendanceRecord> attendance = attendanceRepo.findByStudentId(studentId);

        double avgPercentage = marks.stream()
                .mapToInt(MarkRecord::getTotalMarks)
                .average()
                .orElse(0.0);
        double cgpa = Math.round((avgPercentage / 10.0) * 100.0) / 100.0;

        long presentCount = attendance.stream().filter(AttendanceRecord::isPresent).count();
        double attendancePct = attendance.isEmpty() ? 100.0
                : Math.round((presentCount * 10000.0 / attendance.size())) / 100.0;

        return Map.of(
                "studentId", studentId,
                "subjectsEvaluated", marks.size(),
                "averagePercentage", Math.round(avgPercentage * 100.0) / 100.0,
                "estimatedCgpa", cgpa,
                "attendancePercentage", attendancePct,
                "marks", marks
        );
    }
}
