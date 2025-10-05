# UML Class Diagram - Bouncer Rate Limiting Application

## Overview
This diagram shows the structure of all classes, their attributes, methods, and relationships in the Bouncer rate limiting system.

---

## Class Diagram

```
┌─────────────────────────────┐
│   BouncerApplication        │
│  <<@SpringBootApplication>> │
│─────────────────────────────│
│ + main(String[]): void      │
└─────────────────────────────┘

┌─────────────────────────────────────────────┐
│         RedisConfig                          │
│         <<@Configuration>>                   │
│──────────────────────────────────────────────│
│ - host: String                               │
│ - port: int                                  │
│──────────────────────────────────────────────│
│ + redisConnectionFactory(): RedisConnectionFactory │
│ + redisTemplate(RedisConnectionFactory): RedisTemplate │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│     RateLimitProperties                      │
│  <<@Component>>                              │
│  <<@ConfigurationProperties>>                │
│──────────────────────────────────────────────│
│ - capacity: int                              │
│ - tokens: int                                │
│ - duration: long                             │
│ - durationUnit: String                       │
│──────────────────────────────────────────────│
│ + getCapacity(): int                         │
│ + setCapacity(int): void                     │
│ + getTokens(): int                           │
│ + setTokens(int): void                       │
│ + getDuration(): long                        │
│ + setDuration(long): void                    │
│ + getDurationUnit(): String                  │
│ + setDurationUnit(String): void              │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│       RateLimitService                       │
│       <<@Service>>                           │
│──────────────────────────────────────────────│
│ - properties: RateLimitProperties            │
│ - proxyManager: ProxyManager<String>         │
│──────────────────────────────────────────────│
│ + allowRequest(String): boolean              │
│ + getRemainingTokens(String): long           │
│ - getBucket(String): Bucket                  │
└─────────────────────────────────────────────┘
          ↑ uses
          │
┌─────────────────────────────────────────────┐
│       RateLimitFilter                        │
│       <<@Component>>                         │
│       <<implements Filter>>                  │
│──────────────────────────────────────────────│
│ - rateLimitService: RateLimitService         │
│──────────────────────────────────────────────│
│ + doFilter(ServletRequest, ServletResponse,  │
│            FilterChain): void                │
└─────────────────────────────────────────────┘
          │ throws
          ↓
┌─────────────────────────────────────────────┐
│   RateLimitExceededException                 │
│   <<extends RuntimeException>>               │
│──────────────────────────────────────────────│
│ - retryAfterSeconds: long                    │
│──────────────────────────────────────────────│
│ + RateLimitExceededException()               │
│ + RateLimitExceededException(String)         │
│ + RateLimitExceededException(String, long)   │
│ + getRetryAfterSeconds(): long               │
└─────────────────────────────────────────────┘
          │ handled by
          ↓
┌─────────────────────────────────────────────┐
│    GlobalExceptionHandler                    │
│    <<@ControllerAdvice>>                     │
│──────────────────────────────────────────────│
│ + handleRateLimitExceeded(RateLimitExceededException): ResponseEntity │
│ + handleGenericException(Exception): ResponseEntity │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│        ApiController                         │
│        <<@RestController>>                   │
│        <<@RequestMapping("/api")>>           │
│──────────────────────────────────────────────│
│ + hello(): String                            │
│ + getData(): Map<String, Object>             │
│ + process(Map<String, Object>): String       │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│     RateLimitController                      │
│     <<@RestController>>                      │
│     <<@RequestMapping("/rate-limit")>>       │
│──────────────────────────────────────────────│
│ - rateLimitService: RateLimitService         │
│ - properties: RateLimitProperties            │
│──────────────────────────────────────────────│
│ + getStatus(HttpServletRequest): RateLimitResponse │
└─────────────────────────────────────────────┘
          │ returns
          ↓
┌─────────────────────────────────────────────┐
│      RateLimitResponse                       │
│      <<DTO>>                                 │
│──────────────────────────────────────────────│
│ - limit: int                                 │
│ - remaining: long                            │
│ - resetTime: long                            │
│ - message: String                            │
│──────────────────────────────────────────────│
│ + RateLimitResponse()                        │
│ + RateLimitResponse(int, long, long, String) │
│ + getLimit(): int                            │
│ + setLimit(int): void                        │
│ + getRemaining(): long                       │
│ + setRemaining(long): void                   │
│ + getResetTime(): long                       │
│ + setResetTime(long): void                   │
│ + getMessage(): String                       │
│ + setMessage(String): void                   │
└─────────────────────────────────────────────┘
```

---

## External Systems

```
         External Systems
┌──────────────────┐
│      Redis       │ ←──── RateLimitService stores buckets
│   (Port 6379)    │       using Bucket4j ProxyManager
└──────────────────┘
```

---

## Relationships

### Dependency Relationships
- **RateLimitFilter** depends on **RateLimitService**
- **RateLimitService** depends on **RateLimitProperties**
- **RateLimitService** depends on **RedisConfig** (RedisConnectionFactory)
- **RateLimitController** depends on **RateLimitService** and **RateLimitProperties**

### Throws Relationships
- **RateLimitFilter** throws **RateLimitExceededException**

### Handles Relationships
- **GlobalExceptionHandler** handles **RateLimitExceededException**

### Returns Relationships
- **RateLimitController.getStatus()** returns **RateLimitResponse**

---

## Package Structure

```
com.example.bouncer
├── BouncerApplication.java
├── config/
│   ├── RedisConfig.java
│   └── RateLimitProperties.java
├── service/
│   └── RateLimitService.java
├── filter/
│   └── RateLimitFilter.java
├── controller/
│   ├── ApiController.java
│   └── RateLimitController.java
├── exception/
│   ├── RateLimitExceededException.java
│   └── GlobalExceptionHandler.java
└── model/
    └── RateLimitResponse.java
```

---

## Annotations Guide

- **@SpringBootApplication**: Main application entry point
- **@Configuration**: Indicates Spring configuration class
- **@Component**: Generic Spring-managed component
- **@Service**: Business logic layer component
- **@RestController**: REST API controller
- **@ControllerAdvice**: Global exception handler
- **@ConfigurationProperties**: Binds properties from application.properties
- **@Bean**: Declares a Spring bean

---

Generated for Bouncer Rate Limiting Application
