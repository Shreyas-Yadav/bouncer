# Deployment Diagram - Bouncer Rate Limiting Application

## Overview
This document shows how the Bouncer application components are deployed in a production environment, including infrastructure, networking, and scalability considerations.

---

## Production Deployment Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    Production Environment                        │
│                         (Cloud/On-Premise)                       │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │                    Client Layer                             │ │
│  │                                                              │ │
│  │  ┌──────────┐   ┌──────────┐   ┌──────────┐   ┌─────────┐  │ │
│  │  │  Web     │   │ Mobile   │   │  API     │   │ Third   │  │ │
│  │  │ Browser  │   │   App    │   │ Client   │   │ Party   │  │ │
│  │  │          │   │          │   │ (Postman)│   │ Service │  │ │
│  │  └────┬─────┘   └────┬─────┘   └────┬─────┘   └────┬────┘  │ │
│  │       │              │              │              │        │ │
│  └───────┼──────────────┼──────────────┼──────────────┼────────┘ │
│          │              │              │              │          │
│          └──────────────┴──────────────┴──────────────┘          │
│                         │                                        │
│                    HTTPS/HTTP                                    │
│                    Port 80/443                                   │
│                         │                                        │
│  ┌──────────────────────┼──────────────────────────────────────┐ │
│  │                      ↓                                       │ │
│  │           ┌───────────────────────┐                          │ │
│  │           │   Load Balancer       │                          │ │
│  │           │   (NGINX / AWS ALB /  │                          │ │
│  │           │    GCP Load Balancer) │                          │ │
│  │           │                       │                          │ │
│  │           │   Features:           │                          │ │
│  │           │   - SSL Termination   │                          │ │
│  │           │   - Health Checks     │                          │ │
│  │           │   - Round Robin       │                          │ │
│  │           │   - Session Affinity  │                          │ │
│  │           └───────────┬───────────┘                          │ │
│  │                       │                                      │ │
│  │         ┌─────────────┼─────────────┐                        │ │
│  │         │             │             │                        │ │
│  │   ┌─────▼─────┐ ┌─────▼─────┐ ┌─────▼─────┐                │ │
│  │   │  App      │ │  App      │ │  App      │                │ │
│  │   │ Instance 1│ │ Instance 2│ │ Instance 3│                │ │
│  │   │           │ │           │ │           │                │ │
│  │   │ ┌───────┐ │ │ ┌───────┐ │ │ ┌───────┐ │                │ │
│  │   │ │Bouncer│ │ │ │Bouncer│ │ │ │Bouncer│ │                │ │
│  │   │ │Spring │ │ │ │Spring │ │ │ │Spring │ │                │ │
│  │   │ │ Boot  │ │ │ │ Boot  │ │ │ │ Boot  │ │                │ │
│  │   │ │  App  │ │ │ │  App  │ │ │ │  App  │ │                │ │
│  │   │ │       │ │ │ │       │ │ │ │       │ │                │ │
│  │   │ │Port   │ │ │ │Port   │ │ │ │Port   │ │                │ │
│  │   │ │8080   │ │ │ │8080   │ │ │ │8080   │ │                │ │
│  │   │ └───┬───┘ │ │ └───┬───┘ │ │ └───┬───┘ │                │ │
│  │   │     │     │ │     │     │ │     │     │                │ │
│  │   │  Docker/  │ │  Docker/  │ │  Docker/  │                │ │
│  │   │  K8s Pod  │ │  K8s Pod  │ │  K8s Pod  │                │ │
│  │   └─────┼─────┘ └─────┼─────┘ └─────┼─────┘                │ │
│  │         │             │             │                        │ │
│  │         └─────────────┼─────────────┘                        │ │
│  │                       │                                      │ │
│  │              Application Layer                               │ │
│  │              (Horizontally Scalable)                         │ │
│  └───────────────────────┼──────────────────────────────────────┘ │
│                          │                                        │
│                   Lettuce Connection Pool                         │
│                   (Persistent Connections)                        │
│                          │                                        │
│  ┌───────────────────────┼──────────────────────────────────────┐ │
│  │                       ↓                                       │ │
│  │              ┌─────────────────┐                              │ │
│  │              │  Redis Cluster  │                              │ │
│  │              │  (High Availability)                           │ │
│  │              │                 │                              │ │
│  │   ┌──────────┼─────────────────┼──────────┐                  │ │
│  │   │          │                 │          │                  │ │
│  │   │  ┌───────▼──────┐  ┌───────▼──────┐  │                  │ │
│  │   │  │ Redis Master │  │ Redis Slave  │  │                  │ │
│  │   │  │  (Primary)   │  │ (Replica 1)  │  │                  │ │
│  │   │  │              │  │              │  │                  │ │
│  │   │  │ Port: 6379   │  │ Port: 6379   │  │                  │ │
│  │   │  │              │──>│              │  │                  │ │
│  │   │  │ Data:        │  │ Read-only    │  │                  │ │
│  │   │  │ - Buckets    │  │ replica      │  │                  │ │
│  │   │  │ - Tokens     │  │              │  │                  │ │
│  │   │  │ - State      │  │              │  │                  │ │
│  │   │  └──────────────┘  └──────────────┘  │                  │ │
│  │   │          │                            │                  │ │
│  │   │          │  ┌───────▼──────┐          │                  │ │
│  │   │          │  │ Redis Slave  │          │                  │ │
│  │   │          │  │ (Replica 2)  │          │                  │ │
│  │   │          │  │              │          │                  │ │
│  │   │          └─>│ Port: 6379   │          │                  │ │
│  │   │             │              │          │                  │ │
│  │   │             │ Read-only    │          │                  │ │
│  │   │             │ replica      │          │                  │ │
│  │   │             └──────────────┘          │                  │ │
│  │   │                                       │                  │ │
│  │   │        Cache/Data Layer               │                  │ │
│  │   │        (Persistence: AOF + RDB)       │                  │ │
│  │   └───────────────────────────────────────┘                  │ │
│  │                                                               │ │
│  └───────────────────────────────────────────────────────────────┘ │
│                                                                  │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │                  Monitoring & Observability                │  │
│  │                                                             │  │
│  │  ┌─────────────┐  ┌──────────────┐  ┌─────────────┐       │  │
│  │  │ Prometheus  │  │   Grafana    │  │  Logging    │       │  │
│  │  │  (Metrics)  │  │ (Dashboard)  │  │ (ELK/       │       │  │
│  │  │             │  │              │  │  Splunk)    │       │  │
│  │  │ - Request   │  │ - CPU Usage  │  │             │       │  │
│  │  │   rate      │  │ - Memory     │  │ - Request   │       │  │
│  │  │ - Rate      │  │ - Latency    │  │   logs      │       │  │
│  │  │   limits    │  │ - Redis      │  │ - Errors    │       │  │
│  │  │   hit       │  │   stats      │  │ - Audit     │       │  │
│  │  └─────────────┘  └──────────────┘  └─────────────┘       │  │
│  │                                                             │  │
│  └───────────────────────────────────────────────────────────┘  │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘

