# Architecture Notes

## Snapshot

This repository implements a local microservices-based car rental platform with four main backend components:

- an API gateway for browser-facing routing and login
- a reservation domain service
- a payment service
- a user-management service

The supporting infrastructure includes PostgreSQL, Keycloak, Kafka, Kafka Connect, Debezium, and a React frontend used for end-to-end interaction.

## Service Responsibilities

### API Gateway

- Handles browser login with Keycloak using OAuth2/OIDC.
- Maintains session-based access for the frontend.
- Applies route-level authorization rules before forwarding requests.
- Relays tokens to downstream services for `/api/v1/...` routes.
- Exposes `/me` so the frontend can fetch the authenticated user profile and CSRF token.

Observed routes in [Infrastructure/compose.yaml](/C:/Users/franc/Desktop/lab5-g19/Infrastructure/compose.yaml) and [APIGateway/apigateway/src/main/resources/application.yaml](/C:/Users/franc/Desktop/lab5-g19/APIGateway/apigateway/src/main/resources/application.yaml):

- `/api/v1/reservations/**` -> reservation service
- `/api/v1/models/**` -> reservation service
- `/api/v1/vehicles/**` -> reservation service
- `/api/v1/users/**` -> user-management service
- `/ui/**` -> local frontend redirect

### Reservation Service

Primary domain owner for:

- vehicle models
- vehicles
- technical specs
- maintenances
- notes
- reservations
- reservation states

Notable behaviors:

- creates reservations and updates vehicle status
- calculates availability
- supports pickup and drop-off transitions
- generates payment orders by calling the payment service
- calls the user-management service and payment service with client-credentials tokens
- persists reservation state transitions in a dedicated table that is also part of the CDC setup

### Payment Service

Primary domain owner for:

- payment orders
- PayPal integration
- outbox events

Notable behaviors:

- validates reservation existence by calling the reservation service
- creates PayPal orders and stores approval links
- uses idempotency keys to avoid duplicate order creation
- captures and voids PayPal-backed orders
- writes outbox events to the database for Debezium/Kafka publication
- consumes Kafka topics related to order outbox events and reservation state changes

### User Management Service

Owns application user records used by the platform backend:

- create, update, delete, fetch users
- check customer eligibility

The gateway also attempts to provision a local user record after successful Keycloak login.

## Security Model

### Browser Login

- The browser authenticates through the API gateway with Keycloak.
- The gateway maps realm roles from the OIDC user info into Spring Security roles.
- The gateway then routes requests based on those roles.

### Downstream Services

- Reservation, payment, and user-management services all validate JWT bearer tokens as OAuth2 resource servers.
- Reservation and payment services also use separate client-credentials flows for service-to-service calls.

### Important Note

The realm export and service configs contain development credentials and client secrets intended for local setup. That is acceptable for an academic/dev environment, but it is not production-grade secret handling.

## Data And Integration

### Databases

The main Postgres instance initializes three logical service databases:

- `reservations`
- `users`
- `orders`

Keycloak uses a separate Postgres instance.

### CDC And Messaging

The Compose stack installs Kafka Connect and Debezium to capture changes from:

- `public.reservation_state_entity` in the reservations database
- `public.outbox_event` in the orders database

This is the most interesting systems piece in the repo because it shows an attempt to decouple service state changes from synchronous calls.

## Degree Of Completeness

What is clearly implemented:

- core REST APIs for reservations, vehicles, models, users, and orders
- gateway-based authentication and authorization
- local infrastructure bootstrapping with Compose
- Flyway migrations for all backend services
- PayPal order creation/capture integration
- test coverage across multiple backend services

What is clearly partial or rough:

- some event-driven state transitions appear only partially aligned across services
- local startup still depends on manual environment knowledge
- gateway/frontend integration is functional but not fully polished
- dev secrets are committed as part of the local academic setup


