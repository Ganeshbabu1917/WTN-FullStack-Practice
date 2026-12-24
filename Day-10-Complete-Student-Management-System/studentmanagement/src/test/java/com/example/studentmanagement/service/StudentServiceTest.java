package com.example.studentmanagement.service;

import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.StudentRepository;
import com.example.studentmanagement.repository.DepartmentRepository;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.exception.DuplicateStudentException;
import com.example.studentmanagement.exception.InvalidMarksException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private StudentService service;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student(
            999,
            "Test Student",
            "CSE",
            "teststudent@example.com",
            85
        );
    }

    // Test 1: Create student
    @Test
    void testAddStudent() {

        when(repository.existsById(999))
                .thenReturn(false);

        when(repository.save(student))
                .thenReturn(student);

        Student result = service.addStudent(student);

        assertNotNull(result);
        assertEquals(999, result.getStudentId());
        assertEquals("Test Student", result.getStudentName());

        verify(repository).save(student);
    }

    // Test 2: Retrieve all students
    @Test
    void testGetAllStudents() {

        when(repository.findAll())
                .thenReturn(List.of(student));

        List<Student> result = service.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("Test Student",
                result.get(0).getStudentName());

        verify(repository).findAll();
    }

    // Test 3: Retrieve student by ID
    @Test
    void testGetStudentById() {

        when(repository.findById(999))
                .thenReturn(Optional.of(student));

        Student result = service.getStudentById(999);

        assertEquals(999, result.getStudentId());
        assertEquals(85.0, result.getMarks());

        verify(repository).findById(999);
    }

    // Test 4: Student not found
    @Test
    void testStudentNotFound() {

        when(repository.findById(999))
                .thenReturn(Optional.empty());

        assertThrows(
            StudentNotFoundException.class,
            () -> service.getStudentById(999)
        );
    }

    // Test 5: Duplicate student
    @Test
    void testDuplicateStudent() {

        when(repository.existsById(999))
                .thenReturn(true);

        assertThrows(
            DuplicateStudentException.class,
            () -> service.addStudent(student)
        );

        verify(repository, never()).save(any());
    }

    // Test 6: Invalid marks
    @Test
    void testInvalidMarks() {

        student.setMarks(150);

        assertThrows(
            InvalidMarksException.class,
            () -> service.addStudent(student)
        );

        verify(repository, never()).save(any());
    }

    // Test 7: Delete student
    @Test
    void testDeleteStudent() {

        when(repository.findById(999))
                .thenReturn(Optional.of(student));

        service.deleteStudent(999);

        verify(repository).deleteById(999);
    }
}