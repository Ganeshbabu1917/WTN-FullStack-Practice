USE banking_account_db;

DROP TRIGGER IF EXISTS banking_money_outbox;

DELIMITER $$

CREATE TRIGGER banking_money_outbox
AFTER INSERT ON ledger_entries
FOR EACH ROW
BEGIN

    IF NEW.transaction_type IN ('DEPOSIT', 'WITHDRAWAL') THEN

        INSERT INTO outbox_events
        (
            event_id,
            aggregate_id,
            event_type,
            payload,
            status,
            retry_count,
            created_at
        )
        VALUES
        (
            UUID(),
            NEW.transaction_reference,
            NEW.transaction_type,
            JSON_OBJECT(
                'transactionReference',
                NEW.transaction_reference
            ),
            'PENDING',
            0,
            NOW()
        );

    END IF;

END$$

DELIMITER ;

INSERT INTO outbox_events
(
    event_id,
    aggregate_id,
    event_type,
    payload,
    status,
    retry_count,
    created_at
)
SELECT
    UUID(),
    l.transaction_reference,
    l.transaction_type,
    JSON_OBJECT(
        'transactionReference',
        l.transaction_reference
    ),
    'PENDING',
    0,
    NOW()
FROM ledger_entries l
WHERE l.transaction_type IN ('DEPOSIT', 'WITHDRAWAL')
AND NOT EXISTS
(
    SELECT 1
    FROM outbox_events o
    WHERE o.aggregate_id = l.transaction_reference
);
