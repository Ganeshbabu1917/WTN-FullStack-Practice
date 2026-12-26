# Banking and Financial Management System

## Project Overview

A full-stack microservices-based banking application developed as part of the Wipro TalentNext Full Stack Development program.

The system provides customer banking operations, secure authentication, account management, fund transfers, transaction tracking, notifications and administrative management.

This project uses simulated money for educational purposes.

## Customer Features

- Customer registration and login
- JWT authentication
- Customer profile management
- Savings and current accounts
- Balance checking
- Deposit and withdrawal
- Fund transfer
- Beneficiary management
- Transaction history
- Transaction receipts
- In-app notifications

## Admin Features

- Admin dashboard
- Customer management
- Account management
- Account status management
- Transaction monitoring
- Fund transfer monitoring
- Financial reports
- CSV export
- Notification monitoring

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React JS, Vite, Axios |
| Backend | Java 25, Spring Boot |
| Security | Spring Security, JWT |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Communication | OpenFeign |
| Event Streaming | Apache Kafka |
| API Documentation | Swagger, OpenAPI |
| Build Tools | Maven, npm |
| Automation | PowerShell |
| Version Control | Git, GitHub |

## System Architecture

```mermaid
flowchart TD
    U[Customer and Admin] --> R[React Frontend]
    R --> G[API Gateway]
    G --> A[AuthService]
    G --> C[CustomerService]
    G --> AC[AccountService]
    G --> T[TransactionService]
    G --> F[FundTransferService]
    G --> N[NotificationService]
    E[Eureka Discovery Server]
    G -.-> E
    A -.-> E
    C -.-> E
    AC -.-> E
    T -.-> E
    F -.-> E
    N -.-> E
    A --> D1[(Auth DB)]
    C --> D2[(Customer DB)]
    AC --> D3[(Account DB)]
    T --> D4[(Transaction DB)]
    F --> D5[(Transfer DB)]
    N --> D6[(Notification DB)]
    F -->|OpenFeign| AC
    AC -->|OpenFeign| C
    AC -->|Outbox Events| K[Apache Kafka]
    K --> T
    K --> N
```

## Microservices and Ports

| Service | Port |
|---|---:|
| React Frontend | 5173 |
| Discovery Server | 8761 |
| API Gateway | 8080 |
| AuthService | 8081 |
| CustomerService | 8082 |
| AccountService | 8083 |
| TransactionService | 8084 |
| FundTransferService | 8085 |
| NotificationService | 8086 |
| MySQL | 3306 |
| Kafka | 9092 |

## Database Design

| Database | Tables |
|---|---|
| banking_auth_db | users |
| banking_customer_db | customers, beneficiaries |
| banking_account_db | accounts, ledger_entries, outbox_events |
| banking_transaction_db | transactions |
| banking_transfer_db | fund_transfers |
| banking_notification_db | notifications |

Database initialization scripts are available in the database directory.

## Fund Transfer Workflow

1. Customer authenticates using JWT.
2. Customer selects sender account and beneficiary.
3. FundTransferService validates the request.
4. AccountService validates ownership and balance.
5. Sender debit and receiver credit occur atomically.
6. A unique transaction reference identifies the transfer.
7. Ledger records and outbox events are persisted.
8. Kafka distributes transaction events.
9. TransactionService records transaction history.
10. NotificationService generates notifications.

## Security Features

- BCrypt password hashing
- JWT authentication
- Role-based authorization
- Account ownership validation
- Input validation
- Internal endpoint protection
- Security response headers
- Restricted database users
- Externalized credentials
- Transfer idempotency
- Atomic financial operations

## Project Structure

```text
Banking-Financial-Management-System/
    backend/
        discovery-server/
        api-gateway/
        auth-service/
        customer-service/
        account-service/
        transaction-service/
        fund-transfer-service/
        notification-service/
    frontend/
    database/
    docs/
        screenshots/
        ARCHITECTURE.md
        DATABASE.md
    scripts/
        start-all.ps1
        stop-all.ps1
    README.md
```

## Prerequisites

- Java JDK 25
- Maven
- Node.js and npm
- MySQL Server
- Apache Kafka
- Windows PowerShell
- Git

