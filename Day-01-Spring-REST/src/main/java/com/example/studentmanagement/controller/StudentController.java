package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:3000",
    "http://localhost:4200"
})
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable int id) {
        return service.getStudentById(id);
    }

    @PostMapping
    public ResponseEntity<Student> addStudent(
            @Valid @RequestBody Student student) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addStudent(student));
    }

    @PutMapping("/{id}")
    public Student updateStudent(
            @PathVariable int id,
            @Valid @RequestBody Student student) {

        return service.updateStudent(id, student);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable int id) {

        service.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/department/{department}")
    public List<Student> getByDepartment(
            @PathVariable String department) {

        return service.getByDepartment(department);
    }

    @GetMapping("/name/{name}")
    public List<Student> getByName(@PathVariable String name) {

        return service.getByName(name);
    }

    @GetMapping("/marks/{marks}")
    public List<Student> getByMarks(@PathVariable double marks) {

        return service.getByMarks(marks);
    }

    @GetMapping("/pagination")
    public Page<Student> getPaginatedStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return service.getPaginatedStudents(page, size);
    }

    @GetMapping("/sort/name")
    public List<Student> sortByName() {
        return service.sortByName();
    }

    @GetMapping("/sort/marks")
    public List<Student> sortByMarks() {
        return service.sortByMarks();
    }

    @GetMapping("/top/{marks}")
    public List<Student> getTopStudents(
            @PathVariable double marks) {

        return service.getTopStudents(marks);
    }

    @GetMapping("/average")
    public Double getAverageMarks() {
        return service.getAverageMarks();
    }

    @GetMapping("/search")
    public List<Student> searchDepartment(
            @RequestParam String department) {

        return service.searchDepartment(department);
    }
}