Legend:
─────>  Data Flow
━━━━>  Replication
═════>  Monitoring
```

---

## Detailed Component Deployment

### Application Server (Spring Boot Instance)

```
┌──────────────────────────────────────────────┐
│   Docker Container / K8s Pod                 │
│   Image: bouncer:latest                      │
│                                              │
│  ┌────────────────────────────────────────┐  │
│  │  Java Runtime Environment              │  │
│  │  OpenJDK 17                            │  │
│  │                                        │  │
│  │  ┌──────────────────────────────────┐  │  │
│  │  │  Spring Boot Application         │  │  │
│  │  │  (Embedded Tomcat)               │  │  │
│  │  │                                  │  │  │
│  │  │  Port: 8080                      │  │  │
│  │  │  Management Port: 8081           │  │  │
│  │  │                                  │  │  │
│  │  │  ┌────────────────────────────┐  │  │  │
│  │  │  │  Servlet Filter Chain      │  │  │  │
│  │  │  │  - RateLimitFilter         │  │  │  │
│  │  │  │  - (Other filters)         │  │  │  │
│  │  │  └────────────────────────────┘  │  │  │
│  │  │                                  │  │  │
│  │  │  ┌────────────────────────────┐  │  │  │
│  │  │  │  Controllers               │  │  │  │
│  │  │  │  - ApiController           │  │  │  │
│  │  │  │  - RateLimitController     │  │  │  │
│  │  │  └────────────────────────────┘  │  │  │
│  │  │                                  │  │  │
│  │  │  ┌────────────────────────────┐  │  │  │
│  │  │  │  Services                  │  │  │  │
│  │  │  │  - RateLimitService        │  │  │  │
│  │  │  └────────────────────────────┘  │  │  │
│  │  │                                  │  │  │
│  │  │  ┌────────────────────────────┐  │  │  │
│  │  │  │  Bucket4j Integration      │  │  │  │
│  │  │  │  - LettuceBasedProxy       │  │  │  │
│  │  │  │    Manager                 │  │  │  │
│  │  │  │  - Connection Pool         │  │  │  │
│  │  │  └────────────────────────────┘  │  │  │
│  │  │                                  │  │  │
│  │  │  ┌────────────────────────────┐  │  │  │
│  │  │  │  Health Endpoints          │  │  │  │
│  │  │  │  - /actuator/health        │  │  │  │
│  │  │  │  - /actuator/metrics       │  │  │  │
│  │  │  └────────────────────────────┘  │  │  │
│  │  └──────────────────────────────────┘  │  │
│  └────────────────────────────────────────┘  │
│                                              │
│  Resources:                                  │
│  - Memory: 512MB - 1GB (JVM Heap)            │
│  - CPU: 1-2 cores                            │
│  - Disk: 100MB (application)                 │
│                                              │
│  Environment Variables:                      │
│  - SPRING_DATA_REDIS_HOST=redis-cluster     │
│  - SPRING_DATA_REDIS_PORT=6379               │
│  - RATE_LIMIT_CAPACITY=100                   │
│  - RATE_LIMIT_DURATION=1                     │
│                                              │
└──────────────────────────────────────────────┘
```

### Redis Cluster Configuration

```
┌──────────────────────────────────────────────┐
│   Redis Master Node                          │
│   (Primary - Write Operations)              │
│                                              │
│  Host: redis-master.example.com              │
│  Port: 6379                                  │
│  Protocol: RESP3                             │
│                                              │
│  Configuration:                              │
│  ┌────────────────────────────────────────┐  │
│  │  Persistence:                          │  │
│  │  - AOF (Append-Only File): Enabled    │  │
│  │  - RDB Snapshots: Every 5 minutes     │  │
│  │                                        │  │
│  │  Memory:                               │  │
│  │  - Max Memory: 2GB                     │  │
│  │  - Eviction Policy: allkeys-lru        │  │
│  │                                        │  │
│  │  Security:                             │  │
│  │  - Password Authentication             │  │
│  │  - TLS Encryption (optional)           │  │
│  │                                        │  │
│  │  Data Structure:                       │  │
│  │  Key Pattern:                          │  │
│  │    "rate_limit:{clientId}"             │  │
│  │  Value:                                │  │
│  │    Bucket4j serialized state           │  │
│  │    - Available tokens: long            │  │
│  │    - Last refill timestamp: long       │  │
│  │    - Bucket configuration              │  │
│  │                                        │  │
│  │  TTL: Based on rate limit window       │  │
│  └────────────────────────────────────────┘  │
│                                              │
│  Replication:                                │
│  - Streaming replication to slaves          │
│  - Async replication (configurable)         │
│                                              │
│  Resources:                                  │
│  - Memory: 2-4GB                             │
│  - CPU: 2 cores                              │
│  - Disk: 10GB (persistence)                  │
│                                              │
└──────────────────────────────────────────────┘

