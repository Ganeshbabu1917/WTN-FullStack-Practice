
package com.example.course_service.repository;

import com.example.course_service.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseRepository
        extends JpaRepository<Course, Integer> {

    List<Course> findByCourseNameContainingIgnoreCase(
            String courseName);

    List<Course> findByCredits(int credits);
}
