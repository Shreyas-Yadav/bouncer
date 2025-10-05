# Data Flow Diagram (DFD) - Bouncer Rate Limiting Application

## Overview
This document contains multiple levels of Data Flow Diagrams showing how data moves through the Bouncer rate limiting system.

---

## Level 0 - Context Diagram

Shows the system as a single process with external entities.

```
                    ┌──────────────┐
                    │    Client    │
                    │  (Browser/   │
                    │   API User)  │
                    └──────┬───────┘
                           │
                    HTTP Requests
                    (IP Address,
                     Request Data)
                           │
                           ↓
                ┌──────────────────────┐
                │                      │
                │  Bouncer Rate        │
                │  Limiting System     │
                │                      │
                └──────────┬───────────┘
                           │
                    HTTP Response
                    (200 OK or 429)
                    + Rate Limit Headers
                           │
                           ↓
                    ┌──────────────┐
                    │    Client    │
                    └──────────────┘

          External Data Store:
          ┌──────────────┐
          │    Redis     │ ←─── Stores Token Buckets
          │   Database   │      & Rate Limit State
          └──────────────┘
```

---

## Level 1 - Main Process Flow

Shows the major processes within the system.

```
┌─────────┐
│ Client  │
└────┬────┘
     │
     │ 1. HTTP Request
     │    - Method: GET/POST
     │    - IP: 192.168.1.1
     │    - Endpoint: /api/hello
     ↓
┌─────────────────────┐
│  Process 1:         │
│  RateLimitFilter    │ ──→ 2. Extract Client IP
│  (Request           │      from request headers
│   Interceptor)      │
└─────────┬───────────┘
          │
          │ 3. Rate Limit Check Request
          │    Data: clientId = "192.168.1.1"
          ↓
┌─────────────────────┐
│  Process 2:         │      4. Get/Create Bucket     ┌──────────────┐
│  RateLimitService   │ ←──────────────────────────→  │  Data Store  │
│  (Rate Limit        │      Key: "rate_limit:{IP}"   │    Redis     │
│   Logic)            │      ← Bucket state           │  (Bucket4j)  │
└─────────┬───────────┘      (tokens, refill time)    └──────────────┘
          │
          │ 5. Token Consumption Result
          │    - allowed: true/false
          │    - remaining: N
          ↓
    ┌─────────────┐
    │  Decision   │
    │  Point      │
    └─────┬───┬───┘
          │   │
    Token │   │ No Tokens
Available │   │ Available
          │   │
          ↓   ↓
    ┌─────┐ ┌──────────────────────┐
    │Allow│ │  Process 3:          │
    │     │ │  Exception           │
    └──┬──┘ │  Handler             │
       │    └──────────┬───────────┘
       │               │
       │               │ 6. Exception caught
       │               ↓
       │        ┌──────────────────────┐
       │        │  Process 4:          │
       │        │  Global              │
       │        │  ExceptionHandler    │
       │        │                      │
       │        │  Builds Error        │
       │        │  Response            │
       │        └──────────┬───────────┘
       │                   │
       │ 7. Success Flow   │ 8. Error Response
       │ + Add Headers     │    HTTP 429
       │ X-RateLimit-*     │    + Retry-After
       ↓                   ↓
┌─────────────────────────────────┐
│     Process 5:                  │
│     Controller Layer            │
│  (ApiController/                │
│   RateLimitController)          │
│                                 │
│  Processes business logic       │
└─────────────┬───────────────────┘
              │
              │ 9. HTTP Response
              │    - Status: 200/429
              │    - Headers
              │    - Body
              ↓
         ┌─────────┐
         │ Client  │
         └─────────┘
```

---

## Level 2 - Detailed RateLimitService Process

Breaks down the core rate limiting logic.

