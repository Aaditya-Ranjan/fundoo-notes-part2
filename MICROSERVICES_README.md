# Fundoo Notes - Microservices Architecture (Spring Cloud)

## Study Note from Doc
> "Spring Cloud is used when one backend starts becoming multiple cooperating services.
>  At beginner level, understand it as a set of tools for distributed systems:
>  centralized configuration, service discovery, API gateway, fault tolerance,
>  and inter-service communication patterns."

---

## Current State (Single Application)
All modules run in one Spring Boot app:
```
fundoo-notes (port 8080)
├── User management
├── Notes management
├── Redis caching
├── JMS messaging
├── RabbitMQ messaging
└── Batch processing
```

## Future State (Microservices)
When the application grows, split into independent services:

```
                    ┌─────────────────────────┐
  React Frontend    │   API Gateway (8080)     │   ← Spring Cloud Gateway
  localhost:3000 ──►│   routes all /api/** to  │
                    │   correct microservice   │
                    └──────────┬──────────────┘
                               │ Eureka Discovery
          ┌────────────────────┼────────────────────┐
          ▼                    ▼                    ▼
  ┌───────────────┐  ┌──────────────────┐  ┌────────────────────┐
  │ USER-SERVICE  │  │  NOTES-SERVICE   │  │ REMINDER-SERVICE   │
  │ (port 8081)   │  │  (port 8082)     │  │ (port 8083)        │
  │               │  │                  │  │                    │
  │ /api/users/** │  │ /api/notes/**    │  │ /api/reminders/**  │
  │               │  │ /api/batch/**    │  │                    │
  │ ─── DB ──── │  │ ─── DB ──────── │  │ ─── DB ────────── │
  │ users table   │  │ notes table      │  │ reminders table    │
  └───────────────┘  └──────────────────┘  └────────────────────┘
          │                    │                    │
          └────────────────────┼────────────────────┘
                    ┌──────────▼──────────┐
                    │  NOTIFICATION-SVC   │
                    │  (port 8084)        │
                    │  Listens to         │
                    │  RabbitMQ queues    │
                    │  Sends email/push   │
                    └─────────────────────┘
```

---

## Spring Cloud Components

| Component | What it does | Config |
|---|---|---|
| **Eureka Server** | Service registry — services register here | port 8761 |
| **API Gateway** | Single entry point — routes requests to services | port 8080 |
| **@EnableDiscoveryClient** | Registers this service with Eureka | on each service |
| **lb://SERVICE-NAME** | Gateway uses Eureka to resolve service hostname | gateway.yml |
| **Config Server** | Centralized config for all services | optional |

---

## Gateway Route Design

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://USER-SERVICE    # lb = load balancer via Eureka
          predicates:
            - Path=/api/users/**

        - id: notes-service
          uri: lb://NOTES-SERVICE
          predicates:
            - Path=/api/notes/**
```

---

## @EnableDiscoveryClient Usage

Each microservice registers with Eureka:

```java
@SpringBootApplication
@EnableDiscoveryClient  // registers with Eureka server
public class NotesServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotesServiceApplication.class, args);
    }
}
```

---

## Exam-Ready Answer

> **Why is Spring Cloud needed?**
>
> When a single Spring Boot application becomes too large or needs
> independent deployment, Spring Cloud provides:
> - **Centralized config** (Config Server) — one place to manage all service properties
> - **Service discovery** (Eureka) — services find each other dynamically without hardcoded URLs
> - **API Gateway** — single entry point for the frontend; routes requests to correct service
> - **Scalability** — each service can be scaled independently
> - **Resilience** — circuit breaker protects system when a service is slow or down
> - **Easier management** — smaller, focused codebases per service

---

## Migration Steps (Current → Microservices)

1. Start with the current single application (Part 2 state)
2. Identify service boundaries (User, Notes, Reminder, Notification)
3. Create Eureka Server project
4. Split each module into its own Spring Boot project
5. Add `@EnableDiscoveryClient` to each service
6. Configure API Gateway routes
7. Replace direct service calls with Feign client or RestTemplate + Eureka
8. Add Config Server for centralized properties management
