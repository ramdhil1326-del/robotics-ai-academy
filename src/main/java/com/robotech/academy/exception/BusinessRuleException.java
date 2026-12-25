package com.robotech.academy.exception;

/** Thrown when a business rule is violated (409/422), e.g. duplicate enrollment or bad exam answers. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}