package com.banking.transfer.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@Repository
public class FundTransferRepository {

    private final JdbcTemplate jdbc;

    public FundTransferRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void create(
        String reference,
        String key,
        Long customerId,
        String sender,
        String receiver,
        BigDecimal amount,
        String remarks
    ) {
        jdbc.update("""
            INSERT INTO fund_transfers
            (transaction_reference, idempotency_key,
             customer_id, sender_account_number,
             receiver_account_number, amount,
             currency, transfer_type, status,
             remarks, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, 'INR',
                    'INTERNAL', 'PENDING', ?, NOW(), NOW())
            ON DUPLICATE KEY UPDATE id = id
            """,
            reference, key, customerId, sender,
            receiver, amount, remarks
        );
    }

    public Map<String, Object> find(
        Long customerId, String key
    ) {
        return jdbc.queryForMap("""
            SELECT * FROM fund_transfers
            WHERE customer_id = ?
            AND idempotency_key = ?
            """, customerId, key);
    }

    public void markSuccess(
        Long customerId, String key
    ) {
        jdbc.update("""
            UPDATE fund_transfers
            SET status = 'SUCCESS',
                failure_reason = NULL,
                completed_at = COALESCE(completed_at, NOW()),
                updated_at = NOW()
            WHERE customer_id = ?
            AND idempotency_key = ?
            """, customerId, key);
    }

    public List<Map<String, Object>> findByCustomer(
        Long customerId
    ) {
        return jdbc.queryForList("""
            SELECT * FROM fund_transfers
            WHERE customer_id = ?
            ORDER BY id DESC
            """, customerId);
    }

    public List<Map<String, Object>> findAll() {
        return jdbc.queryForList("""
            SELECT * FROM fund_transfers
            ORDER BY id DESC
            """);
    }
}
