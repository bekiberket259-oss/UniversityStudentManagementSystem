package com.university.exception;

/**
 * Thrown when an attempt is made to create or update a course
 * with a code that already exists in the system.
 */
public class DuplicateCourseException extends RuntimeException {

    public DuplicateCourseException(String message) {
        super(message);
    }

    public DuplicateCourseException(String message, Throwable cause) {
        super(message, cause);
    }
}