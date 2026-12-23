package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.service.StudentService;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.exception.DuplicateStudentException;
import com.example.studentmanagement.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StudentControllerTest {

    private MockMvc mockMvc;
    private StudentService service;
    private Student student;

    private final String studentJson = """
        {
          "studentId": 999,
          "studentName": "Test Student",
          "department": "CSE",
          "email": "teststudent@example.com",
          "marks": 85
        }
        """;

    @BeforeEach
    void setUp() {

        service = mock(StudentService.class);

        student = new Student(
            999,
            "Test Student",
            "CSE",
            "teststudent@example.com",
            85
        );

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new StudentController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    // Test 1: GET all students
    @Test
    void testGetAllStudents() throws Exception {

        when(service.getAllStudents())
                .thenReturn(List.of(student));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(999))
                .andExpect(jsonPath("$[0].studentName")
                        .value("Test Student"));
    }

    // Test 2: GET student by ID
    @Test
    void testGetStudentById() throws Exception {

        when(service.getStudentById(999))
                .thenReturn(student);

        mockMvc.perform(get("/students/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(999));
    }

    // Test 3: POST student
    @Test
    void testCreateStudent() throws Exception {

        when(service.addStudent(any(Student.class)))
                .thenReturn(student);

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(studentJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName")
                        .value("Test Student"));
    }

    // Test 4: PUT student
    @Test
    void testUpdateStudent() throws Exception {

        when(service.updateStudent(eq(999), any(Student.class)))
                .thenReturn(student);

        mockMvc.perform(put("/students/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(studentJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(999));
    }

    // Test 5: DELETE student
    @Test
    void testDeleteStudent() throws Exception {

        mockMvc.perform(delete("/students/999"))
                .andExpect(status().isNoContent());

        verify(service).deleteStudent(999);
    }

    // Test 6: Student not found
    @Test
    void testStudentNotFound() throws Exception {

        when(service.getStudentById(999))
                .thenThrow(new StudentNotFoundException(
                        "Student not found"));

        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound());
    }

    // Test 7: Duplicate student
    @Test
    void testDuplicateStudent() throws Exception {

        when(service.addStudent(any(Student.class)))
                .thenThrow(new DuplicateStudentException(
                        "Student already exists"));

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(studentJson))
                .andExpect(status().isConflict());
    }

    // Test 8: Invalid marks
    @Test
    void testInvalidMarks() throws Exception {

        String invalidJson =
                studentJson.replace("\"marks\": 85",
                                    "\"marks\": 150");

        mockMvc.perform(post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(service, never()).addStudent(any());
    }
}