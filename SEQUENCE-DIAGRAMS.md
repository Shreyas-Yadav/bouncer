# Sequence Diagrams - Bouncer Rate Limiting Application

## Overview
This document contains sequence diagrams showing the chronological flow of operations between different components in the Bouncer rate limiting system.

---

## Diagram 1: Successful Request Flow

Shows what happens when a client makes a request that is within the rate limit.

```
Client    Filter        Service       Redis      Controller
  │          │             │            │            │
  │─────────>│             │            │            │
  │ GET /api/hello        │            │            │
  │          │             │            │            │
  │          │─────────────>│           │            │
  │          │ allowRequest("192.168.1.1")          │
  │          │             │            │            │
  │          │             │───────────>│            │
  │          │             │ Get Bucket │            │
  │          │             │ Key: "rate_limit:192.168.1.1"
  │          │             │            │            │
  │          │             │<───────────│            │
  │          │             │ Bucket     │            │
  │          │             │ (Current state)         │
  │          │             │            │            │
  │          │             │───────────>│            │
  │          │             │ tryConsume(1)          │
  │          │             │ (Atomic operation)     │
  │          │             │            │            │
  │          │             │<───────────│            │
  │          │             │ true       │            │
  │          │             │ (99 tokens left)       │
  │          │             │            │            │
  │          │<─────────────│            │            │
  │          │ true        │            │            │
  │          │             │            │            │
  │          │──┐          │            │            │
  │          │  │ Add rate limit headers             │
  │          │<─┘ X-RateLimit-Limit: 100             │
  │          │    X-RateLimit-Remaining: 99          │
  │          │             │            │            │
  │          │─────────────────────────────────────>│
  │          │ chain.doFilter()                     │
  │          │ Forward request to controller        │
  │          │             │            │            │
  │          │             │            │            │──┐
  │          │             │            │            │  │ Process
  │          │             │            │            │  │ business
  │          │             │            │            │<─┘ logic
  │          │             │            │            │
  │          │<─────────────────────────────────────│
  │          │ Response body                        │
  │          │ "Hello! This endpoint is rate limited."
  │          │                                      │
  │<─────────│                                      │
  │ 200 OK                                          │
  │ X-RateLimit-Limit: 100                          │
  │ X-RateLimit-Remaining: 99                       │
  │ Body: "Hello! This endpoint is rate limited."   │
  │          │             │            │            │
```

**Key Points:**
1. Filter intercepts request before it reaches controller
2. Service performs atomic token consumption in Redis
3. Request proceeds to controller only if rate limit check passes
4. Response includes rate limit headers

---

## Diagram 2: Rate Limited Request Flow

Shows what happens when a client exceeds the rate limit.

```
Client    Filter        Service       Redis    Exception    Handler
  │          │             │            │          │           │
  │─────────>│             │            │          │           │
  │ GET /api/hello (101st request in 1 minute)    │           │
  │          │             │            │          │           │
  │          │─────────────>│           │          │           │
  │          │ allowRequest("192.168.1.1")        │           │
  │          │             │            │          │           │
  │          │             │───────────>│          │           │
  │          │             │ Get Bucket │          │           │
  │          │             │            │          │           │
  │          │             │<───────────│          │           │
  │          │             │ Bucket     │          │           │
  │          │             │ (0 tokens) │          │           │
  │          │             │            │          │           │
  │          │             │───────────>│          │           │
  │          │             │ tryConsume(1)        │           │
  │          │             │            │          │           │
  │          │             │<───────────│          │           │
  │          │             │ false      │          │           │
  │          │             │ (No tokens available)│           │
  │          │             │            │          │           │
  │          │<─────────────│            │          │           │
  │          │ false       │            │          │           │
  │          │             │            │          │           │
  │          │──┐          │            │          │           │
  │          │  │ Check result                     │           │
  │          │<─┘ Request not allowed               │           │
  │          │             │            │          │           │
  │          │──────────────────────────────────────>│          │
  │          │ throw new RateLimitExceededException │          │
  │          │ ("Rate limit exceeded", 60)          │          │
  │          │             │            │          │           │
  │          │             │            │          │──────────>│
  │          │             │            │          │ @ExceptionHandler
  │          │             │            │          │  catches  │
  │          │             │            │          │ exception │
  │          │             │            │          │           │
  │          │             │            │          │           │──┐
  │          │             │            │          │           │  │ Build
  │          │             │            │          │           │  │ error
  │          │             │            │          │           │  │ response
  │          │             │            │          │           │<─┘
  │          │             │            │          │           │
  │          │             │            │          │           │──┐
  │          │             │            │          │           │  │ Add
  │          │             │            │          │           │  │ Retry-After
  │          │             │            │          │           │<─┘ header
  │          │             │            │          │           │
  │<───────────────────────────────────────────────────────────│
  │ ResponseEntity                                             │
  │ HTTP 429 Too Many Requests                                 │
  │ Headers:                                                   │
  │   Retry-After: 60                                          │
  │   Content-Type: application/json                           │
  │ Body:                                                      │
  │ {                                                          │
  │   "message": "Rate limit exceeded",                        │
  │   "status": 429,                                           │
  │   "timestamp": 1696521540000                               │
  │ }                                                          │
  │          │             │            │          │           │
```

