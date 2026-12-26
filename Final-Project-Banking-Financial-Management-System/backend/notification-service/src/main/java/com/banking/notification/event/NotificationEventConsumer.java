package com.banking.notification.event;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class NotificationEventConsumer {

    private static final Logger log =
        LoggerFactory.getLogger(
            NotificationEventConsumer.class);

    private final JdbcTemplate jdbc;

    public NotificationEventConsumer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    @KafkaListener(
        topics = "banking-events",
        groupId = "banking-notification-group"
    )
    public void consume(String payload) {

        jdbc.update("""
            INSERT INTO notifications
            (
                event_id,
                customer_id,
                transaction_reference,
                notification_type,
                title,
                message,
                channel,
                status,
                created_at
            )
            SELECT
                e.event_id,
                e.customer_id,
                e.reference,
                CASE
                    WHEN e.transaction_type = 'DEPOSIT'
                        THEN 'DEPOSIT'
                    WHEN e.transaction_type = 'WITHDRAWAL'
                        THEN 'WITHDRAWAL'
                    WHEN e.entry_type = 'DEBIT'
                        THEN 'TRANSFER_SENT'
                    ELSE 'TRANSFER_RECEIVED'
                END,
                CASE
                    WHEN e.transaction_type = 'DEPOSIT'
                        THEN 'Deposit Successful'
                    WHEN e.transaction_type = 'WITHDRAWAL'
                        THEN 'Withdrawal Successful'
                    WHEN e.entry_type = 'DEBIT'
                        THEN 'Fund Transfer Successful'
                    ELSE 'Funds Received'
                END,
                CONCAT(
                    'INR ', e.amount,
                    CASE
                        WHEN e.entry_type = 'CREDIT'
                            THEN ' credited to account ending '
                        ELSE ' debited from account ending '
                    END,
                    RIGHT(e.account_number, 4),
                    '. Available balance: INR ',
                    e.balance_after,
                    '. Reference: ',
                    e.reference
                ),
                'IN_APP',
                'UNREAD',
                NOW()
            FROM JSON_TABLE(
                ?,
                '$' COLUMNS (
                    event_id VARCHAR(36)
                        PATH '$.eventId',
                    customer_id BIGINT
                        PATH '$.customerId',
                    reference VARCHAR(50)
                        PATH '$.transactionReference',
                    transaction_type VARCHAR(20)
                        PATH '$.transactionType',
                    entry_type VARCHAR(10)
                        PATH '$.entryType',
                    account_number VARCHAR(20)
                        PATH '$.accountNumber',
                    amount DECIMAL(19,2)
                        PATH '$.amount',
                    balance_after DECIMAL(19,2)
                        PATH '$.balanceAfter'
                )
            ) AS e
            WHERE e.transaction_type IN
                ('DEPOSIT','WITHDRAWAL','TRANSFER')
            ON DUPLICATE KEY UPDATE
                id = notifications.id
            """, payload);

        log.info("Banking notification event processed");
    }
}
