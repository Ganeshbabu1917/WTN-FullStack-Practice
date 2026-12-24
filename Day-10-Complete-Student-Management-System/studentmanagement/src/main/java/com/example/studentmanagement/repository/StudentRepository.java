package com.example.studentmanagement.repository;

import com.example.studentmanagement.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    List<Student> findByDepartment(String department);

    List<Student> findByStudentName(String studentName);

    List<Student> findByMarksGreaterThan(double marks);

    @Query("SELECT s FROM Student s WHERE s.marks >= :marks")
    List<Student> findTopStudents(@Param("marks") double marks);

    @Query("SELECT AVG(s.marks) FROM Student s")
    Double findAverageMarks();

    @Query("SELECT s FROM Student s WHERE s.department = :department")
    List<Student> searchByDepartment(
            @Param("department") String department);
}