
package com.example.student_service.service;

import com.example.student_service.model.Student;
import com.example.student_service.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.*;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudentById(int id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found: " + id));
    }

    public Student addStudent(Student student) {

        if (student.getStudentId() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID must be positive");
        }

        if (repository.existsById(student.getStudentId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student already exists");
        }

        return repository.save(student);
    }

    public Student updateStudent(int id, Student student) {

        Student existing = getStudentById(id);

        existing.setStudentName(student.getStudentName());
        existing.setDepartment(student.getDepartment());
        existing.setEmail(student.getEmail());

        return repository.save(existing);
    }

    public void deleteStudent(int id) {

        Student existing = getStudentById(id);

        repository.delete(existing);
    }

    public List<Student> getByDepartment(String department) {

        return repository.findByDepartmentIgnoreCase(department);
    }

    public List<Student> searchByName(String name) {

        return repository.findByStudentNameContainingIgnoreCase(name);
    }

    public Page<Student> getPaginatedStudents(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size");
        }

        return repository.findAll(
                PageRequest.of(page, size, Sort.by("studentId")));
    }

    public List<Student> sortByName() {

        return repository.findAll(
                Sort.by(Sort.Direction.ASC, "studentName"));
    }
}
