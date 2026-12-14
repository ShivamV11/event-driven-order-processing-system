# Order Processing System

An event-driven, microservices-based Order Processing System built using **Java 17, Spring Boot, Apache Kafka, PostgreSQL, and Docker**.

The system demonstrates asynchronous communication between independent microservices, reliable event publishing using the Transactional Outbox Pattern, inventory management, and idempotent Kafka message consumption.

## Architecture

```mermaid
flowchart TD
    Client[Client / Postman]

    subgraph OrderService[Order Service - Port 8081]
        API[Order REST API]
        OS[Order Service]
        DB1[(PostgreSQL)]
        OUTBOX[(Outbox Events)]
        PUBLISHER[Scheduled Outbox Publisher]
    end

    KAFKA[Kafka Topic: order-created]

    subgraph InventoryService[Inventory Service - Port 8082]
        CONSUMER[Kafka Consumer]
        IS[Inventory Service]
        DB2[(PostgreSQL)]
        INVENTORY[(Inventory Table)]
        PROCESSED[(Processed Events)]
    end

    Client --> API
    API --> OS
    OS --> DB1
    OS --> OUTBOX
    OUTBOX --> PUBLISHER
    PUBLISHER --> KAFKA
    KAFKA --> CONSUMER
    CONSUMER --> IS
    IS --> INVENTORY
    IS --> PROCESSED
    INVENTORY --> DB2
    PROCESSED --> DB2
```

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend development |
| Spring Boot | Microservices development |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| Apache Kafka | Asynchronous event communication |
| PostgreSQL | Persistent data storage |
| Docker Compose | Infrastructure management |
| Kafbat UI | Kafka topic and message monitoring |
| Postman | API testing |
| Maven | Dependency and build management |
| IntelliJ IDEA | Development environment |

## Project Structure

```text
order-processing-system/
│
├── order-service/
│   ├── src/main/java/
│   │   └── com/example/order_service/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── dto/
│   │       ├── entity/
│   │       ├── event/
│   │       ├── producer/
│   │       ├── repository/
│   │       └── service/
│   ├── src/main/resources/
│   └── pom.xml
│
├── inventory-service/
│   ├── src/main/java/
│   │   └── com/example/inventory_service/
│   │       ├── config/
│   │       ├── consumer/
│   │       ├── controller/
│   │       ├── dto/
│   │       ├── entity/
│   │       ├── repository/
│   │       └── service/
│   ├── src/main/resources/
│   └── pom.xml
│
├── docker-compose.yml
└── README.md
```

## Services

### 1. Order Service

**Port:** `8081`

Responsibilities:

- Exposes REST APIs for order creation.
- Validates incoming order requests.
- Persists orders in PostgreSQL.
- Creates an Outbox Event in the same database transaction.
- Publishes pending events to Kafka through a scheduled publisher.

### 2. Inventory Service

**Port:** `8082`

Responsibilities:

- Exposes APIs to create and retrieve inventory.
- Consumes `ORDER_CREATED` events from Kafka.
- Checks available stock before deduction.
- Updates inventory quantities in PostgreSQL.
- Tracks successfully processed orders.
- Prevents duplicate inventory deductions using database-level idempotency.

## Event-Driven Communication

The services communicate asynchronously through Apache Kafka.

**Kafka Topic:** `order-created`

**Partitions:** 3

**Replication Factor:** 1

### Order Processing Flow

1. Client sends a request to Order Service.
2. Order Service validates and saves the order.
3. An `ORDER_CREATED` event is persisted in the Outbox table within the same transaction.
4. Scheduled Outbox Publisher retrieves pending events.
5. Publisher sends events to Kafka.
6. Inventory Service consumes the event.
7. Inventory Service validates stock availability.
8. Inventory quantity is deducted and the processed event is recorded in PostgreSQL.

## Design Patterns and Distributed Systems Concepts

### 1. Transactional Outbox Pattern

The Transactional Outbox Pattern prevents the dual-write problem when updating a database and publishing an event.

Order Service saves both:

- Order record.
- Corresponding Outbox event.

Both operations happen inside a single database transaction.

The scheduled publisher retrieves pending events and publishes them to Kafka.

**Current implementation:** Scheduled polling with a 5-second fixed delay.

### 2. Idempotent Kafka Consumer

