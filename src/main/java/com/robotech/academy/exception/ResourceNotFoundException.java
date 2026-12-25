package com.robotech.academy.exception;

/** Thrown when an entity or reference is not found (maps to HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}