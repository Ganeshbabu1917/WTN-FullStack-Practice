# Day 08 – React Backend Integration

## Objective

To integrate a React frontend with Spring Boot microservices using REST APIs, Axios and JWT authentication.

## Technologies Used

- React JS
- Axios
- React Router
- Context API
- Spring Boot
- Spring Security
- Spring Cloud Gateway
- Netflix Eureka
- OpenFeign
- Resilience4J
- Apache Kafka
- MySQL
- JWT Authentication

## Application Architecture

```mermaid
flowchart TD
    A[React Frontend] --> B[Axios]
    B --> C[API Gateway]
    C --> D[Student Service]
    C --> E[Course Service]
    C --> F[Marks Service]
    C --> G[Auth Service]
    D --> H[(Student Database)]
    E --> I[(Course Database)]
    F --> J[(Marks Database)]
    G --> K[(Auth Database)]
    F --> L[Apache Kafka]
    F --> D
    F --> E
```

## Application Services

| Service | Port |
|---|---|
| React Frontend | 5173 |
| Student Service | 8081 |
| Course Service | 8082 |
| Marks Service | 8083 |
| API Gateway | 8084 |
| Auth Service | 8085 |
| Eureka Discovery Server | 8761 |
| Apache Kafka | 9092 |
| MySQL | 3306 |

## Features Implemented

- REST API integration using Axios
- Student, Course and Marks CRUD operations
- User registration and login
- JWT authentication
- Role-based authorization
- Protected routes
- Admin dashboard
- Student dashboard
- Student account linking
- Total and average marks calculation
- Database persistence
- Microservice communication

## REST API Integration

| Endpoint | Purpose |
|---|---|
| /auth/login | User authentication |
| /auth/register | User registration |
| /students | Student management |
| /courses | Course management |
| /marks | Marks management |
| /marks/total/{studentId} | Total marks |
| /marks/average/{studentId} | Average marks |

The React frontend communicates with backend services through the API Gateway on port 8084. Axios interceptors attach JWT authorization tokens to protected requests.

## Execution Instructions

1. Install Java, Maven, Node.js, MySQL and Apache Kafka.
2. Create the required MySQL databases: student_service_db, course_service_db, marks_service_db and auth_service_db.
3. Configure database credentials using the ADMIN environment variable.
4. Configure a shared JWT_SECRET for the secured services.
5. Start Eureka Discovery Server.
6. Start Apache Kafka.
7. Start Student, Course, Marks and Auth services.
8. Start API Gateway.
9. Navigate to the student-frontend directory.
10. Execute `npm install`.
11. Execute `npm run dev`.
12. Open http://localhost:5173.

An authorized account must be provisioned before accessing protected features.

## Implementation Scope

The existing integrated Student Management System is reused for this hands-on exercise. Comprehensive end-to-end testing of every operation and separate Node.js routing exercises have not been verified.

## Conclusion

This exercise demonstrates full-stack application integration using React, Spring Boot microservices, REST APIs, authentication and MySQL database connectivity.
## Execution Screenshots

### Screenshot 1

![Screenshot 1](./screenshots/Screenshot%202026-12-24%20115019.png)

### Screenshot 2

![Screenshot 2](./screenshots/Screenshot%202026-12-24%20115050.png)

