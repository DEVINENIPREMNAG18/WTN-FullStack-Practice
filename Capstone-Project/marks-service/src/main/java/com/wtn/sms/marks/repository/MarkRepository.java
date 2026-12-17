package com.wtn.sms.marks.repository;

import com.wtn.sms.marks.entity.MarkRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MarkRepository extends JpaRepository<MarkRecord, Long> {
    List<MarkRecord> findByStudentId(Long studentId);
}
