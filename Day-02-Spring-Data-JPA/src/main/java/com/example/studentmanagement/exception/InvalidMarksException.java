package com.example.studentmanagement.exception;

public class InvalidMarksException extends RuntimeException {

    public InvalidMarksException(String message) {
        super(message);
    }
}