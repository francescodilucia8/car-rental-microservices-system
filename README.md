# Car Rental Platform

Curated showcase of a microservices-based car rental system developed as a group university project, with focus on backend and distributed systems engineering.

This repository highlights the system architecture, service interactions, and integration patterns, with cleaned documentation to make the implementation and design decisions easy to evaluate.

This project demonstrates practical experience in designing and integrating distributed backend services, including API gateway routing, authentication flows, and inter-service communication.

## Project Context

This project was originally developed as a group academic assignment.

This repository presents a curated version of that work:

- Focused on backend and systems engineering aspects
- Documented to clearly expose architecture and service interactions
- Honest about incomplete or development-oriented components
- Includes the frontend only for end-to-end context (not my contribution)

## What This Repository Demonstrates

- A Spring Boot and Kotlin microservice setup split across gateway, reservation, payment, and user-management domains.
- Role-based authentication and authorization with Keycloak, including browser login at the gateway and JWT validation in downstream services.
- PostgreSQL-backed services with Flyway migrations.
- Service-to-service communication over HTTP with machine-to-machine Keycloak tokens.
- Event-driven integration plumbing with Kafka, Kafka Connect, and Debezium-based CDC from Postgres tables.
- A payment flow that integrates PayPal order creation and capture into the reservation lifecycle.
- A realistic local development environment assembled with Docker Compose.

## Architecture

```mermaid
flowchart LR
    Browser["Browser / React UI"] --> Gateway["API Gateway :8080"]
    Gateway --> Reservation["Reservation Service :8082"]
    Gateway --> Users["User Management Service :8084"]
    Gateway --> Payment["Payment Service :8085"]
    Gateway --> Keycloak["Keycloak :9090"]

    Reservation --> PGReservations["Postgres reservations DB"]
    Users --> PGUsers["Postgres users DB"]
    Payment --> PGOrders["Postgres orders DB"]

    Reservation -->|client credentials| Users
    Reservation -->|client credentials| Payment
    Payment -->|client credentials| Reservation
    Payment --> PayPal["PayPal API"]

    PGReservations -->|CDC via Debezium| Kafka["Kafka"]
    PGOrders -->|CDC via Debezium| Kafka
    Kafka --> Payment
```

Additional implementation notes are in [docs/architecture.md](lab5-g19/docs/architecture.md).

## Services

| Component | Stack | Role |
| --- | --- | --- |
| `APIGateway/apigateway` | Spring Boot, Spring Security, Spring Cloud Gateway MVC, Kotlin | Entry point for browser traffic, OIDC login with Keycloak, token relay, route-level authorization, session-based frontend access. |
| `ReservationService/reservation` | Spring Boot, JPA, Flyway, Kafka, Kotlin | Core rental domain: vehicle catalog, models, maintenances, notes, reservations, availability, pickup and drop-off operations, payment-order initiation. |
| `PaymentService/payments` | Spring Boot, JPA, Flyway, Kafka, PayPal SDK, Kotlin | Payment order creation, PayPal orchestration, idempotency handling, order persistence, outbox event publishing, Kafka listeners. |
| `UserManagementService/usermanagement` | Spring Boot, JPA, Flyway, Kotlin | User record storage, eligibility lookup, user CRUD behind JWT authentication. |
| `Infrastructure` | Docker Compose, PostgreSQL, Kafka, Kafka Connect, Debezium, Keycloak | Local runtime environment and seeded IAM realm for integration testing and demos. |
| `ReservationFrontend` | React, TypeScript, Vite | Included to preserve the full end-to-end flow. Frontend implementation is not presented as my work. |

## My Contributions

The project was collaborative, but my work focused on backend development and system integration across multiple services.

- Contributed across multiple backend services with strong visibility over the overall architecture
- Coordinated task allocation and integration across a 4-member team
- Worked on reservation flows, service integration, and payment orchestration
- Contributed to API gateway and security setup (Keycloak-based authentication and role handling)
- Implemented and debugged inter-service communication patterns, including machine-to-machine authentication and REST interactions
- Worked on the local infrastructure setup (Docker Compose, PostgreSQL, Kafka, Debezium, Keycloak)

I do not claim ownership of the frontend or present this repository as a solo full-stack implementation.

## Tech Stack

Backend:
- Kotlin, Java 17
- Spring Boot 3
- Spring Security (OAuth2 Resource Server / Client)
- Spring Cloud Gateway

Data & Messaging:
- PostgreSQL
- Kafka, Kafka Connect, Debezium
- Flyway

Auth & Integration:
- Keycloak
- PayPal Server SDK

Frontend (context only):
- React, TypeScript, Vite

Tooling:
- Gradle
- Docker Compose

