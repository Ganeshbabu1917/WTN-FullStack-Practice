
package com.example.marks_service.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.marks_service.model.Marks;
import com.example.marks_service.repository.MarksRepository;
import com.example.marks_service.event.MarksEvent;
import com.example.marks_service.kafka.KafkaProducer;

@Service
public class MarksService {

    private final MarksRepository marksRepository;
    private final ValidationService validationService;
    private final KafkaProducer kafkaProducer;

    public MarksService(
            MarksRepository marksRepository,
            ValidationService validationService,
            KafkaProducer kafkaProducer) {

        this.marksRepository = marksRepository;
        this.validationService = validationService;
        this.kafkaProducer = kafkaProducer;
    }

    // Get All Marks
    public List<Marks> getAllMarks() {

        return marksRepository.findAll();
    }

    // Get Marks By ID
    public Marks getMarksById(int id) {

        return marksRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Marks not found with ID: " + id));
    }

    // Add Marks
    public Marks addMarks(Marks marks) {

        validationService.validateStudent(
                marks.getStudentId());

        validationService.validateCourse(
                marks.getCourseId());

        if (marksRepository.existsByStudentIdAndCourseId(
                marks.getStudentId(),
                marks.getCourseId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Marks already exist for this student and course");
        }

        marks.setMarksId(0);

        Marks savedMarks = marksRepository.save(marks);

        publishEvent(savedMarks, "MARKS_CREATED");

        return savedMarks;
    }

    // Update Marks
    public Marks updateMarks(int id, Marks marks) {

        Marks existingMarks = getMarksById(id);

        validationService.validateStudent(
                marks.getStudentId());

        validationService.validateCourse(
                marks.getCourseId());

        if (marksRepository
                .existsByStudentIdAndCourseIdAndMarksIdNot(
                        marks.getStudentId(),
                        marks.getCourseId(),
                        id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Marks already exist for this student and course");
        }

        existingMarks.setStudentId(marks.getStudentId());
        existingMarks.setCourseId(marks.getCourseId());
        existingMarks.setMarks(marks.getMarks());

        Marks updatedMarks =
                marksRepository.save(existingMarks);

        publishEvent(updatedMarks, "MARKS_UPDATED");

        return updatedMarks;
    }

    // Delete Marks
    public void deleteMarks(int id) {

        Marks marks = getMarksById(id);

        marksRepository.delete(marks);

        publishEvent(marks, "MARKS_DELETED");
    }

    // Get Marks By Student ID
    public List<Marks> getByStudentId(int studentId) {

        return marksRepository.findByStudentId(studentId);
    }

    // Get Marks By Course ID
    public List<Marks> getByCourseId(int courseId) {

        return marksRepository.findByCourseId(courseId);
    }

    // Calculate Total Marks
    public long getTotalMarks(int studentId) {

        Long total =
                marksRepository.getTotalMarks(studentId);

        return total == null ? 0L : total;
    }

    // Calculate Average Marks
    public double getAverageMarks(int studentId) {

        Double average =
                marksRepository.getAverageMarks(studentId);

        return average == null ? 0.0 : average;
    }

    // Publish Kafka Event
    private void publishEvent(
            Marks marks, String eventType) {

        MarksEvent event = new MarksEvent(
                marks.getMarksId(),
                marks.getStudentId(),
                marks.getCourseId(),
                marks.getMarks(),
                eventType
        );

        kafkaProducer.sendMarksEvent(event);
    }
}
