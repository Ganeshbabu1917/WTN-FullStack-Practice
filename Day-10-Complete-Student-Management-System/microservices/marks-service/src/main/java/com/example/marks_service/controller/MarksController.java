
package com.example.marks_service.controller;

import com.example.marks_service.model.Marks;
import com.example.marks_service.service.MarksService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/marks")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:5173",
        "http://localhost:4200"
})
public class MarksController {

    private final MarksService service;

    public MarksController(MarksService service) {
        this.service = service;
    }

    // Get All Marks
    @GetMapping
    public List<Marks> getAllMarks() {

        return service.getAllMarks();
    }

    // Get Marks By ID
    @GetMapping("/{id}")
    public Marks getMarksById(@PathVariable int id) {

        return service.getMarksById(id);
    }

    // Create Marks
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Marks addMarks(
            @Valid @RequestBody Marks marks) {

        return service.addMarks(marks);
    }

    // Update Marks
    @PutMapping("/{id}")
    public Marks updateMarks(
            @PathVariable int id,
            @Valid @RequestBody Marks marks) {

        return service.updateMarks(id, marks);
    }

    // Delete Marks
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMarks(@PathVariable int id) {

        service.deleteMarks(id);
    }

    // Get Marks By Student ID
    @GetMapping("/student/{studentId}")
    public List<Marks> getByStudentId(
            @PathVariable int studentId) {

        return service.getByStudentId(studentId);
    }

    // Get Marks By Course ID
    @GetMapping("/course/{courseId}")
    public List<Marks> getByCourseId(
            @PathVariable int courseId) {

        return service.getByCourseId(courseId);
    }

    // Calculate Total Marks
    @GetMapping("/total/{studentId}")
    public long getTotalMarks(
            @PathVariable int studentId) {

        return service.getTotalMarks(studentId);
    }

    // Calculate Average Marks
    @GetMapping("/average/{studentId}")
    public double getAverageMarks(
            @PathVariable int studentId) {

        return service.getAverageMarks(studentId);
    }
}
