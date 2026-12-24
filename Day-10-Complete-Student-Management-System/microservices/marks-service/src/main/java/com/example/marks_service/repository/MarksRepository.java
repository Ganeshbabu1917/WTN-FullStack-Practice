
package com.example.marks_service.repository;

import com.example.marks_service.model.Marks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarksRepository extends JpaRepository<Marks, Integer> {

    List<Marks> findByStudentId(int studentId);

    List<Marks> findByCourseId(int courseId);

    boolean existsByStudentIdAndCourseId(
            int studentId, int courseId);

    boolean existsByStudentIdAndCourseIdAndMarksIdNot(
            int studentId, int courseId, int marksId);

    @Query("SELECT SUM(m.marks) FROM Marks m WHERE m.studentId = :studentId")
    Long getTotalMarks(@Param("studentId") int studentId);

    @Query("SELECT AVG(m.marks) FROM Marks m WHERE m.studentId = :studentId")
    Double getAverageMarks(@Param("studentId") int studentId);
}