Kafka consumers may receive duplicate messages. Processing the same order more than once must not result in multiple inventory deductions.

To handle this, Inventory Service maintains a `processed_events` table with a unique constraint on `order_id`.

It uses PostgreSQL:

```sql
INSERT INTO processed_events (order_id, processed_at)
VALUES (:orderId, CURRENT_TIMESTAMP)
ON CONFLICT (order_id) DO NOTHING;
```

The affected row count determines whether the event was successfully claimed:

- `1`: New event; continue processing.
- `0`: Duplicate event; skip processing.

The event insertion and inventory deduction execute inside one database transaction.

This provides atomic duplicate protection for concurrent attempts against the same order ID.

**Note:** The Outbox Publisher provides at-least-once delivery behavior. The idempotent consumer prevents repeated processing of the same order event. This is not an end-to-end exactly-once guarantee.

## Database Tables

### Order Service

| Table | Purpose |
|---|---|
| `orders` | Stores order information |
| `outbox_events` | Stores events awaiting publication and their publication status |

### Inventory Service

| Table | Purpose |
|---|---|
| `inventory` | Stores product stock quantities |
| `processed_events` | Tracks successfully processed order events |

## REST API Documentation

Base URLs:

- Order Service: `http://localhost:8081`
- Inventory Service: `http://localhost:8082`

### Order Service APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Create a new order |

**Example request:**

```json
{
  "customerId": 101,
  "productId": 201,
  "quantity": 5,
  "amount": 2500.00
}
```

### Inventory Service APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/inventory` | Create inventory for a product |
| GET | `/api/inventory/{productId}` | Retrieve product stock |
| GET | `/api/inventory/processed-events` | Retrieve processed order events |

**Create inventory request:**

```json
{
  "productId": 201,
  "availableQuantity": 100
}
```

**Get inventory response:**

```json
{
  "productId": 201,
  "availableQuantity": 95
}
```

**Processed events response:**

```json
[
  {
    "orderId": 24,
    "processedAt": "2026-12-14T19:40:30Z"
  }
]
```

## Local Development Setup

### Prerequisites

- Java 17
- Maven
- Docker Desktop
- IntelliJ IDEA
- Postman

### Infrastructure

Docker Compose manages the supporting infrastructure:

- Apache Kafka
- PostgreSQL
- Kafbat UI

Configuration:

| Component | Address |
|---|---|
| Kafka Bootstrap Server | `localhost:9092` |
| PostgreSQL | `localhost:5432` |
| Kafbat UI | `http://localhost:8085` |

Database configuration:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/orderdb
    username: postgres
    password: postgres
```

Start the Docker Compose infrastructure, then run both Spring Boot applications from IntelliJ IDEA.

Ensure the Kafka topic `order-created` exists before testing event processing.

## Current Implementation Status

- [x] Order Service REST API
- [x] Order persistence using PostgreSQL
- [x] Inventory Service REST APIs
- [x] Inventory persistence using PostgreSQL
- [x] Kafka producer and consumer integration
- [x] Order-created event publishing
- [x] Transactional Outbox Pattern
- [x] Scheduled Outbox Publisher
- [x] Inventory stock deduction
- [x] Processed events tracking
- [x] Atomic idempotency using PostgreSQL
- [x] Duplicate event delivery verification
- [x] End-to-end order-to-inventory flow verification

## Upcoming Improvements

- [ ] Kafka retry mechanism with exponential backoff
- [ ] Dead Letter Topic (DLT) for failed messages
- [ ] Order status lifecycle management
- [ ] Inventory reservation success/failure events
- [ ] Concurrency-safe inventory deduction
- [ ] Centralized exception handling
- [ ] JUnit 5 and Mockito unit tests
- [ ] Spring Boot integration tests
- [ ] Kafka integration testing
- [ ] Spring Boot Actuator and health checks
- [ ] Correlation ID and distributed tracing
- [ ] OpenAPI/Swagger documentation
- [ ] Production-oriented Docker configuration

## Learning Objectives

This project is designed to demonstrate practical backend engineering and distributed systems concepts:

- Microservices architecture
- Event-driven architecture
- Asynchronous messaging with Kafka
- Database transaction management
- Transactional Outbox Pattern
- Idempotent message processing
- Reliable event-driven communication
- PostgreSQL and Spring Data JPA
- Distributed systems fundamentals