## Implemented Functionality

- Public browsing of vehicle models and vehicles through the gateway.
- Role-gated operations for reservations, fleet management, and user access.
- Reservation CRUD plus pickup, drop-off, and availability checks.
- Vehicle CRUD plus maintenance and notes management.
- User CRUD and eligibility lookup.
- Payment order creation with idempotency keys and PayPal approval links.
- Local Keycloak realm import and service-specific PostgreSQL databases.
- Unit and integration test suites in the backend services.

## Limitations

- This is development-oriented infrastructure, not a production deployment. Several URLs, ports, and client settings are hard-coded for local execution.
- The Keycloak realm export and local service configs include development credentials and client secrets suitable for a classroom/local environment, not for real deployment.
- Kafka and Debezium are wired in, but the end-to-end event choreography is only partially realized. For example, the payment service listens for reservation states such as `PAID` and `PAYMENT_FAILED`, while the reservation service currently persists `CREATED`, `ACTIVE`, and `CLOSE`.
- The Compose setup works as a local integration environment, but it still shows signs of academic-project roughness, including a Kafka hostname workaround documented in the original setup.
- The repository includes the frontend for completeness, but this showcase intentionally emphasizes backend and platform concerns.

## Local Setup

### 1. Start shared infrastructure

From `Infrastructure`:

```powershell
docker compose up
```

What this starts:

- PostgreSQL for service databases
- PostgreSQL for Keycloak
- Kafka
- Kafka Connect with Debezium connector installation
- Kafka UI
- Keycloak with imported `CAR-RESERVATION` realm

### 2. Provide PayPal sandbox credentials

Set `PAYPAL_CLIENT_ID` and `PAYPAL_CLIENT_SECRET` in [PaymentService/payments/.env](lab5-g19/PaymentService/payments/.env).

Without valid PayPal sandbox credentials, payment creation and capture flows will not work.

### 3. Run backend services

Start each service from its own directory:

```powershell
cd APIGateway/apigateway
./gradlew bootRun
```

```powershell
cd ReservationService/reservation
./gradlew bootRun
```

```powershell
cd PaymentService/payments
./gradlew bootRun
```

```powershell
cd UserManagementService/usermanagement
./gradlew bootRun
```

Expected local ports:

- Gateway: `8080`
- Reservation service: `8082`
- User management service: `8084`
- Payment service: `8085`
- Keycloak: `9090`
- Kafka UI: `8081`

### 4. Run the frontend

From `ReservationFrontend`:

```powershell
npm install
npm run dev
```

The frontend uses relative `/api/v1` calls and expects the gateway on `http://localhost:8080`.

## Recommended Evaluation Path

If you are reviewing this repository as a backend/systems project, the most relevant places to start are:

- [Infrastructure/compose.yaml]lab5-g19/Infrastructure/compose.yaml)
- [APIGateway/apigateway/src/main/resources/application.yaml](lab5-g19/APIGateway/apigateway/src/main/resources/application.yaml)
- [APIGateway/apigateway/src/main/kotlin/org/g19/lab05/apigateway/SecurityConfig.kt](lab5-g19/APIGateway/apigateway/src/main/kotlin/org/g19/lab05/apigateway/SecurityConfig.kt)
- [ReservationService/reservation/src/main/resources/application.yaml](lab5-g19/ReservationService/reservation/src/main/resources/application.yaml)
- [ReservationService/reservation/src/main/kotlin/org/g19/lab04/reservation/services/ReservationServiceImpl.kt](lab5-g19/ReservationService/reservation/src/main/kotlin/org/g19/lab04/reservation/services/ReservationServiceImpl.kt)
- [PaymentService/payments/src/main/kotlin/org/g19/lab04/payments/services/OrderServiceImpl.kt](lab5-g19/PaymentService/payments/src/main/kotlin/org/g19/lab04/payments/services/OrderServiceImpl.kt)
- [PaymentService/payments/src/main/kotlin/org/g19/lab04/payments/kafka/OrderListener.kt](lab5-g19/PaymentService/payments/src/main/kotlin/org/g19/lab04/payments/kafka/OrderListener.kt)
- [UserManagementService/usermanagement/src/main/kotlin/org/g19/lab04/usermanagement/services/UserServiceImpl.kt](lab5-g19/UserManagementService/usermanagement/src/main/kotlin/org/g19/lab04/usermanagement/services/UserServiceImpl.kt)

## Archived Academic Artifacts

Non-essential classroom-oriented files such as IDE `.http` requests, boilerplate `HELP.md` files, and Postman collections were moved to [archive/academic-artifacts](lab5-g19/archive/academic-artifacts) so the main repository stays easier to evaluate.
