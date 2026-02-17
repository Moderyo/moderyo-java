package com.moderyo.exceptions;

/**
 * Exception thrown when authentication fails.
 */
public class AuthenticationException extends ModeryoException {
    
    public AuthenticationException() {
        this("Authentication failed");
    }

    public AuthenticationException(String message) {
        super(message, "AUTHENTICATION_ERROR", 401);
    }
}
