
# Event-Driven Order Processing System

A distributed order processing application built using
Java, Spring Boot, Microservices, and Apache Kafka.

## Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA
- Apache Kafka
- PostgreSQL
- Docker
- Maven
- REST APIs

## Architecture

The application follows an event-driven microservices
architecture.

### Services

1. Order Service - Creates and publishes order events.
2. Inventory Service - Consumes order events and manages inventory.
3. Payment Service - Processes payment events.
4. Notification Service - Handles order notifications.

## Current Implementation

- Kafka running in Docker using KRaft mode.
- PostgreSQL running in Docker.
- Order Service producer implementation in progress.

## Getting Started

### Start infrastructure

```bash
docker compose up -d
```

### Start Order Service

```bash
cd order-service
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Kafka Topic

`order-created`

## Learning Objectives

- Event-driven architecture
- Kafka producers and consumers
- Consumer groups and partitions
- Asynchronous communication
- Retry and dead-letter topics
- Idempotency
- Transactional Outbox Pattern
