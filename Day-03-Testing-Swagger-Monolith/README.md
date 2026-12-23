
# Day 03 - Spring Testing, Swagger and Monolithic Architecture

## Objective

Implement automated testing, REST API documentation and monolithic architecture using Spring Boot.

## Technologies Used

- Java 21
- Spring Boot
- Spring Data JPA
- MySQL
- JUnit 5
- Mockito
- MockMvc
- Swagger / OpenAPI
- Maven

## Exercise 1: Spring Boot Testing

- JUnit and Mockito: 7 tests passed
- MockMvc: 8 tests passed
- Total verified tests: 15
- Failures: 0
- Errors: 0

A Spring Boot context test is also included.

## Exercise 2: Swagger and OpenAPI

- API operation summaries
- Request and response schemas
- HTTP response codes
- Interactive REST API execution

Swagger URL:

http://localhost:8080/swagger-ui/index.html

| Method | Endpoint | Response Codes |
|---|---|---|
| GET | /students | 200 |
| GET | /students/{id} | 200, 404 |
| POST | /students | 201, 400, 409 |
| PUT | /students/{id} | 200, 400, 404 |
| DELETE | /students/{id} | 204, 404 |

## Exercise 3: Monolithic Architecture

The application contains Student, Course, Department and Marks modules within a single Spring Boot application using a shared MySQL database.

### Architecture Diagram

```mermaid
flowchart TD
    A[Postman / Swagger UI]
    subgraph B[Spring Boot Monolith - Port 8080]
        C[Student Module]
        D[Course Module]
        E[Department Module]
        F[Marks Module]
        G[Services and Repositories]
        C --> G
        D --> G
        E --> G
        F --> G
    end
    A --> C
    A --> D
    A --> E
    A --> F
    G --> H[(MySQL - studentdb)]
```

## Monolithic vs Microservices

| Feature | Monolithic | Microservices |
|---|---|---|
| Deployment | Single application | Independent services |
| Database | Shared | Separate databases preferred |
| Communication | Internal calls | Network calls |
| Scaling | Entire application | Individual services |
| Complexity | Lower initially | Higher |

## How to Run

1. Start MySQL.
2. Create the studentdb database if required.
3. Set the ADMIN environment variable to the database password.
4. Run mvn spring-boot:run.
5. Open Swagger UI.

## Run Tests

```bash
mvn test
```

The full context test requires MySQL configuration.

## Screenshots

### Screenshot 1

![Screenshot 1](screenshots-day03/Screenshot%202026-12-23%20111710.png)

### Screenshot 2

![Screenshot 2](screenshots-day03/Screenshot%202026-12-23%20111837.png)

### Screenshot 3

![Screenshot 3](screenshots-day03/Screenshot%202026-12-23%20112421.png)
