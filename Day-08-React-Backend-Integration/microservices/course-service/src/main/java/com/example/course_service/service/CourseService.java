
package com.example.course_service.service;

import com.example.course_service.model.Course;
import com.example.course_service.repository.CourseRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    public List<Course> getAllCourses() {
        return repository.findAll();
    }

    public Course getCourseById(int id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Course not found: " + id));
    }

    public Course addCourse(Course course) {

        if (repository.existsById(course.getCourseId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course ID already exists");
        }

        return repository.save(course);
    }

    public Course updateCourse(int id, Course course) {

        Course existing = getCourseById(id);

        existing.setCourseName(course.getCourseName());
        existing.setDescription(course.getDescription());
        existing.setCredits(course.getCredits());

        return repository.save(existing);
    }

    public void deleteCourse(int id) {
        Course course = getCourseById(id);
        repository.delete(course);
    }

    public List<Course> searchByName(String name) {
        return repository
                .findByCourseNameContainingIgnoreCase(name);
    }

    public List<Course> getByCredits(int credits) {
        return repository.findByCredits(credits);
    }

    public Page<Course> getPaginatedCourses(
            int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size");
        }

        return repository.findAll(
                PageRequest.of(page, size,
                        Sort.by("courseId")));
    }

    public List<Course> sortByName() {
        return repository.findAll(
                Sort.by("courseName").ascending());
    }
}
