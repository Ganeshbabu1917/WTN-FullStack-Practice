# Day 05 – Resilience4J, Apache Kafka and Generative AI

## Objective

To implement fault tolerance, asynchronous event communication and AI-assisted backend evaluation in a Spring Boot microservices application.

## Technologies Used

- Java
- Spring Boot
- Spring Cloud
- Resilience4J
- Apache Kafka
- OpenFeign
- Netflix Eureka
- MySQL
- Generative AI
- Postman

## 1. Resilience4J

Resilience4J is implemented in Marks Service to handle failures when communicating with Student Service and Course Service.

### Features

- Circuit breaker
- Retry mechanism using manual retry logic
- Fallback handling
- Failure rate monitoring
- Service availability management

### Circuit Breaker Configuration

| Property | Value |
|---|---|
| Sliding window size | 10 |
| Minimum number of calls | 5 |
| Failure rate threshold | 50% |
| Open state duration | 10 seconds |
| Half-open permitted calls | 3 |

### Circuit Breaker States

- CLOSED: Requests are processed normally.
- OPEN: Requests to the failing dependency are blocked.
- HALF_OPEN: Limited requests are permitted to check service recovery.

When a dependent service is unavailable, the fallback returns a 503 Service Unavailable response.

## 2. Apache Kafka

Apache Kafka is used for asynchronous event communication.

### Configuration

| Property | Value |
|---|---|
| Bootstrap server | localhost:9092 |
| Implemented topic | marks-events |
| Consumer group | marks-group |
| Key serializer | StringSerializer |
| Value serializer | StringSerializer |

### Implemented Events

- MARKS_CREATED
- MARKS_UPDATED
- MARKS_DELETED

The Kafka producer publishes events after marks operations. The Kafka consumer listens to the topic and logs received messages.

## 3. Architecture

```mermaid
flowchart TD
    A[Client] --> B[API Gateway]
    B --> C[Marks Service]
    C --> D[Resilience4J Circuit Breaker]
    D --> E[Student Service]
    D --> F[Course Service]
    D --> G[Fallback Response]
    C --> H[Kafka Producer]
    H --> I[marks-events Topic]
    I --> J[Kafka Consumer]
    C --> K[(Marks Database)]
```

## 4. Generative AI Backend Evaluation

Generative AI was used for:

- Test case generation
- Exception analysis
- Backend code review
- SQL query generation
- Application improvement suggestions

Detailed documentation: [GenAI Backend Evaluation](./GenAI-Backend-Evaluation.md)

## 5. Execution Instructions

1. Start MySQL.
2. Start the Eureka Discovery Server.
3. Start Apache Kafka on port 9092.
4. Configure the required database credentials and shared JWT secret using environment variables.
5. Start Student, Course, Marks and Auth services.
6. Start API Gateway.
7. Test the REST endpoints using Postman and an authorized JWT token.

## 6. Implementation Scope and Limitations

This exercise demonstrates Resilience4J through Marks Service calling Student and Course services.

Kafka event publishing and consumption are implemented using the marks-events topic.

The student-events topic has been created, but student registration event publishing and consumption are not implemented.

The specific Student-to-Course circuit breaker exercise remains pending. Full circuit breaker state transition and Kafka event delivery testing also remain pending.

## Conclusion

This hands-on exercise demonstrates fault tolerance, asynchronous messaging and AI-assisted backend evaluation using Spring Boot microservices.