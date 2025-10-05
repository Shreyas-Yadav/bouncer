package com.example.bouncer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rate Limit Status Controller
 *
 * TODO: Create endpoint to check current rate limit status
 *
 * What you need to do:
 * 1. Add @RestController and @RequestMapping annotations (already added)
 * 2. Inject RateLimitService
 * 3. Create GET endpoint /rate-limit/status that:
 *    - Extracts client ID (IP address) from request
 *    - Calls rateLimitService.getRemainingTokens(clientId)
 *    - Returns RateLimitResponse with remaining tokens, limit, etc.
 * 4. This endpoint should NOT consume tokens (just check status)
 *
 * Optional: You can exclude this endpoint from rate limiting in the filter
 *
 * Response should include:
 * - limit: Maximum requests allowed
 * - remaining: Tokens remaining in current window
 * - resetTime: When the limit resets (optional)
 */
@RestController
@RequestMapping("/rate-limit")
public class RateLimitController {

    // TODO: Inject RateLimitService and RateLimitProperties
    // private final RateLimitService rateLimitService;
    // private final RateLimitProperties properties;

    /**
     * Get rate limit status for current client
     * TODO: Return current rate limit information
     *
     * @param request HTTP request to extract client ID
     * @return RateLimitResponse with limit info
     */
    // @GetMapping("/status")
    // public RateLimitResponse getStatus(HttpServletRequest request) {
    //     // TODO: Extract client ID from request
    //     // TODO: Get remaining tokens from service
    //     // TODO: Create and return RateLimitResponse
    //     return null;
    // }
}
