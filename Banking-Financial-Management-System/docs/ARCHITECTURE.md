# System Architecture

## Architecture Overview

The application uses microservices architecture with React, Spring Boot, Eureka, API Gateway, MySQL and Kafka.

```mermaid
flowchart TD
    UI[React Frontend] --> GW[API Gateway]
    GW --> AUTH[AuthService]
    GW --> CUSTOMER[CustomerService]
    GW --> ACCOUNT[AccountService]
    GW --> TRANS[TransactionService]
    GW --> FUND[FundTransferService]
    GW --> NOTIFY[NotificationService]
    DISCOVERY[Eureka Discovery Server]
    GW -.-> DISCOVERY
    AUTH -.-> DISCOVERY
    CUSTOMER -.-> DISCOVERY
    ACCOUNT -.-> DISCOVERY
    TRANS -.-> DISCOVERY
    FUND -.-> DISCOVERY
    NOTIFY -.-> DISCOVERY
    FUND -->|OpenFeign| ACCOUNT
    ACCOUNT -->|OpenFeign| CUSTOMER
    ACCOUNT --> OUTBOX[Transactional Outbox]
    OUTBOX --> KAFKA[Apache Kafka]
    KAFKA --> TRANS
    KAFKA --> NOTIFY
    AUTH --> ADB[(Auth DB)]
    CUSTOMER --> CDB[(Customer DB)]
    ACCOUNT --> ACDB[(Account DB)]
    TRANS --> TDB[(Transaction DB)]
    FUND --> FDB[(Transfer DB)]
    NOTIFY --> NDB[(Notification DB)]
```

## Fund Transfer Sequence

```mermaid
sequenceDiagram
    actor Customer
    participant UI as React
    participant GW as Gateway
    participant FT as FundTransferService
    participant AS as AccountService
    participant DB as Account Database
    participant K as Kafka
    participant TS as TransactionService
    participant NS as NotificationService

    Customer->>UI: Submit transfer
    UI->>GW: Request with JWT
    GW->>FT: Forward request
    FT->>AS: Internal transfer
    AS->>DB: Validate and lock accounts
    AS->>DB: Debit, credit, ledger and outbox
    DB-->>AS: Commit transaction
    AS-->>FT: Transfer reference
    FT-->>GW: Transfer response
    GW-->>UI: Success receipt
    AS->>K: Publish event
    K->>TS: Record transaction
    K->>NS: Create notification
```

## Design Principles

- Independent business microservices
- Database ownership per service
- Centralized API routing
- JWT authentication
- Role-based authorization
- Atomic financial operations
- Event-driven architecture
- Idempotent event processing
- Externalized credentials

## Deployment Scope

The current implementation is designed for local educational use.

Production deployment requires additional security, monitoring and availability controls.
