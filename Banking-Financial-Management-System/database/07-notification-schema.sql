USE banking_notification_db;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(36) NOT NULL,
    customer_id BIGINT NOT NULL,
    transaction_reference VARCHAR(50),
    notification_type VARCHAR(30) NOT NULL,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    channel VARCHAR(20) NOT NULL DEFAULT 'IN_APP',
    status VARCHAR(20) NOT NULL DEFAULT 'UNREAD',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at DATETIME NULL,

    INDEX idx_notification_customer (customer_id),
    INDEX idx_notification_status (status),

    CONSTRAINT uk_notification_event
        UNIQUE (event_id, customer_id, notification_type),

    CONSTRAINT chk_notification_type
        CHECK (notification_type IN (
            'ACCOUNT_CREATED',
            'DEPOSIT',
            'WITHDRAWAL',
            'TRANSFER_SENT',
            'TRANSFER_RECEIVED'
        )),

    CONSTRAINT chk_notification_channel
        CHECK (channel = 'IN_APP'),

    CONSTRAINT chk_notification_status
        CHECK (status IN ('UNREAD', 'READ'))
);
