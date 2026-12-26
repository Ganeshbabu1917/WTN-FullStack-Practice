# Database Documentation

## Database Architecture

Each business microservice owns its own MySQL database.

Cross-service communication uses REST APIs and Kafka.

## Database Inventory

| Database | Table | Purpose |
|---|---|---|
| banking_auth_db | users | Authentication and roles |
| banking_customer_db | customers | Customer profiles |
| banking_customer_db | beneficiaries | Saved recipients |
| banking_account_db | accounts | Bank account balances |
| banking_account_db | ledger_entries | Debit and credit records |
| banking_account_db | outbox_events | Durable event publishing |
| banking_transaction_db | transactions | Transaction history |
| banking_transfer_db | fund_transfers | Transfer requests |
| banking_notification_db | notifications | Customer notifications |

## Logical Entity Relationships

```mermaid
erDiagram
    USERS ||..o| CUSTOMERS : references
    CUSTOMERS ||--o{ BENEFICIARIES : owns
    CUSTOMERS ||..o{ ACCOUNTS : owns
    ACCOUNTS ||--o{ LEDGER_ENTRIES : records
    CUSTOMERS ||..o{ TRANSACTIONS : performs
    CUSTOMERS ||..o{ FUND_TRANSFERS : initiates
    CUSTOMERS ||..o{ NOTIFICATIONS : receives
```

Relationships across service databases are logical references rather than physical foreign keys.

## Financial Data Integrity

- Monetary values use DECIMAL precision.
- Account balances cannot be negative.
- Debit and credit operations are atomic.
- Ledger entries preserve before and after balances.
- Idempotency keys help prevent duplicate transfers.
- Unique constraints help prevent duplicate events.

## Database Initialization

Execute SQL scripts from the database directory in numerical order.

Create restricted database users separately.

Configure credentials through local environment variables.

Never commit database passwords or shared secrets.
