# Day 02 - Spring Data JPA, Advanced JPA and Exception Handling

## Objective

Develop a Student Management System using Spring Boot,
Spring Data JPA, MySQL, entity relationships, JPQL queries,
and centralized exception handling.

## Technologies Used

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Postman
- Swagger UI
- Git and GitHub

## 1. Spring Data JPA

- MySQL database connectivity
- Entity and repository creation
- CRUD operations using JpaRepository
- Custom finder methods
- Database persistence verification

## 2. Advanced JPA

- Pagination
- Sorting by student name
- Sorting by marks
- Custom JPQL queries
- One-to-One relationship between Student and Address
- One-to-Many relationship between Department and Students
- Many-to-One relationship between Student and Department
- Many-to-Many relationship between Students and Courses

## 3. Exception Handling

- StudentNotFoundException
- DuplicateStudentException
- InvalidMarksException
- GlobalExceptionHandler
- Bean Validation
- Email and marks validation
- Appropriate HTTP status codes

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /students | Retrieve all students |
| GET | /students/{id} | Retrieve student by ID |
| POST | /students | Create student |
| PUT | /students/{id} | Update student |
| DELETE | /students/{id} | Delete student |
| GET | /students/department/{department} | Filter by department |
| GET | /students/name/{name} | Find by name |
| GET | /students/marks/{marks} | Filter by marks |
| GET | /students/pagination?page=0&size=2 | Pagination |
| GET | /students/sort/name | Sort by name |
| GET | /students/sort/marks | Sort by marks |
| GET | /students/top/{marks} | Find top students |
| GET | /students/average | Calculate average marks |
| GET | /students/search?department=CSE | JPQL department search |
| POST | /departments | Create department |
| POST | /courses | Create course |

## Database Tables

- students
- addresses
- departments
- courses
- student_courses
- marks

## Exception Handling Status Codes

| Scenario | HTTP Status |
|---|---|
| Student not found | 404 Not Found |
| Duplicate student | 409 Conflict |
| Invalid marks | 400 Bad Request |
| Invalid email | 400 Bad Request |

## How to Run

1. Install Java, Maven and MySQL.
2. Start the MySQL server.
3. Create the database:

```sql
CREATE DATABASE IF NOT EXISTS studentdb;
```

4. Configure the MySQL password as an environment variable
   named ADMIN.
5. Start the Spring Boot application:

```powershell
mvn spring-boot:run
```

6. Access the application:

- API: http://localhost:8080/students
- Swagger: http://localhost:8080/swagger-ui/index.html

## Execution Screenshots

The following screenshots document the API execution,
JPA queries, relationships, exception handling and
database verification.

### Execution Screenshot 1

![Screenshot 1](screenshots-day02/Screenshot%202026-12-23%20105206.png)

### Execution Screenshot 2

![Screenshot 2](screenshots-day02/Screenshot%202026-12-23%20105243.png)

### Execution Screenshot 3

![Screenshot 3](screenshots-day02/Screenshot%202026-12-23%20105320.png)

### Execution Screenshot 4

![Screenshot 4](screenshots-day02/Screenshot%202026-12-23%20105343.png)

### Execution Screenshot 5

![Screenshot 5](screenshots-day02/Screenshot%202026-12-23%20105641.png)

### Execution Screenshot 6

![Screenshot 6](screenshots-day02/Screenshot%202026-12-23%20105708.png)

### Execution Screenshot 7

![Screenshot 7](screenshots-day02/Screenshot%202026-12-23%20105732.png)

### Execution Screenshot 8

![Screenshot 8](screenshots-day02/Screenshot%202026-12-23%20105755.png)

### Execution Screenshot 9

![Screenshot 9](screenshots-day02/Screenshot%202026-12-23%20105817.png)

### Execution Screenshot 10

![Screenshot 10](screenshots-day02/Screenshot%202026-12-23%20105835.png)

### Execution Screenshot 11

![Screenshot 11](screenshots-day02/Screenshot%202026-12-23%20110347.png)

### Execution Screenshot 12

![Screenshot 12](screenshots-day02/Screenshot%202026-12-23%20110453.png)

### Execution Screenshot 13

![Screenshot 13](screenshots-day02/Screenshot%202026-12-23%20110617.png)

### Execution Screenshot 14

![Screenshot 14](screenshots-day02/Screenshot%202026-12-23%20110651.png)

### Execution Screenshot 15

![Screenshot 15](screenshots-day02/Screenshot%202026-12-23%20110721.png)

### Execution Screenshot 16

![Screenshot 16](screenshots-day02/Screenshot%202026-12-23%20110820.png)


## Conclusion

Implemented Spring Data JPA, advanced database queries,
entity relationships, validation and centralized exception
handling in the Student Management System as part of the
Wipro TalentNext Full Stack hands-on exercises.
