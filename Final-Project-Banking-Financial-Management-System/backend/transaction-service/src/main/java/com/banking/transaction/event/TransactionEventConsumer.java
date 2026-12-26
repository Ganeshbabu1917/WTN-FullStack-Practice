package com.banking.transaction.event;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class TransactionEventConsumer {

    private static final Logger log =
        LoggerFactory.getLogger(
            TransactionEventConsumer.class);

    private final JdbcTemplate jdbc;

    public TransactionEventConsumer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    @KafkaListener(
        topics = "banking-events",
        groupId = "banking-transaction-group"
    )
    public void consume(String payload) {

        jdbc.update("""
            INSERT INTO transactions
            (
                event_id,
                transaction_reference,
                customer_id,
                account_id,
                account_number,
                counterparty_account_number,
                transaction_type,
                entry_type,
                amount,
                balance_before,
                balance_after,
                currency,
                status,
                description,
                transaction_date,
                created_at
            )
            SELECT
                e.event_id,
                e.transaction_reference,
                e.customer_id,
                e.account_id,
                e.account_number,
                e.counterparty_account_number,
                e.transaction_type,
                e.entry_type,
                e.amount,
                e.balance_before,
                e.balance_after,
                e.currency,
                e.status,
                e.description,
                STR_TO_DATE(
                    e.transaction_date,
                    '%Y-%m-%dT%H:%i:%s'
                ),
                NOW()
            FROM JSON_TABLE(
                ?,
                '$' COLUMNS (
                    event_id VARCHAR(36)
                        PATH '$.eventId',
                    transaction_reference VARCHAR(50)
                        PATH '$.transactionReference',
                    customer_id BIGINT
                        PATH '$.customerId',
                    account_id BIGINT
                        PATH '$.accountId',
                    account_number VARCHAR(20)
                        PATH '$.accountNumber',
                    counterparty_account_number VARCHAR(20)
                        PATH '$.counterpartyAccountNumber',
                    transaction_type VARCHAR(20)
                        PATH '$.transactionType',
                    entry_type VARCHAR(10)
                        PATH '$.entryType',
                    amount DECIMAL(19,2)
                        PATH '$.amount',
                    balance_before DECIMAL(19,2)
                        PATH '$.balanceBefore',
                    balance_after DECIMAL(19,2)
                        PATH '$.balanceAfter',
                    currency VARCHAR(3)
                        PATH '$.currency',
                    status VARCHAR(20)
                        PATH '$.status',
                    description VARCHAR(255)
                        PATH '$.description',
                    transaction_date VARCHAR(30)
                        PATH '$.transactionDate'
                )
            ) AS e
            ON DUPLICATE KEY UPDATE
                id = transactions.id
            """, payload);

        log.info(
            "Banking transaction event processed");
    }
}
