USE banking_transaction_db;

CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(36) NOT NULL,
    transaction_reference VARCHAR(50) NOT NULL,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    account_number VARCHAR(20) NOT NULL,
    counterparty_account_number VARCHAR(20),
    transaction_type VARCHAR(20) NOT NULL,
    entry_type VARCHAR(10) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    balance_before DECIMAL(19,2) NOT NULL,
    balance_after DECIMAL(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    description VARCHAR(255),
    transaction_date DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_transaction_customer (customer_id),
    INDEX idx_transaction_account (account_id),
    INDEX idx_transaction_reference (transaction_reference),
    INDEX idx_transaction_date (transaction_date),

    CONSTRAINT uk_transaction_event
        UNIQUE (event_id, account_id, entry_type),

    CONSTRAINT uk_transaction_reference_entry
        UNIQUE (transaction_reference, account_id, entry_type),

    CONSTRAINT chk_transaction_type
        CHECK (transaction_type IN (
            'DEPOSIT', 'WITHDRAWAL', 'TRANSFER'
        )),

    CONSTRAINT chk_transaction_entry_type
        CHECK (entry_type IN ('DEBIT', 'CREDIT')),

    CONSTRAINT chk_transaction_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transaction_balances
        CHECK (balance_before >= 0 AND balance_after >= 0),

    CONSTRAINT chk_transaction_status
        CHECK (status = 'SUCCESS')
);
