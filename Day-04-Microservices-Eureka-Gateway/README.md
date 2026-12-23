# Day 04 – Microservices, Eureka, OpenFeign and API Gateway

## Objective

To implement a distributed Student Management System using Spring Boot microservices, independent databases, service discovery, inter-service communication and centralized API routing.

## Technologies Used

- Java
- Spring Boot
- Spring Cloud
- Spring Data JPA
- MySQL
- Netflix Eureka
- OpenFeign
- Spring Cloud Gateway
- Spring Security and JWT
- Maven
- Postman

## 1. Microservices Architecture

The Student Management System is divided into independent services.

| Service | Port | Database |
|---|---|---|
| Student Service | 8081 | student_service_db |
| Course Service | 8082 | course_service_db |
| Marks Service | 8083 | marks_service_db |
| API Gateway | 8084 | Not required |
| Auth Service | 8085 | auth_service_db |
| Eureka Server | 8761 | Not required |

Each application service manages its own responsibilities and database.

## 2. Architecture Diagram

```mermaid
flowchart TD
    A[React / Postman] --> B[API Gateway - 8084]
    B --> C[Student Service - 8081]
    B --> D[Course Service - 8082]
    B --> E[Marks Service - 8083]
    B --> F[Auth Service - 8085]
    C --> G[(Student Database)]
    D --> H[(Course Database)]
    E --> I[(Marks Database)]
    F --> J[(Auth Database)]
    E -->|OpenFeign| C
    E -->|OpenFeign| D
    B -.-> K[Eureka Server - 8761]
    C -.-> K
    D -.-> K
    E -.-> K
    F -.-> K
```

## 3. Netflix Eureka

Eureka provides centralized service registration and discovery.

Registered applications:

- STUDENT-SERVICE
- COURSE-SERVICE
- MARKS-SERVICE
- AUTH-SERVICE
- API-GATEWAY

Eureka Dashboard: http://localhost:8761

## 4. OpenFeign Communication

Marks Service uses OpenFeign clients to communicate with Student Service and Course Service.

Before creating or updating marks, the service validates the student and course identifiers.

Service discovery and client-side load balancing are used for inter-service communication.

## 5. API Gateway

Spring Cloud Gateway provides a centralized entry point for client requests.

| Method | Direct Service Endpoint | Gateway Endpoint |
|---|---|---|
| GET | localhost:8081/students | localhost:8084/students |
| GET | localhost:8082/courses | localhost:8084/courses |
| GET | localhost:8083/marks | localhost:8084/marks |
| POST | localhost:8085/auth/login | localhost:8084/auth/login |

The gateway routes requests using Eureka service discovery.

## 6. Security

- JWT-based authentication
- Role-based authorization
- ADMIN and STUDENT roles
- Protected REST endpoints
- Bearer Token authentication in Postman

## 7. Monolithic vs Microservices Architecture

| Monolithic | Microservices |
|---|---|
| Single application | Multiple independent applications |
| Shared database | Separate service databases |
| Combined deployment | Independent deployment |
| Application-level scaling | Individual service scaling |
| Internal method calls | Network-based communication |

## 8. Execution Instructions

Prerequisites:

- Java and Maven
- MySQL Server
- Apache Kafka running on port 9092
- Required MySQL databases

Configure the ADMIN environment variable with the MySQL password and JWT_SECRET with a shared Base64-encoded signing key of at least 32 bytes.

Start the applications in the following order:

1. Eureka Server
2. Student Service
3. Course Service
4. Marks Service
5. Auth Service
6. API Gateway

Run the following command inside each service directory:

```bash
mvn spring-boot:run
```

Use an existing admin account or configure the Auth Service admin initializer to provision one.

## 9. Execution Screenshots

Execution evidence is available in the [screenshots-day04](./screenshots-day04) directory.

## 10. Verification Status

- Microservices implementation completed.
- Application startup completed.
- Eureka registration demonstrated.
- OpenFeign clients implemented.
- API Gateway routing implemented.
- Dedicated OpenFeign runtime verification pending.
- Additional /api-prefixed gateway routes pending.

## Conclusion

This hands-on exercise demonstrates distributed application development using Spring Boot, Netflix Eureka, OpenFeign, API Gateway and JWT-based security.
## Execution Evidence

### Screenshot 1

![Screenshot 1](./screenshots-day04/Screenshot%202026-12-23%20111710.png)

### Screenshot 2

![Screenshot 2](./screenshots-day04/Screenshot%202026-12-23%20111837.png)

### Screenshot 3

![Screenshot 3](./screenshots-day04/Screenshot%202026-12-23%20112421.png)

### Screenshot 4

![Screenshot 4](./screenshots-day04/Screenshot%202026-12-23%20113601.png)

### Screenshot 5

![Screenshot 5](./screenshots-day04/Screenshot%202026-12-23%20114242.png)

### Screenshot 6

![Screenshot 6](./screenshots-day04/Screenshot%202026-12-23%20114522.png)

### Screenshot 7

![Screenshot 7](./screenshots-day04/Screenshot%202026-12-23%20114557.png)

