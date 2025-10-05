package com.example.bouncer.exception;

/**
 * Rate Limit Exceeded Exception
 *
 * TODO: Create custom exception for rate limit violations
 *
 * What you need to do:
 * 1. Extend RuntimeException (already done)
 * 2. Add constructors:
 *    - Default constructor
 *    - Constructor with message
 *    - Constructor with message and cause
 * 3. Optional: Add fields for additional info
 *    - retryAfterSeconds: How long to wait before retrying
 *    - remainingTokens: Current token count (usually 0)
 *
 * This exception will be thrown by RateLimitFilter when limit is exceeded
 * It will be caught by GlobalExceptionHandler to return proper HTTP 429 response
 */
public class RateLimitExceededException extends RuntimeException {

    private long retryAfterSeconds;

    /**
     * Default constructor
     * TODO: Call super with default message
     */
    public RateLimitExceededException() {
        // TODO: Implement
    }

    /**
     * Constructor with custom message
     * TODO: Call super with message
     *
     * @param message Error message
     */
    public RateLimitExceededException(String message) {
        // TODO: Implement
    }

    /**
     * Constructor with message and retry-after time
     * TODO: Call super and set retryAfterSeconds
     *
     * @param message Error message
     * @param retryAfterSeconds Seconds to wait before retrying
     */
    public RateLimitExceededException(String message, long retryAfterSeconds) {
        // TODO: Implement
    }

    /**
     * Get retry-after seconds
     * TODO: Return the retryAfterSeconds field
     */
    public long getRetryAfterSeconds() {
        // TODO: Implement
        return 0L;
    }
}
