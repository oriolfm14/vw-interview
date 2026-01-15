# Preference Center API

**Author:** [Your Name Here]

A RESTful API for managing user consent preferences (email and SMS notifications) built with Kotlin and Spring Boot, following Hexagonal Architecture principles.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Design Decisions](#design-decisions)
- [Testing](#testing)
- [Assumptions and Trade-offs](#assumptions-and-trade-offs)

## Overview

This application provides a Preference Center API where users can manage their notification preferences. The system supports:

- **User Management**: CRUD operations for users identified by email
- **Consent Management**: Users can opt in/out of email and SMS notifications
- **Event Sourcing**: Full audit trail of all consent changes
- **Asynchronous Event Publishing**: Events are published asynchronously for external audit systems

### Key Features

- ✅ User CRUD operations
- ✅ Consent change event creation and retrieval
- ✅ Current consent state calculated from events (event sourcing pattern)
- ✅ Email validation and uniqueness enforcement
- ✅ Asynchronous event publishing for audit trail
- ✅ Comprehensive test coverage

## Architecture

This project follows a **simplified Hexagonal Architecture** (Ports & Adapters pattern), which provides clean separation of concerns without the full complexity of Domain-Driven Design.

### Architecture Layers

```
┌─────────────────────────────────────────┐
│         Infrastructure Layer            │
│  (Controllers, Repositories, Messaging) │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│        Application Layer                │
│     (Use Cases / Services)              │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│          Domain Layer                   │
│   (Entities, Value Objects, Events)     │
└─────────────────────────────────────────┘
```

### Layer Responsibilities

1. **Domain Layer** (`domain/`)
   - Contains business entities and value objects
   - Pure business logic with no dependencies on frameworks
   - Immutable entities for thread-safety

2. **Application Layer** (`application/`)
   - Orchestrates domain logic
   - Coordinates between domain and infrastructure
   - Contains use cases and services

3. **Infrastructure Layer** (`infrastructure/`)
   - **Persistence**: JPA entities, repositories, mappers
   - **Web**: REST controllers, DTOs, exception handling
   - **Messaging**: Async event publishing

### Why This Architecture?

- **Testability**: Domain logic can be tested without Spring Boot
- **Maintainability**: Clear boundaries make code easier to understand and modify
- **Flexibility**: Easy to swap implementations (e.g., database, message broker)
- **Interview-Ready**: Shows understanding of architectural patterns without over-engineering

## Technology Stack

- **Language**: Kotlin 1.9.20
- **Framework**: Spring Boot 3.2.0
- **Database**: H2 (in-memory, easily swappable to PostgreSQL)
- **Build Tool**: Gradle (Kotlin DSL)
- **Testing**: JUnit 5, MockK, Spring Boot Test
- **Event Publishing**: Spring ApplicationEventPublisher (can be extended to Kafka/RabbitMQ)

## Getting Started

### Prerequisites

- JDK 17 or higher
- Gradle 7.5+ (or use Gradle Wrapper)

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd vw-int
   ```

2. **Build the project**
   ```bash
   ./gradlew build
   ```

3. **Run the application**
   ```bash
   ./gradlew bootRun
   ```

   The API will be available at `http://localhost:8080`

4. **Access H2 Console** (for database inspection)
   - URL: `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:preferencedb`
   - Username: `sa`
   - Password: (empty)

### Running Tests

```bash
./gradlew test
```

## API Documentation

### Base URL

```
http://localhost:8080/api
```

### User Endpoints

#### Create User
```http
POST /api/users
Content-Type: application/json

{
  "email": "user@example.com"
}
```

**Response (201 Created):**
```json
{
  "id": "00000000-0000-0000-0000-000000000000",
  "email": "user@example.com",
  "consents": []
}
```

**Error (422 Unprocessable Entity):**
- Invalid email format
- Email already exists
- Blank email

#### Get User
```http
GET /api/users/{id}
```

**Response (200 OK):**
```json
{
  "id": "00000000-0000-0000-0000-000000000000",
  "email": "user@example.com",
  "consents": [
    {
      "id": "email_notifications",
      "enabled": true
    },
    {
      "id": "sms_notifications",
      "enabled": false
    }
  ]
}
```

#### Update User
```http
PUT /api/users/{id}
Content-Type: application/json

{
  "email": "newemail@example.com"
}
```

#### Delete User
```http
DELETE /api/users/{id}
```

**Response (204 No Content)**

### Consent Event Endpoints

#### Create Consent Event
```http
POST /api/consent-events
Content-Type: application/json

{
  "user": {
    "id": "00000000-0000-0000-0000-000000000000"
  },
  "consents": [
    {
      "id": "email_notifications",
      "enabled": true
    },
    {
      "id": "sms_notifications",
      "enabled": false
    }
  ]
}
```

**Response (201 Created):**
```json
{
  "id": "11111111-1111-1111-1111-111111111111",
  "user": {
    "id": "00000000-0000-0000-0000-000000000000"
  },
  "consents": [
    {
      "id": "email_notifications",
      "enabled": true
    },
    {
      "id": "sms_notifications",
      "enabled": false
    }
  ],
  "createdAt": "2024-01-01T12:00:00Z"
}
```

**Note:** Events can only be created and read (not updated or deleted) for audit purposes.

#### Get Events by User
```http
GET /api/consent-events?userId={id}
```

#### Get Event by ID
```http
GET /api/consent-events/{id}
```

### Example Flow

1. **Create a user:**
   ```bash
   curl -X POST http://localhost:8080/api/users \
     -H "Content-Type: application/json" \
     -d '{"email": "user@example.com"}'
   ```

2. **Create first consent event:**
   ```bash
   curl -X POST http://localhost:8080/api/consent-events \
     -H "Content-Type: application/json" \
     -d '{
       "user": {"id": "USER_ID_FROM_STEP_1"},
       "consents": [{"id": "email_notifications", "enabled": true}]
     }'
   ```

3. **Create second consent event (overrides email, adds SMS):**
   ```bash
   curl -X POST http://localhost:8080/api/consent-events \
     -H "Content-Type: application/json" \
     -d '{
       "user": {"id": "USER_ID_FROM_STEP_1"},
       "consents": [
         {"id": "email_notifications", "enabled": false},
         {"id": "sms_notifications", "enabled": true}
       ]
     }'
   ```

4. **Get user (current state calculated from events):**
   ```bash
   curl http://localhost:8080/api/users/USER_ID_FROM_STEP_1
   ```
   
   Response will show:
   - `email_notifications: false` (from second event)
   - `sms_notifications: true` (from second event)

## Design Decisions

### 1. Simplified Hexagonal Architecture

**Decision**: Use a simplified Hexagonal Architecture instead of full DDD.

**Rationale**: 
- Shows understanding of architectural patterns
- Maintains clean separation without over-engineering
- Easy to explain in interviews
- Keeps the codebase manageable for a 20-hour task

**Trade-off**: Not using full DDD patterns (aggregates, domain services, etc.) but this is appropriate for the scope.

### 2. Event Sourcing Pattern

**Decision**: Store events as the source of truth, calculate current state from events.

**Rationale**:
- Provides complete audit trail (requirement)
- Events are immutable (audit requirement)
- Current state is always derivable
- Enables time-travel queries (future enhancement)

**Implementation**: `ConsentCalculator` is a pure function that takes events and returns current state.

### 3. Immutable Domain Entities

**Decision**: Domain entities (`User`, `ConsentEvent`, `Consent`) are immutable data classes.

**Rationale**:
- Thread-safe by design
- Predictable behavior
- Aligns with functional programming principles
- Prevents accidental state mutations

### 4. Separation of Domain and Persistence Entities

**Decision**: Separate JPA entities from domain entities with mappers.

**Rationale**:
- Domain layer has no JPA dependencies (hexagonal architecture)
- Can change persistence technology without affecting domain
- Clear boundaries between layers
- Domain entities remain pure Kotlin

**Trade-off**: More code (mappers) but better architecture.

### 5. Asynchronous Event Publishing

**Decision**: Use Spring's `ApplicationEventPublisher` with `@Async` for event publishing.

**Rationale**:
- Non-blocking API responses
- Can be easily swapped to Kafka/RabbitMQ
- Simple implementation for interview task
- Shows understanding of async patterns

**Future Enhancement**: Replace with Kafka for production use.

### 6. Pure Function for State Calculation

**Decision**: `ConsentCalculator` is a pure function (no side effects).

**Rationale**:
- Easy to test (no mocks needed)
- Easy to reason about
- Can be used in multiple contexts
- Functional programming best practice

### 7. Validation at Multiple Layers

**Decision**: Validate at both DTO level (Bean Validation) and domain level.

**Rationale**:
- DTO validation catches issues early (422 responses)
- Domain validation ensures business rules are always enforced
- Defense in depth
- Clear error messages for API consumers

## Testing

### Test Strategy

1. **Unit Tests** (Domain & Application layers)
   - Fast, no Spring Boot context
   - Test business logic in isolation
   - Examples: `UserTest`, `ConsentCalculatorTest`, `UserServiceTest`

2. **Integration Tests** (Infrastructure layer)
   - Full Spring Boot context
   - Test entire request/response cycle
   - Examples: `UserControllerTest`, `ConsentEventControllerTest`

### Test Coverage

- ✅ Domain logic (consent calculation, validation)
- ✅ Application services (user operations, event creation)
- ✅ API endpoints (success and error cases)
- ✅ Edge cases (duplicate emails, invalid consent types, event ordering)

### Running Tests

```bash
# Run all tests
./gradlew test

# Run with coverage
./gradlew test jacocoTestReport
```

## Assumptions and Trade-offs

### Assumptions

1. **Email Uniqueness**: Assumed email must be unique across all users (business requirement).
2. **Event Ordering**: Events are ordered by `createdAt` timestamp. Assumed system clock is reliable.
3. **Consent Types**: Only two consent types (`email_notifications`, `sms_notifications`) as specified.
4. **Audit System**: Assumed external audit system will consume events asynchronously. Consumer not implemented (as per requirements).
5. **Database**: Using H2 for simplicity. In production, would use PostgreSQL or similar.

### Trade-offs

1. **Simplified Architecture vs Full DDD**
   - **Chosen**: Simplified Hexagonal Architecture
   - **Reason**: Appropriate for scope, easier to explain, shows understanding without over-engineering

2. **In-Memory Database vs Production DB**
   - **Chosen**: H2 in-memory
   - **Reason**: Easy setup, can be swapped to PostgreSQL with config change
   - **Production**: Would use PostgreSQL with proper connection pooling

3. **Spring Events vs Message Broker**
   - **Chosen**: Spring ApplicationEventPublisher
   - **Reason**: Simple, sufficient for interview task, can be swapped to Kafka
   - **Production**: Would use Kafka or RabbitMQ for reliability

4. **No Event Consumer Implementation**
   - **Chosen**: Only producer side
   - **Reason**: Requirements state consumer is optional
   - **Production**: Would implement consumer with proper error handling and retries

5. **No Authentication/Authorization**
   - **Chosen**: Not implemented
   - **Reason**: Not in requirements, out of scope
   - **Production**: Would add OAuth2/JWT authentication

## Future Enhancements

If this were a production system, I would consider:

1. **Message Broker Integration**: Replace Spring Events with Kafka for production-grade event streaming
2. **Database Migration**: Use Flyway/Liquibase for schema versioning
3. **Authentication**: Add OAuth2/JWT for secure API access
4. **API Documentation**: Add Swagger/OpenAPI documentation
5. **Monitoring**: Add metrics (Prometheus) and distributed tracing (Jaeger)
6. **Event Consumer**: Implement the audit system consumer with retry logic
7. **Caching**: Add Redis for frequently accessed user data
8. **Rate Limiting**: Protect API from abuse
9. **Event Replay**: Add ability to replay events for debugging
10. **Time-Travel Queries**: Allow querying user consent state at any point in time

## Interview Discussion Points

### Why Hexagonal Architecture?

- Shows separation of concerns
- Makes testing easier (domain logic independent of frameworks)
- Allows swapping infrastructure (database, message broker) without changing business logic
- Demonstrates understanding of architectural patterns

### Why Event Sourcing?

- Complete audit trail (requirement)
- Events are immutable (requirement)
- Can reconstruct state at any point in time
- Enables future features like time-travel queries

### Why Immutable Entities?

- Thread-safe by default
- Predictable behavior
- Prevents accidental mutations
- Aligns with functional programming

### Why Pure Functions?

- Easy to test (no mocks needed)
- Easy to reason about
- No side effects
- Can be reused in different contexts

### What Would You Change?

- Add message broker (Kafka) for production
- Add authentication/authorization
- Use PostgreSQL instead of H2
- Add comprehensive monitoring and logging
- Implement event consumer with retry logic
- Add API documentation (Swagger)

## License

This project is created for interview purposes.