┌──────────────────────────────────────────────┐
│   Redis Slave Nodes (x2)                     │
│   (Read Replicas)                            │
│                                              │
│  - Read-only operations                      │
│  - Automatic failover with Sentinel          │
│  - Same configuration as master              │
│  - Continuous replication from master        │
│                                              │
└──────────────────────────────────────────────┘
```

---

## Network Architecture

```
                        Internet
                           │
                           ↓
                  ┌────────────────┐
                  │   Firewall     │
                  │   (WAF)        │
                  │   Port 80/443  │
                  │   Allow HTTP/S │
                  └────────┬───────┘
                           │
                  DMZ Network
                  (Public Subnet)
                           │
                           ↓
                  ┌────────────────┐
                  │  Load Balancer │
                  │  Public IP     │
                  │  10.0.0.100    │
                  └────────┬───────┘
                           │
         ┌─────────────────┼─────────────────┐
         │                 │                 │
         ↓                 ↓                 ↓
    ┌────────┐        ┌────────┐       ┌────────┐
    │ App-1  │        │ App-2  │       │ App-3  │
    │10.0.1.1│        │10.0.1.2│       │10.0.1.3│
    │  :8080 │        │  :8080 │       │  :8080 │
    └───┬────┘        └───┬────┘       └───┬────┘
        │                 │                 │
        └─────────────────┼─────────────────┘
                          │
                 Private Network
                 App Tier Subnet
                 (10.0.1.0/24)
                          │
                          │ Internal Only
                          │ No Public Access
                          ↓
                  ┌───────────────┐
                  │ Redis Cluster │
                  │ Master:       │
                  │ 10.0.2.5:6379 │
                  │               │
                  │ Slaves:       │
                  │ 10.0.2.6:6379 │
                  │ 10.0.2.7:6379 │
                  └───────────────┘

                 Private Network
                 Data Tier Subnet
                 (10.0.2.0/24)
