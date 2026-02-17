package com.moderyo.exceptions;

/**
 * Exception thrown when a network error occurs.
 */
public class NetworkException extends ModeryoException {
    
    public NetworkException(String message) {
        super(message, "NETWORK_ERROR", null);
    }

    public NetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
