USE banking_transfer_db;

CREATE TABLE IF NOT EXISTS fund_transfers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_reference VARCHAR(50) NOT NULL UNIQUE,
    idempotency_key VARCHAR(100) NOT NULL,
    customer_id BIGINT NOT NULL,
    sender_account_number VARCHAR(20) NOT NULL,
    receiver_account_number VARCHAR(20) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    transfer_type VARCHAR(20) NOT NULL DEFAULT 'INTERNAL',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    remarks VARCHAR(255),
    failure_reason VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    completed_at DATETIME NULL,

    INDEX idx_transfer_customer (customer_id),
    INDEX idx_transfer_sender (sender_account_number),
    INDEX idx_transfer_receiver (receiver_account_number),
    INDEX idx_transfer_status (status),

    CONSTRAINT uk_transfer_idempotency
        UNIQUE (customer_id, idempotency_key),

    CONSTRAINT chk_transfer_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transfer_accounts
        CHECK (sender_account_number <> receiver_account_number),

    CONSTRAINT chk_transfer_type
        CHECK (transfer_type = 'INTERNAL'),

    CONSTRAINT chk_transfer_status
        CHECK (status IN (
            'PENDING', 'PROCESSING', 'SUCCESS', 'FAILED'
        ))
);