**Key Points:**
1. Service detects no tokens available
2. Filter throws RateLimitExceededException
3. GlobalExceptionHandler catches and transforms to HTTP 429
4. Response includes Retry-After header telling client when to retry

---

## Diagram 3: Check Rate Limit Status

Shows a client checking their current rate limit status without consuming tokens.

```
Client    Controller     Service       Properties   Redis
  │           │             │              │          │
  │──────────>│             │              │          │
  │ GET /rate-limit/status │              │          │
  │           │             │              │          │
  │           │──┐          │              │          │
  │           │  │ Extract  │              │          │
  │           │  │ client   │              │          │
  │           │<─┘ IP addr  │              │          │
  │           │ "192.168.1.1"             │          │
  │           │             │              │          │
  │           │─────────────>│             │          │
  │           │ getRemainingTokens        │          │
  │           │ ("192.168.1.1")           │          │
  │           │             │              │          │
  │           │             │───────────────────────>│
  │           │             │ Get Bucket             │
  │           │             │ "rate_limit:192.168.1.1"
  │           │             │              │          │
  │           │             │<───────────────────────│
  │           │             │ Bucket instance        │
  │           │             │              │          │
  │           │             │───────────────────────>│
  │           │             │ getAvailableTokens()   │
  │           │             │ (Read-only, no consume)│
  │           │             │              │          │
  │           │             │<───────────────────────│
  │           │             │ 75 tokens              │
  │           │             │              │          │
  │           │<─────────────│              │          │
  │           │ 75          │              │          │
  │           │             │              │          │
  │           │─────────────────────────────>│        │
  │           │ getCapacity()                │        │
  │           │             │              │          │
  │           │<─────────────────────────────│        │
  │           │ 100         │              │          │
  │           │             │              │          │
  │           │──┐          │              │          │
  │           │  │ Create   │              │          │
  │           │  │ RateLimitResponse       │          │
  │           │  │ DTO      │              │          │
  │           │<─┘          │              │          │
  │           │             │              │          │
  │<──────────│             │              │          │
  │ HTTP 200 OK                                       │
  │ Content-Type: application/json                    │
  │ Body:                                             │
  │ {                                                 │
  │   "limit": 100,                                   │
  │   "remaining": 75,                                │
  │   "resetTime": 1696521600000,                     │
  │   "message": "75 requests remaining in current window"
  │ }                                                 │
  │           │             │              │          │
```

**Key Points:**
1. This endpoint does NOT consume tokens
2. Uses read-only bucket operations
3. Returns current status as JSON
4. Useful for clients to check remaining quota

---

## Diagram 4: Application Startup & Configuration

Shows the initialization sequence when the application starts.