## Installation

1. Clone the repository.
2. Navigate to the Banking-Financial-Management-System directory.
3. Execute database initialization scripts in numerical order.
4. Create restricted MySQL database users.
5. Configure database passwords and shared secrets.
6. Install frontend dependencies using npm install.
7. Configure the Kafka installation path in the startup script.

## Credential Configuration

The startup script loads Windows-encrypted credentials from:

```text
%LOCALAPPDATA%\BankingSystem
```

Required files:

- auth-db-password.txt
- customer-db-password.txt
- account-db-password.txt
- transaction-db-password.txt
- transfer-db-password.txt
- notification-db-password.txt
- jwt-secret.txt
- internal-secret.txt

These credentials must be provisioned locally and are not included in the repository.

## Start Application

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\start-all.ps1
```

## Stop Application

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\stop-all.ps1
```

The shutdown script preserves MySQL and Kafka.

## Application URLs

- Frontend: http://localhost:5173
- API Gateway: http://localhost:8080
- Eureka Dashboard: http://localhost:8761

## Swagger Documentation

| Service | URL |
|---|---|
| AuthService | http://localhost:8081/swagger-ui.html |
| CustomerService | http://localhost:8082/swagger-ui.html |
| AccountService | http://localhost:8083/swagger-ui.html |
| TransactionService | http://localhost:8084/swagger-ui.html |
| FundTransferService | http://localhost:8085/swagger-ui.html |
| NotificationService | http://localhost:8086/swagger-ui.html |

## Additional Documentation

- [System Architecture](docs/ARCHITECTURE.md)
- [Database Documentation](docs/DATABASE.md)

## Implementation Status

All eight mandatory banking modules have been implemented.

The application has been manually exercised during development.

Automatic startup of all required services has been demonstrated.

Swagger configuration has been compiled successfully.

A complete automated test suite and formal end-to-end test report are not included.

## Application Screenshots


### Screenshot 1

![Application Screenshot 1](docs/screenshots/Screenshot%202026-12-27%20003217.png)

### Screenshot 2

![Application Screenshot 2](docs/screenshots/Screenshot%202026-12-27%20012104.png)

### Screenshot 3

![Application Screenshot 3](docs/screenshots/Screenshot%202026-12-27%20012203.png)

### Screenshot 4

![Application Screenshot 4](docs/screenshots/Screenshot%202026-12-27%20012220.png)

### Screenshot 5

![Application Screenshot 5](docs/screenshots/Screenshot%202026-12-27%20012235.png)

### Screenshot 6

![Application Screenshot 6](docs/screenshots/Screenshot%202026-12-27%20012257.png)

### Screenshot 7

![Application Screenshot 7](docs/screenshots/Screenshot%202026-12-27%20012325.png)

### Screenshot 8

![Application Screenshot 8](docs/screenshots/Screenshot%202026-12-27%20012349.png)

### Screenshot 9

![Application Screenshot 9](docs/screenshots/Screenshot%202026-12-27%20012403.png)

### Screenshot 10

![Application Screenshot 10](docs/screenshots/Screenshot%202026-12-27%20012420.png)

### Screenshot 11

![Application Screenshot 11](docs/screenshots/Screenshot%202026-12-27%20012434.png)

### Screenshot 12

![Application Screenshot 12](docs/screenshots/Screenshot%202026-12-27%20012603.png)

### Screenshot 13

![Application Screenshot 13](docs/screenshots/Screenshot%202026-12-27%20012620.png)

### Screenshot 14

![Application Screenshot 14](docs/screenshots/Screenshot%202026-12-27%20012639.png)

### Screenshot 15

![Application Screenshot 15](docs/screenshots/Screenshot%202026-12-27%20012653.png)

### Screenshot 16

![Application Screenshot 16](docs/screenshots/Screenshot%202026-12-27%20012713.png)

### Screenshot 17

![Application Screenshot 17](docs/screenshots/Screenshot%202026-12-27%20012728.png)

## Developer

Ganesh Babu

Wipro TalentNext - Full Stack Development

## Disclaimer

This project is an educational banking simulation.

It does not process real financial transactions and is not intended for production banking use.
