# Parking Ticket Management API

## 1. Purpose

This project implements a RESTful API for managing parking tickets.
It allows registering vehicle entries, calculating parking fees based on elapsed time,
and processing ticket payments.

The solution was developed as part of a backend technical assessment, emphasizing:
- Clean / Hexagonal Architecture
- Explicit business rules
- PostgreSQL persistence
- Unit and integration testing
- Dockerized execution

---

## 2. Architectural Overview

The application follows a Hexagonal (Ports & Adapters) Architecture,
ensuring separation of concerns, testability, and infrastructure independence.

### 2.1 High-Level Flow

```
+-------------------+
|  HTTP Controller  |
+-------------------+
          |
          v
+-------------------+
|  Application      |
|  Use Case         |
+-------------------+
          |
          v
+-------------------+
|  Domain Gateway   |  (Port)
+-------------------+
          |
          v
+-------------------+
| Repository        |  (Adapter)
| Adapter (JPA)     |
+-------------------+
          |
          v
+-------------------+
| PostgreSQL        |
+-------------------+
```

### 2.2 Package Structure

```
io.paymeter.assessment
├── domain
│   ├── ticket
│   │   ├── Ticket
│   │   └── gateway (TicketGateway)
│   └── exception
│
├── application
│   ├── usecase
│   │   ├── RegisterTicketUseCase
│   │   ├── CalculateUseCase
│   │   └── PayTicketUseCase
│   └── config
│
└── infrastructure
    ├── controller
    └── repository
        ├── helper
        └── ticket
```

### 2.3 Architectural Decisions

- Domain layer is completely framework-agnostic
- Business logic is isolated inside use cases
- Persistence is abstracted via a gateway interface
- Infrastructure depends on domain, never the opposite
- Explicit mapping between domain models and persistence entities

---

## 3. Domain Model

### 3.1 Ticket Aggregate

```
Ticket
 ├── id : Long
 ├── plate : String
 ├── entryTime : Instant
 ├── exitTime : Instant
 ├── totalAmount : BigDecimal
 └── active : boolean
```

### 3.2 Business Rules

- Only one active ticket per vehicle plate is allowed
- Parking time is charged by full hours
- Minimum billing is one hour
- A ticket must be calculated before payment
- Time is handled using `Instant` to avoid timezone issues

---

## 4. Application Use Cases

### 4.1 RegisterTicketUseCase

Responsibilities:
- Validate no active ticket exists for the plate
- Create a new active ticket
- Initialize total amount to zero

Failure scenarios:
- Active ticket exists → 409 CONFLICT

---

### 4.2 CalculateUseCase

Responsibilities:
- Retrieve active ticket
- Calculate elapsed hours using `ChronoUnit.HOURS`
- Apply minimum billing rule
- Set exit time and total amount

Failure scenarios:
- No active ticket → 404 NOT FOUND

---

### 4.3 PayTicketUseCase

Responsibilities:
- Validate ticket existence
- Ensure calculation has been performed
- Mark ticket as inactive

Failure scenarios:
- No active ticket → 404 NOT FOUND
- Missing calculation → 400 BAD REQUEST

---

## 5. Persistence Layer

### 5.1 Repository Adapter Pattern

```
TicketGateway (Interface)
        ↑
TicketRepositoryAdapter
        ↑
Spring Data JPA Repository
        ↑
PostgreSQL
```

- Gateway defines persistence contract
- Adapter handles mapping and persistence logic
- JPA entities are isolated from domain models

### 5.2 JPA Entity

```
TicketEntity
 ├── id : Long
 ├── plate : String
 ├── entryTime : Instant
 ├── exitTime : Instant
 ├── totalAmount : BigDecimal
 └── active : boolean
```

---

## 6. REST API Design

### 6.1 Endpoints

Register Ticket
```
POST /tickets/register/{plate}
```

Calculate Parking Fee
```
POST /tickets/calculate/{plate}
```

Pay Ticket
```
PUT /tickets/pay/{plate}
```

### 6.2 Error Handling

- Centralized using `@RestControllerAdvice`
- Domain-specific exceptions mapped to HTTP status codes
- Consistent error response format

---

## 7. Testing Strategy

### 7.1 Unit Tests

- All use cases are fully unit tested
- Tools: JUnit 5 + Mockito
- No Spring context
- No database
- Focused on business rules and edge cases

---

### 7.2 Integration Tests (Database)

Integration tests validate real interaction with PostgreSQL:

- JPA mappings
- Repository queries
- Adapter mapping (Entity ↔ Domain)

Implementation:
- @SpringBootTest
- Testcontainers with PostgreSQL
- No mocks
- Production-like environment

---

## 8. Running the Application

### 8.1 Using Docker Compose (Recommended)

```
docker-compose up --build
```

Services:
- Spring Boot API
- PostgreSQL 16

API available at:
```
http://localhost:8080
```

---

### 8.2 Running Locally

Requirements:
- Java 17
- PostgreSQL

```
./gradlew bootRun
```

---

## 9. API Documentation

Swagger UI:
```
http://localhost:8080/swagger-ui.html
```

---

## 10. Configuration

Parking price per hour:

```
price:
  hour: 1500
```

Injected via Spring configuration properties.

---

## 11. Test Execution

Run all tests (unit + integration):

```
./gradlew test
```

Docker must be running for Testcontainers-based tests.

---

## 12. Assessment Compliance Matrix

| Requirement                     | Status |
|--------------------------------|--------|
| REST API                       | ✔      |
| PostgreSQL                     | ✔      |
| Clean Architecture             | ✔      |
| Unit Tests                     | ✔      |
| Integration Tests with DB      | ✔      |
| Dockerized Execution           | ✔      |
| API Documentation (Swagger)    | ✔      |

---

## 13. Notes and Future Improvements

- Pricing strategy can be externalized for dynamic pricing rules
- Domain events could be added for extensibility
- Flyway/Liquibase could be introduced for schema migrations
- Read/write separation could be applied if scalability is required

---

## Author

Backend technical assessment implementation demonstrating clean architecture,
testability, and production-ready design.
