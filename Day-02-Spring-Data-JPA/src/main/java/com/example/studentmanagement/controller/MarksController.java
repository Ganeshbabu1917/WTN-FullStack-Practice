
package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Marks;
import com.example.studentmanagement.service.MarksService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/marks")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:3000",
    "http://localhost:4200"
})
public class MarksController {

    private final MarksService service;

    public MarksController(MarksService service) {
        this.service = service;
    }

    @GetMapping
    public List<Marks> getAllMarks() {
        return service.getAllMarks();
    }

    @GetMapping("/{id}")
    public Marks getMarksById(@PathVariable Long id) {

        return service.getMarksById(id);
    }

    @PostMapping
    public ResponseEntity<Marks> addMarks(
            @Valid @RequestBody Marks marks) {

        return ResponseEntity.status(201)
                .body(service.addMarks(marks));
    }

    @PutMapping("/{id}")
    public Marks updateMarks(
            @PathVariable Long id,
            @Valid @RequestBody Marks marks) {

        return service.updateMarks(id, marks);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMarks(
            @PathVariable Long id) {

        service.deleteMarks(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{studentId}")
    public List<Marks> getMarksByStudent(
            @PathVariable Integer studentId) {

        return service.getMarksByStudent(studentId);
    }

    @GetMapping("/subject/{subject}")
    public List<Marks> getMarksBySubject(
            @PathVariable String subject) {

        return service.getMarksBySubject(subject);
    }

    @GetMapping("/average/{studentId}")
    public double getAverageMarks(
            @PathVariable Integer studentId) {

        return service.getAverageMarks(studentId);
    }

    @GetMapping("/total/{studentId}")
    public double getTotalMarks(
            @PathVariable Integer studentId) {

        return service.getTotalMarks(studentId);
    }
}