```

---

## Container/Kubernetes Deployment

### Docker Compose (Development/Small Scale)

```yaml
version: '3.8'

services:
  bouncer-app-1:
    image: bouncer:latest
    container_name: bouncer-app-1
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATA_REDIS_HOST=redis-master
      - SPRING_DATA_REDIS_PORT=6379
    depends_on:
      - redis-master
    networks:
      - bouncer-network

  bouncer-app-2:
    image: bouncer:latest
    container_name: bouncer-app-2
    ports:
      - "8081:8080"
    environment:
      - SPRING_DATA_REDIS_HOST=redis-master
      - SPRING_DATA_REDIS_PORT=6379
    depends_on:
      - redis-master
    networks:
      - bouncer-network

  redis-master:
    image: redis:7-alpine
    container_name: redis-master
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    command: redis-server --appendonly yes
    networks:
      - bouncer-network

  nginx-lb:
    image: nginx:alpine
    container_name: nginx-lb
    ports:
      - "80:80"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
    depends_on:
      - bouncer-app-1
      - bouncer-app-2
    networks:
      - bouncer-network

networks:
  bouncer-network:
    driver: bridge

volumes:
  redis-data:
```

### Kubernetes Deployment (Production Scale)

```yaml
# Application Deployment
apiVersion: apps/v1
kind: Deployment
metadata:
  name: bouncer-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: bouncer
  template:
    metadata:
      labels:
        app: bouncer
    spec:
      containers:
      - name: bouncer
        image: bouncer:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATA_REDIS_HOST
          value: "redis-service"
        - name: SPRING_DATA_REDIS_PORT
          value: "6379"
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 20
          periodSeconds: 5

---
# Redis StatefulSet
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: redis
spec:
  serviceName: redis-service
  replicas: 1
  selector:
    matchLabels:
      app: redis
  template:
    metadata:
      labels:
        app: redis
    spec:
      containers:
      - name: redis
        image: redis:7-alpine
        ports:
        - containerPort: 6379
        volumeMounts:
        - name: redis-storage
          mountPath: /data
  volumeClaimTemplates:
  - metadata:
      name: redis-storage
    spec:
      accessModes: [ "ReadWriteOnce" ]
      resources:
        requests:
          storage: 10Gi

---
# Load Balancer Service
apiVersion: v1
kind: Service
metadata:
  name: bouncer-service
spec:
  type: LoadBalancer
  selector:
    app: bouncer
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
```

---

## Scalability & High Availability

### Horizontal Scaling
- **Application Tier**: Scale to N instances behind load balancer
- **Redis**: Master-slave replication with Redis Sentinel for failover
- **Auto-scaling**: Based on CPU/Memory/Request rate metrics

### Load Distribution
- **Algorithm**: Round-robin or least-connections
- **Session**: Stateless (rate limit state in Redis)
- **Health Checks**: HTTP GET /actuator/health every 10s

### Disaster Recovery
- **Redis Backup**: AOF + RDB snapshots to S3/GCS
- **Application**: Containerized, can redeploy quickly
- **Multi-region**: Deploy in multiple availability zones

---

## Monitoring & Metrics

### Application Metrics (Prometheus)
- Request rate per endpoint
- Rate limit hits vs. allows
- Response time latency
- Error rate (4xx, 5xx)
- JVM heap usage

### Redis Metrics
- Memory usage
- Operations per second
- Key count
- Eviction rate
- Replication lag

### Alerts
- Rate limit hit rate > 80%
- Redis memory > 90%
- Application error rate > 5%
- Response time > 500ms

---

## Security Considerations

### Network Security
- Private subnets for Redis
- Security groups/firewall rules
- TLS for client ↔ load balancer
- Optional: TLS for app ↔ Redis

### Application Security
- Redis password authentication
- Input validation
- Rate limiting on sensitive endpoints
- CORS configuration

### Compliance
- Logging all rate limit violations
- Audit trail in centralized logging
- Data retention policies

---

Generated for Bouncer Rate Limiting Application
