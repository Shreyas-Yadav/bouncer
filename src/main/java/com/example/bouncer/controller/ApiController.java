package com.example.bouncer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sample API Controller
 *
 * TODO: Create sample API endpoints to test rate limiting
 *
 * What you need to do:
 * 1. Add @RestController and @RequestMapping annotations (already added)
 * 2. Create simple GET/POST endpoints that will be protected by rate limiting
 * 3. These endpoints will automatically be rate limited by RateLimitFilter
 *
 * Example endpoints to create:
 * - GET /api/hello - Returns a simple greeting
 * - GET /api/data - Returns some sample data
 * - POST /api/process - Simulates processing some data
 *
 * Note: The rate limiting happens in the filter, so no special logic needed here
 * Just create normal REST endpoints to demonstrate the rate limiting in action
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    /**
     * Simple hello endpoint
     * TODO: Return a greeting message
     */
    @GetMapping("/hello")
    public String hello() {
        // TODO: Implement
        return null;
    }

    /**
     * Sample data endpoint
     * TODO: Return some sample data as JSON
     */
    // @GetMapping("/data")
    // public Map<String, Object> getData() {
    //     // TODO: Implement
    //     return null;
    // }

    /**
     * Process endpoint (POST example)
     * TODO: Accept and process some data
     */
    // @PostMapping("/process")
    // public String process(@RequestBody Map<String, Object> data) {
    //     // TODO: Implement
    //     return null;
    // }
}
