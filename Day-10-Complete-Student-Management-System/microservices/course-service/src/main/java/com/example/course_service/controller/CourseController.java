
package com.example.course_service.controller;

import com.example.course_service.model.Course;
import com.example.course_service.service.CourseService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/courses")
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:5173",
        "http://localhost:4200"
})
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @GetMapping
    public List<Course> getAllCourses() {
        return service.getAllCourses();
    }

    @GetMapping("/{id}")
    public Course getCourseById(@PathVariable int id) {
        return service.getCourseById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Course addCourse(
            @Valid @RequestBody Course course) {
        return service.addCourse(course);
    }

    @PutMapping("/{id}")
    public Course updateCourse(
            @PathVariable int id,
            @Valid @RequestBody Course course) {
        return service.updateCourse(id, course);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable int id) {
        service.deleteCourse(id);
    }

    @GetMapping("/search")
    public List<Course> searchByName(
            @RequestParam String name) {
        return service.searchByName(name);
    }

    @GetMapping("/credits/{credits}")
    public List<Course> getByCredits(
            @PathVariable int credits) {
        return service.getByCredits(credits);
    }

    @GetMapping("/pagination")
    public Page<Course> getPaginatedCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return service.getPaginatedCourses(page, size);
    }

    @GetMapping("/sort/name")
    public List<Course> sortByName() {
        return service.sortByName();
    }
}
