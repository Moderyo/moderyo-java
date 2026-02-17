package com.moderyo.exceptions;

import java.time.Duration;

/**
 * Exception thrown when rate limit is exceeded.
 */
public class RateLimitException extends ModeryoException {
    
    private final Duration retryAfter;

    public RateLimitException() {
        this("Rate limit exceeded", Duration.ofSeconds(60));
    }

    public RateLimitException(String message, Duration retryAfter) {
        super(message, "RATE_LIMIT_ERROR", 429);
        this.retryAfter = retryAfter;
    }

    public Duration getRetryAfter() {
        return retryAfter;
    }
}
