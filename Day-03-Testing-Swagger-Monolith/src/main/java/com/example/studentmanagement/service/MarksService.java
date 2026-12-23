
package com.example.studentmanagement.service;

import com.example.studentmanagement.model.Marks;
import com.example.studentmanagement.repository.MarksRepository;
import com.example.studentmanagement.repository.StudentRepository;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.exception.InvalidMarksException;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class MarksService {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;

    public MarksService(
            MarksRepository marksRepository,
            StudentRepository studentRepository) {

        this.marksRepository = marksRepository;
        this.studentRepository = studentRepository;
    }

    public List<Marks> getAllMarks() {
        return marksRepository.findAll();
    }

    public Marks getMarksById(Long id) {

        return marksRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Marks record not found: " + id));
    }

    public Marks addMarks(Marks marks) {

        validateStudent(marks.getStudentId());
        validateScore(marks.getScore());

        marks.setId(null);

        return marksRepository.save(marks);
    }

    public Marks updateMarks(Long id, Marks marks) {

        Marks existing = getMarksById(id);

        validateStudent(marks.getStudentId());
        validateScore(marks.getScore());

        existing.setStudentId(marks.getStudentId());
        existing.setSubject(marks.getSubject());
        existing.setScore(marks.getScore());

        return marksRepository.save(existing);
    }

    public void deleteMarks(Long id) {

        Marks existing = getMarksById(id);

        marksRepository.delete(existing);
    }

    public List<Marks> getMarksByStudent(Integer studentId) {

        validateStudent(studentId);

        return marksRepository.findByStudentId(studentId);
    }

    public List<Marks> getMarksBySubject(String subject) {

        return marksRepository.findBySubjectIgnoreCase(subject);
    }

    public double getAverageMarks(Integer studentId) {

        return getMarksByStudent(studentId)
                .stream()
                .mapToDouble(Marks::getScore)
                .average()
                .orElse(0.0);
    }

    public double getTotalMarks(Integer studentId) {

        return getMarksByStudent(studentId)
                .stream()
                .mapToDouble(Marks::getScore)
                .sum();
    }

    private void validateStudent(Integer studentId) {

        if (studentId == null ||
                !studentRepository.existsById(studentId)) {

            throw new StudentNotFoundException(
                    "Student not found: " + studentId);
        }
    }

    private void validateScore(double score) {

        if (!Double.isFinite(score) ||
                score < 0 || score > 100) {

            throw new InvalidMarksException(
                    "Marks must be between 0 and 100");
        }
    }
}
