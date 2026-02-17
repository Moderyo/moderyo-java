package com.moderyo.exceptions;

/**
 * Exception thrown when quota is exceeded.
 */
public class QuotaExceededException extends ModeryoException {
    
    public QuotaExceededException() {
        this("Quota exceeded");
    }

    public QuotaExceededException(String message) {
        super(message, "QUOTA_EXCEEDED", 402);
    }
}
