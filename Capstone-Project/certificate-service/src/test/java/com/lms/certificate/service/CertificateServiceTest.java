package com.lms.certificate.service;

import com.lms.certificate.model.Certificate;
import com.lms.certificate.repository.CertificateRepository;
import com.lms.certificate.repository.NotificationLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private NotificationLogRepository notificationRepository;

    @InjectMocks
    private CertificateService service;

    @Test
    void issueCertificate_ShouldCreateUniqueCode_WhenNotExists() {
        when(certificateRepository.findByStudentIdAndCourseId(2L, 1L)).thenReturn(Optional.empty());
        when(certificateRepository.save(any(Certificate.class))).thenAnswer(inv -> inv.getArgument(0));

        Certificate cert = service.issueCertificate(2L, "Prem Nag", 1L, "Java Programming", "KAFKA_COURSE_COMPLETED");

        assertNotNull(cert.getCertificateCode());
        assertTrue(cert.getCertificateCode().startsWith("LMS-2026-"));
        verify(notificationRepository, times(1)).save(any());
    }
}
