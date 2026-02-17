package com.moderyo.exceptions;

/**
 * Base exception for Moderyo SDK errors.
 */
public class ModeryoException extends RuntimeException {
    
    private final String code;
    private final Integer statusCode;

    public ModeryoException(String message) {
        this(message, null, null);
    }

    public ModeryoException(String message, String code) {
        this(message, code, null);
    }

    public ModeryoException(String message, String code, Integer statusCode) {
        super(message);
        this.code = code;
        this.statusCode = statusCode;
    }

    public ModeryoException(String message, Throwable cause) {
        super(message, cause);
        this.code = null;
        this.statusCode = null;
    }

    public String getCode() {
        return code;
    }

    public Integer getStatusCode() {
        return statusCode;
    }
}
