package com.banking.account.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {

    private static final Logger log =
        LoggerFactory.getLogger(OutboxPublisher.class);

    private final JdbcTemplate jdbc;
    private final KafkaTemplate<String, String> kafka;
    private final String topic;

    public OutboxPublisher(
        JdbcTemplate jdbc,
        KafkaTemplate<String, String> kafka,
        @Value("${banking.kafka.topic}") String topic
    ) {
        this.jdbc = jdbc;
        this.kafka = kafka;
        this.topic = topic;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {

        List<Map<String, Object>> events =
            jdbc.queryForList("""
                SELECT id, event_id, aggregate_id
                FROM outbox_events
                WHERE status = 'PENDING'
                ORDER BY id
                LIMIT 20
                """);

        for (Map<String, Object> event : events) {

            Long id = ((Number) event.get("id")).longValue();

            String eventId =
                event.get("event_id").toString();

            String reference =
                event.get("aggregate_id").toString();

            try {

                List<String> entries =
                    jdbc.queryForList("""
                        SELECT JSON_OBJECT(
                            'eventId', ?,
                            'transactionReference',
                                l.transaction_reference,
                            'customerId', a.customer_id,
                            'accountId', a.id,
                            'accountNumber', a.account_number,
                            'counterpartyAccountNumber',
                                (
                                    SELECT a2.account_number
                                    FROM ledger_entries l2
                                    JOIN accounts a2
                                        ON a2.id = l2.account_id
                                    WHERE l2.transaction_reference =
                                        l.transaction_reference
                                    AND l2.account_id <> l.account_id
                                    LIMIT 1
                                ),
                            'transactionType', l.transaction_type,
                            'entryType', l.entry_type,
                            'amount', l.amount,
                            'balanceBefore', l.balance_before,
                            'balanceAfter', l.balance_after,
                            'currency', a.currency,
                            'status', 'SUCCESS',
                            'description', l.description,
                            'transactionDate',
                                DATE_FORMAT(
                                    l.created_at,
                                    '%Y-%m-%dT%H:%i:%s'
                                )
                        )
                        FROM ledger_entries l
                        JOIN accounts a ON a.id = l.account_id
                        WHERE l.transaction_reference = ?
                        ORDER BY l.id
                        """,
                        String.class,
                        eventId,
                        reference
                    );

                if (entries.isEmpty()) {
                    throw new IllegalStateException(
                        "No ledger entries found");
                }

                for (String payload : entries) {
                    kafka.send(topic, reference, payload)
                        .get(35, TimeUnit.SECONDS);
                }

                jdbc.update("""
                    UPDATE outbox_events
                    SET status = 'PUBLISHED',
                        published_at = NOW()
                    WHERE id = ?
                    """, id);

                log.info(
                    "Published banking event: {}",
                    reference);

            } catch (Exception ex) {

                jdbc.update("""
                    UPDATE outbox_events
                    SET retry_count = retry_count + 1
                    WHERE id = ?
                    """, id);

                log.warn(
                    "Outbox event {} will retry",
                    reference, ex);

                if (ex instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }

                break;
            }
        }
    }
}
