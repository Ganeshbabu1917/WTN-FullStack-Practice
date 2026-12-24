
package com.example.marks_service.event;

public record MarksEvent(
        int marksId,
        int studentId,
        int courseId,
        int marks,
        String eventType
) {
}
