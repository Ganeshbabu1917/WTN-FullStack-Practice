package com.example.studentmanagement.service;

import com.example.studentmanagement.model.*;
import com.example.studentmanagement.repository.*;
import com.example.studentmanagement.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;

import java.util.ArrayList;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public StudentService(
            StudentRepository repository,
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository) {

        this.repository = repository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudentById(int id) {

        return repository.findById(id)
                .orElseThrow(() ->
                    new StudentNotFoundException(
                        "Student not found with ID: " + id));
    }

    @Transactional
    public Student addStudent(Student student) {

        if (repository.existsById(student.getStudentId())) {
            throw new DuplicateStudentException(
                    "Student ID already exists");
        }

        validateMarks(student.getMarks());
        resolveRelationships(student);

        return repository.save(student);
    }

    @Transactional
    public Student updateStudent(int id, Student updated) {

        Student student = getStudentById(id);

        validateMarks(updated.getMarks());
        resolveRelationships(updated);

        student.setStudentName(updated.getStudentName());
        student.setDepartment(updated.getDepartment());
        student.setEmail(updated.getEmail());
        student.setMarks(updated.getMarks());

        student.setAddress(updated.getAddress());
        student.setDepartmentDetails(updated.getDepartmentDetails());

        student.getCourses().clear();
        student.getCourses().addAll(updated.getCourses());

        return repository.save(student);
    }

    @Transactional
    public void deleteStudent(int id) {

        Student student = getStudentById(id);

        repository.delete(student);
    }

    public List<Student> getByDepartment(String department) {
        return repository.findByDepartment(department);
    }

    public List<Student> getByName(String name) {
        return repository.findByStudentName(name);
    }

    public List<Student> getByMarks(double marks) {
        return repository.findByMarksGreaterThan(marks);
    }

    public Page<Student> getPaginatedStudents(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid page number or page size");
        }

        return repository.findAll(
                PageRequest.of(page, size, Sort.by("studentId")));
    }

    public List<Student> sortByName() {

        return repository.findAll(
                Sort.by(Sort.Direction.ASC, "studentName"));
    }

    public List<Student> sortByMarks() {

        return repository.findAll(
                Sort.by(Sort.Direction.DESC, "marks"));
    }

    public List<Student> getTopStudents(double marks) {
        return repository.findTopStudents(marks);
    }

    public Double getAverageMarks() {
        return repository.findAverageMarks();
    }

    public List<Student> searchDepartment(String department) {
        return repository.searchByDepartment(department);
    }

    private void validateMarks(double marks) {

        if (!Double.isFinite(marks) || marks < 0 || marks > 100) {
            throw new InvalidMarksException(
                    "Marks must be between 0 and 100");
        }
    }

    private void resolveRelationships(Student student) {

        if (student.getDepartmentDetails() != null) {

            Long id = student.getDepartmentDetails().getId();

            if (id == null) {
                throw new IllegalArgumentException(
                        "Department ID is required");
            }

            Department department = departmentRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Department not found"));

            student.setDepartmentDetails(department);
            student.setDepartment(department.getName());
        }

        List<Course> courses = new ArrayList<>();

        if (student.getCourses() != null) {

            for (Course course : student.getCourses()) {

                if (course.getId() == null) {
                    throw new IllegalArgumentException(
                            "Course ID is required");
                }

                courses.add(courseRepository.findById(course.getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Course not found")));
            }
        }

        student.setCourses(courses);
    }
}