```
Spring     Redis      Rate Limit    Rate Limit   Proxy      Filter
Boot       Config     Properties    Service      Manager
  │           │            │            │            │         │
  │──────────>│            │            │            │         │
  │ @Configuration         │            │            │         │
  │ Initialize│            │            │            │         │
  │           │            │            │            │         │
  │           │──┐         │            │            │         │
  │           │  │ Read    │            │            │         │
  │           │  │ @Value  │            │            │         │
  │           │<─┘ properties           │            │         │
  │           │ host="localhost"        │            │         │
  │           │ port=6379 │            │            │         │
  │           │            │            │            │         │
  │           │──┐         │            │            │         │
  │           │  │ Create  │            │            │         │
  │           │  │ Lettuce │            │            │         │
  │           │  │ Connection           │            │         │
  │           │<─┘ Factory │            │            │         │
  │           │            │            │            │         │
  │           │──┐         │            │            │         │
  │           │  │ Create  │            │            │         │
  │           │  │ RedisTemplate        │            │         │
  │           │<─┘ with serializers     │            │         │
  │           │            │            │            │         │
  │<──────────│            │            │            │         │
  │ @Bean     │            │            │            │         │
  │ registered│            │            │            │         │
  │           │            │            │            │         │
  │───────────────────────>│            │            │         │
  │ @ConfigurationProperties            │            │         │
  │ Load from application.properties    │            │         │
  │           │            │            │            │         │
  │           │            │──┐         │            │         │
  │           │            │  │ Bind    │            │         │
  │           │            │  │ values  │            │         │
  │           │            │<─┘         │            │         │
  │           │            │ capacity=100            │         │
  │           │            │ tokens=100 │            │         │
  │           │            │ duration=1 │            │         │
  │           │            │            │            │         │
  │<───────────────────────│            │            │         │
  │ @Component             │            │            │         │
  │ registered │            │            │            │         │
  │           │            │            │            │         │
  │───────────────────────────────────>│            │         │
  │ @Service   │            │            │            │         │
  │ Create RateLimitService             │            │         │
  │           │            │            │            │         │
  │           │            │            │──┐         │         │
  │           │            │            │  │ Inject  │         │
  │           │            │            │  │ dependencies      │
  │           │            │            │<─┘         │         │
  │           │            │            │            │         │
  │           │            │            │───────────>│         │
  │           │            │            │ Create     │         │
  │           │            │            │ LettuceBasedProxyManager
  │           │            │            │ (Redis)    │         │
  │           │            │            │            │         │
  │           │            │            │<───────────│         │
  │           │            │            │ Manager ready        │
  │           │            │            │            │         │
  │<───────────────────────────────────│            │         │
  │ Service ready                                              │
  │           │            │            │            │         │
  │───────────────────────────────────────────────────────────>│
  │ @Component │            │            │            │         │
  │ Register RateLimitFilter            │            │         │
  │           │            │            │            │         │
  │           │            │            │            │         │──┐
  │           │            │            │            │         │  │ Inject
  │           │            │            │            │         │  │ RateLimitService
  │           │            │            │            │         │<─┘
  │           │            │            │            │         │
  │<─────────────────────────────────────────────────────────│
  │ Filter registered in filter chain                         │
  │           │            │            │            │         │
  │──┐        │            │            │            │         │
  │  │ Start  │            │            │            │         │
  │  │ embedded            │            │            │         │
  │<─┘ Tomcat │            │            │            │         │
  │           │            │            │            │         │
  │──┐        │            │            │            │         │
  │  │ Application         │            │            │         │
  │<─┘ ready  │            │            │            │         │
  │           │            │            │            │         │
  [Application Running - Listening on port 8080]
  │           │            │            │            │         │
```

**Key Points:**
1. Spring Boot manages bean lifecycle
2. Configuration beans created first (RedisConfig, Properties)
3. Service layer initialized with dependencies injected
4. Filter registered in servlet filter chain
5. Application ready to handle requests once all beans initialized

---

## Message Flow Summary

### Request Processing
1. **Client → Filter**: HTTP request arrives
2. **Filter → Service**: Rate limit check request
3. **Service → Redis**: Bucket retrieval/creation and token consumption
4. **Redis → Service**: Operation result
5. **Service → Filter**: Allow/deny decision
6. **Filter → Controller** (if allowed): Request proceeds
7. **Controller → Client**: Response with rate limit headers

### Exception Handling
1. **Service → Filter**: Returns false (rate limit exceeded)
2. **Filter**: Throws RateLimitExceededException
3. **GlobalExceptionHandler**: Catches exception
4. **Handler → Client**: HTTP 429 response

### Status Check
1. **Client → Controller**: Status request
2. **Controller → Service**: Get remaining tokens
3. **Service → Redis**: Read bucket state
4. **Redis → Service**: Token count
5. **Service → Controller**: Token count
6. **Controller → Client**: JSON response

---

Generated for Bouncer Rate Limiting Application
