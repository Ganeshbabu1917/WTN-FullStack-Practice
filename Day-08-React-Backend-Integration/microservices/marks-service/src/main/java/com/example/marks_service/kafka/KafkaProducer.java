
package com.example.marks_service.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.marks_service.event.MarksEvent;

@Service
public class KafkaProducer {

    private static final Logger logger =
            LoggerFactory.getLogger(KafkaProducer.class);

    private static final String TOPIC = "marks-events";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducer(
            KafkaTemplate<String, String> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMarksEvent(MarksEvent event) {

        String message = String.format(
                "{\"marksId\":%d,\"studentId\":%d,"
                + "\"courseId\":%d,\"marks\":%d,"
                + "\"eventType\":\"%s\"}",
                event.marksId(),
                event.studentId(),
                event.courseId(),
                event.marks(),
                event.eventType());

        try {
            kafkaTemplate.send(
                    TOPIC,
                    String.valueOf(event.studentId()),
                    message
            ).whenComplete((result, exception) -> {

                if (exception == null) {

                    logger.info(
                            "Marks event published: {}",
                            message);

                } else {

                    logger.error(
                            "Failed to publish marks event",
                            exception);
                }
            });

        } catch (Exception ex) {

            logger.error(
                    "Kafka producer error", ex);
        }
    }
}
