package com.example.bouncer.filter;

import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Rate Limit Filter
 *
 * TODO: Implement servlet filter to intercept and rate limit HTTP requests
 *
 * What you need to do:
 * 1. Add @Component annotation (already added)
 * 2. Implement Filter interface (already added)
 * 3. Inject RateLimitService dependency
 * 4. Override doFilter() method to:
 *    a. Cast request/response to HttpServletRequest/HttpServletResponse
 *    b. Extract client identifier (IP address or user ID)
 *       - Use request.getRemoteAddr() for IP address
 *       - Or extract from headers/authentication for user-based limiting
 *    c. Call rateLimitService.allowRequest(clientId)
 *    d. If allowed:
 *       - Add rate limit headers to response (X-RateLimit-Limit, X-RateLimit-Remaining)
 *       - Call chain.doFilter() to continue request
 *    e. If not allowed:
 *       - Throw RateLimitExceededException (you'll create this)
 *       - Or set response.setStatus(429) and return error message
 *
 * Rate limit headers to add:
 * - X-RateLimit-Limit: Maximum requests allowed
 * - X-RateLimit-Remaining: Remaining requests in current window
 * - X-RateLimit-Reset: Time when limit resets (optional)
 * - Retry-After: Seconds to wait before retrying (when limit exceeded)
 *
 * Note: You may want to exclude certain paths (health checks, static resources)
 */
@Component
public class RateLimitFilter implements Filter {

    // TODO: Inject RateLimitService

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // TODO: Cast to HttpServletRequest and HttpServletResponse
        // HttpServletRequest httpRequest = (HttpServletRequest) request;
        // HttpServletResponse httpResponse = (HttpServletResponse) response;

        // TODO: Extract client identifier (IP address)
        // String clientId = httpRequest.getRemoteAddr();

        // TODO: Check if request should be rate limited
        // boolean allowed = rateLimitService.allowRequest(clientId);

        // TODO: If allowed, add headers and continue
        // httpResponse.setHeader("X-RateLimit-Limit", "...");
        // httpResponse.setHeader("X-RateLimit-Remaining", "...");
        // chain.doFilter(request, response);

        // TODO: If not allowed, throw exception or return 429
        // throw new RateLimitExceededException("Rate limit exceeded");
    }
}
