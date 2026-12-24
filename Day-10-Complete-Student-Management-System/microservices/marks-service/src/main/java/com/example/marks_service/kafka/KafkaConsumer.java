
package com.example.marks_service.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(KafkaConsumer.class);

    @KafkaListener(
            topics = "marks-events",
            groupId = "marks-group"
    )
    public void consumeMarksEvent(String message) {

        logger.info(
                "Marks event received: {}",
                message);
    }
}
