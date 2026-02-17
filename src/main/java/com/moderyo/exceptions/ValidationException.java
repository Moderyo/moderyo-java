package com.moderyo.exceptions;

/**
 * Exception thrown when validation fails.
 */
public class ValidationException extends ModeryoException {
    
    private final String field;

    public ValidationException(String message) {
        this(message, null);
    }

    public ValidationException(String message, String field) {
        super(message, "VALIDATION_ERROR", 400);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
