package com.example.bouncer.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Rate Limit Properties Configuration
 *
 * TODO: Implement property binding from application.properties
 *
 * What you need to do:
 * 1. Add @Component and @ConfigurationProperties(prefix = "rate.limit") annotations (already added)
 * 2. Create private fields matching your application.properties:
 *    - int capacity (rate.limit.capacity)
 *    - int tokens (rate.limit.tokens)
 *    - long duration (rate.limit.duration)
 *    - String durationUnit (rate.limit.duration.unit)
 * 3. Generate getters and setters (or use Lombok @Data)
 * 4. These properties will be auto-injected by Spring Boot
 *
 * Usage: Inject this bean into RateLimitService to get rate limit settings
 */
@Component
@ConfigurationProperties(prefix = "rate.limit")
public class RateLimitProperties {
    @Getter
    @Setter
    private int capacity;

    @Getter
    @Setter
    private int tokens;

    @Getter
    @Setter
    private long duration;

    @Getter
    @Setter
    private String durationUnit;

}
