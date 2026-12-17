package com.wtn.sms.marks.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StudentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void onStudentEvent(String message) {
        log.info("Received Kafka event on [student-events]: {}", message);
    }
}
