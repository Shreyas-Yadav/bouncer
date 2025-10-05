package com.example.bouncer.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;

/**
 * Global Exception Handler
 *
 * TODO: Handle exceptions globally and return proper HTTP responses
 *
 * What you need to do:
 * 1. Add @ControllerAdvice or @RestControllerAdvice annotation (already added)
 * 2. Create @ExceptionHandler method for RateLimitExceededException:
 *    - Return HTTP 429 (Too Many Requests) status
 *    - Include error message in response body
 *    - Add Retry-After header (seconds to wait)
 * 3. Optional: Add handlers for other exceptions
 *    - Generic Exception handler (500 Internal Server Error)
 *    - Validation exceptions (400 Bad Request)
 *
 * Example implementation:
 * @ExceptionHandler(RateLimitExceededException.class)
 * public ResponseEntity<ErrorResponse> handleRateLimitExceeded(RateLimitExceededException ex) {
 *     HttpHeaders headers = new HttpHeaders();
 *     headers.add("Retry-After", "60"); // seconds
 *     ErrorResponse error = new ErrorResponse("Rate limit exceeded", 429);
 *     return new ResponseEntity<>(error, headers, HttpStatus.TOO_MANY_REQUESTS);
 * }
 *
 * ErrorResponse structure:
 * - message: Error message
 * - status: HTTP status code
 * - timestamp: When error occurred
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles RateLimitExceededException
     * TODO: Return HTTP 429 with Retry-After header
     *
     * @param ex The rate limit exception
     * @return ResponseEntity with error details
     */
    // @ExceptionHandler(RateLimitExceededException.class)
    // public ResponseEntity<Map<String, Object>> handleRateLimitExceeded(RateLimitExceededException ex) {
    //     // TODO: Create error response body
    //     // TODO: Add Retry-After header
    //     // TODO: Return ResponseEntity with HttpStatus.TOO_MANY_REQUESTS (429)
    //     return null;
    // }

    /**
     * Handles generic exceptions
     * TODO: Return HTTP 500 for unexpected errors
     *
     * @param ex The exception
     * @return ResponseEntity with error details
     */
    // @ExceptionHandler(Exception.class)
    // public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
    //     // TODO: Create error response body
    //     // TODO: Return ResponseEntity with HttpStatus.INTERNAL_SERVER_ERROR (500)
    //     return null;
    // }
}
