package com.example.bouncer.model;

/**
 * Rate Limit Response DTO
 *
 * TODO: Create data transfer object for rate limit information
 *
 * What you need to do:
 * 1. Add fields for rate limit information:
 *    - int limit: Maximum requests allowed in the time window
 *    - long remaining: Number of tokens/requests remaining
 *    - long resetTime: Timestamp when rate limit resets (optional)
 *    - String message: Optional message for the client
 * 2. Add constructors:
 *    - All-args constructor
 *    - No-args constructor (for JSON deserialization)
 * 3. Add getters and setters (or use Lombok @Data)
 * 4. Optional: Add @JsonProperty annotations for custom JSON field names
 *
 * This DTO will be used by:
 * - RateLimitController to return rate limit status
 * - Headers in responses (converted to header values)
 *
 * Example JSON response:
 * {
 *   "limit": 100,
 *   "remaining": 75,
 *   "resetTime": 1696521600000,
 *   "message": "75 requests remaining in current window"
 * }
 */
public class RateLimitResponse {

    private int limit;
    private long remaining;
    private long resetTime;
    private String message;

    /**
     * No-args constructor
     * TODO: Required for JSON deserialization
     */
    public RateLimitResponse() {
        // TODO: Implement
    }

    /**
     * All-args constructor
     * TODO: Initialize all fields
     *
     * @param limit Maximum requests allowed
     * @param remaining Tokens remaining
     * @param resetTime When limit resets (timestamp)
     * @param message Optional message
     */
    public RateLimitResponse(int limit, long remaining, long resetTime, String message) {
        // TODO: Implement
    }

    // TODO: Implement getters and setters

    public int getLimit() {
        // TODO: Implement
        return 0;
    }

    public void setLimit(int limit) {
        // TODO: Implement
    }

    public long getRemaining() {
        // TODO: Implement
        return 0L;
    }

    public void setRemaining(long remaining) {
        // TODO: Implement
    }

    public long getResetTime() {
        // TODO: Implement
        return 0L;
    }

    public void setResetTime(long resetTime) {
        // TODO: Implement
    }

    public String getMessage() {
        // TODO: Implement
        return null;
    }

    public void setMessage(String message) {
        // TODO: Implement
    }
}
