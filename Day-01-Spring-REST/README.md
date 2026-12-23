# Day 01 - Spring REST API Fundamentals

## Objective
Develop a Student Management application using Spring Boot REST APIs and perform CRUD operations using Postman.

## Technologies Used
- Java
- Spring Boot
- Spring Data JPA
- MySQL
- Maven
- Postman
- Swagger UI

## Student Model
- studentId
- studentName
- department
- email
- marks

## REST API Endpoints

| Method | Endpoint | Operation |
|--------|----------|-----------|
| GET | /students | Retrieve all students |
| POST | /students | Create student |
| GET | /students/{id} | Retrieve student by ID |
| PUT | /students/{id} | Update student |
| DELETE | /students/{id} | Delete student |

## Execution Screenshots

### 1. Swagger UI
![Swagger UI](screenshots/Screenshot%202026-12-23%20100557.png)

### 2. GET All Students
![GET All](screenshots/Screenshot%202026-12-23%20101438.png)

### 3. POST Student
![POST](screenshots/Screenshot%202026-12-23%20101646.png)

### 4. GET Student by ID
![GET By ID](screenshots/Screenshot%202026-12-23%20101738.png)

### 5. PUT Student
![PUT](screenshots/Screenshot%202026-12-23%20101823.png)

### 6. DELETE Student
![DELETE](screenshots/Screenshot%202026-12-23%20101910.png)

## Result
Implemented Spring Boot REST APIs to perform student CRUD operations with MySQL database connectivity.
