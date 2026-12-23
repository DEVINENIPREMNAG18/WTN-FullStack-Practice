package com.lms.certificate.service;

import com.lms.certificate.exception.CertificateNotFoundException;
import com.lms.certificate.model.Certificate;
import com.lms.certificate.model.NotificationLog;
import com.lms.certificate.repository.CertificateRepository;
import com.lms.certificate.repository.NotificationLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final NotificationLogRepository notificationRepository;

    public CertificateService(CertificateRepository certificateRepository,
                              NotificationLogRepository notificationRepository) {
        this.certificateRepository = certificateRepository;
        this.notificationRepository = notificationRepository;
    }

    public Certificate issueCertificate(Long studentId, String studentName,
                                        Long courseId, String courseTitle, String triggerSource) {
        Optional<Certificate> existing = certificateRepository.findByStudentIdAndCourseId(studentId, courseId);
        if (existing.isPresent()) {
            return existing.get();
        }

        Certificate cert = new Certificate();
        cert.setCertificateCode("LMS-2026-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        cert.setStudentId(studentId);
        cert.setStudentName(studentName != null ? studentName : "Student #" + studentId);
        cert.setCourseId(courseId);
        cert.setCourseTitle(courseTitle != null ? courseTitle : "Course #" + courseId);
        cert.setTriggerSource(triggerSource != null ? triggerSource : "MANUAL");

        Certificate saved = certificateRepository.save(cert);
        logNotification("certificate-issued",
                "Certificate " + saved.getCertificateCode() + " issued to " + saved.getStudentName()
                        + " for " + saved.getCourseTitle() + " (" + saved.getTriggerSource() + ")");
        return saved;
    }

    public void logNotification(String topic, String message) {
        notificationRepository.save(new NotificationLog(topic, message));
    }

    public List<Certificate> getAll() {
        return certificateRepository.findAll();
    }

    public List<Certificate> getByStudent(Long studentId) {
        return certificateRepository.findByStudentIdOrderByIssuedAtDesc(studentId);
    }

    public Certificate verifyByCode(String code) {
        return certificateRepository.findByCertificateCode(code)
                .orElseThrow(() -> new CertificateNotFoundException("Certificate not found for code: " + code));
    }

    public List<NotificationLog> getNotifications() {
        return notificationRepository.findAllByOrderByReceivedAtDesc();
    }
}