```
┌──────────────────────────────────────────────────────┐
│    Process 2.1: RateLimitService.allowRequest()     │
└──────────────────────────────────────────────────────┘
                     │
                     │ Input: clientId (IP address)
                     ↓
        ┌────────────────────────┐
        │  Process 2.1.1:        │
        │  Get/Create Bucket     │
        │  for clientId          │
        └────────┬───────────────┘
                 │
                 ↓
    ┌────────────────────────────────┐
    │  Process 2.1.2:                │
    │  Check if bucket exists        │
    │  in Redis                      │     ┌──────────────┐
    │  Key: "rate_limit:{IP}"        │────→│    Redis     │
    └────────┬───────────────────────┘  ←──│  Data Store  │
             │                             └──────────────┘
             │ Bucket State
        ┌────┴────┐
        │         │
     Exists   Not Exists
        │         │
        │         ↓
        │    ┌─────────────────────────────┐
        │    │  Process 2.1.3:             │
        │    │  Create Bucket              │
        │    │  Configuration              │
        │    │                             │
        │    │  Input Data:                │
        │    │  - capacity: 100 (from      │
        │    │    RateLimitProperties)     │
        │    │  - refill: 100 tokens       │
        │    │  - duration: 1 minute       │
        │    └─────────┬───────────────────┘
        │              │
        │              │ Bucket Configuration
        │              ↓
        │    ┌─────────────────────────────┐
        │    │  Process 2.1.4:             │
        │    │  Store Bucket in Redis      │     ┌──────────────┐
        │    │  via ProxyManager           │────→│    Redis     │
        │    └─────────┬───────────────────┘     └──────────────┘
        │              │
        └──────────────┘ Bucket Retrieved/Created
                 │
                 ↓
    ┌────────────────────────────────┐
    │  Process 2.1.5:                │
    │  Try to consume 1 token        │
    │  bucket.tryConsume(1)          │
    │                                │
    │  Atomic Operation in Redis     │
    └────────┬───────────────────────┘
             │
             │ Consumption Result
        ┌────┴────┐
        │         │
      true      false
   (success)  (no tokens)
        │         │
        ↓         ↓
     Allow    Rate Limit
   Request    Exceeded
        │         │
        └────┬────┘
             │
             ↓ Output: boolean
```

---

## Configuration & Initialization Data Flow

Shows how configuration data flows through the system at startup.

```
┌─────────────────────┐
│  application.       │
│  properties         │
│                     │
│  rate.limit.        │
│    capacity=100     │
│    tokens=100       │
│    duration=1       │
│    durationUnit=... │
└─────────┬───────────┘
          │
          │ 1. Loaded by Spring Boot
          │    @ConfigurationProperties
          ↓
┌─────────────────────┐
│  RateLimitProperties│
│  Bean               │
│                     │
│  Fields populated:  │
│  - capacity: 100    │
│  - tokens: 100      │
│  - duration: 1      │
│  - durationUnit: MIN│
└─────────┬───────────┘
          │
          │ 2. Injected via
          │    Constructor/Field
          ↓
┌─────────────────────┐      3. Uses Redis Config
│  RateLimitService   │ ←─────────────────────
│                     │      (RedisConnectionFactory)
│  Initialization:    │
│  - Read properties  │
│  - Create           │     ┌──────────────┐
│    ProxyManager     │────→│    Redis     │
│  - Configure        │     │  Connection  │
│    Bucket4j with    │     └──────────────┘
│    capacity/refill  │
└─────────────────────┘
          │
          │ 4. Service Ready
          │    to handle requests
          ↓
    [Application Running]
```

---

## Data Entities

### 1. HTTP Request Data
- **Source**: Client
- **Contains**:
  - HTTP Method (GET, POST, etc.)
  - Request Path (/api/hello)
  - Client IP Address (192.168.1.1)
  - Headers
  - Body (optional)

### 2. Client Identifier
- **Source**: Extracted from HTTP Request
- **Format**: String (IP address or user ID)
- **Example**: "192.168.1.1"

### 3. Bucket State (Redis)
- **Key**: "rate_limit:{clientId}"
- **Value**: Serialized Bucket4j state
  - Available tokens: long
  - Last refill timestamp: long
  - Configuration: BucketConfiguration

### 4. Rate Limit Configuration
- **Source**: RateLimitProperties
- **Fields**:
  - capacity: int
  - tokens: int
  - duration: long
  - durationUnit: String

### 5. HTTP Response Data
- **Destination**: Client
- **Contains**:
  - Status Code (200, 429, etc.)
  - Headers:
    - X-RateLimit-Limit
    - X-RateLimit-Remaining
    - Retry-After (if 429)
  - Body (JSON/String)

---

## Data Flow Scenarios

### Scenario 1: First Request from New Client
```
Client (New IP) → Filter → Service → Redis (no bucket exists)
→ Create bucket with 100 tokens → Consume 1 token
→ Return success (99 remaining) → Controller → Response with headers
```

### Scenario 2: Request Within Limit
```
Client → Filter → Service → Redis (bucket exists, 50 tokens)
→ Consume 1 token → Return success (49 remaining)
→ Controller → Response with headers
```

### Scenario 3: Request Exceeding Limit
```
Client → Filter → Service → Redis (bucket exists, 0 tokens)
→ Cannot consume → Return false → Throw exception
→ ExceptionHandler → 429 Response with Retry-After
```

### Scenario 4: Rate Limit Status Check
```
Client → RateLimitController → Service → Redis (get bucket)
→ Check available tokens (don't consume) → Return count
→ Build RateLimitResponse DTO → Return JSON
```

---

Generated for Bouncer Rate Limiting Application
