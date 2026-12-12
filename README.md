# Event-Driven Order Processing System

A hands-on distributed order processing system built using **Java 17, Spring Boot, Apache Kafka, PostgreSQL, and Docker**. The project demonstrates event-driven microservices architecture, asynchronous communication, and reliable event processing patterns used in modern backend systems.

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot
- **Persistence:** Spring Data JPA, Hibernate
- **Database:** PostgreSQL 16
- **Messaging:** Apache Kafka 4.1.0
- **Infrastructure:** Docker, Docker Compose
- **Kafka UI:** Kafbat Kafka UI
- **Build Tool:** Maven
- **CI/CD:** GitHub Actions
- **Communication:** REST APIs, JSON events

## Architecture

The system follows an event-driven microservices architecture in which services communicate asynchronously through Apache Kafka.

### Planned Services

1. **Order Service** – Accepts customer orders, persists order information, and publishes order-created events.
2. **Inventory Service** – Consumes order events and manages product inventory.
3. **Payment Service** – Handles payment processing.
4. **Notification Service** – Sends order-related notifications.

### Current Architecture Flow

```text
              Client
                |
                | REST API
                v
          Order Service
           (Spring Boot)
                |
          ---------------
          |             |
          v             v
      PostgreSQL    Kafka Producer
      (Orders)          |
                        v
                  Apache Kafka
                   (KRaft Mode)
                        |
                        v
                 order-created
                    Topic
```

## Implemented Features

### 1. Order Service

- Developed a Spring Boot REST API to create customer orders.
- Implemented order persistence using Spring Data JPA and PostgreSQL.
- Configured automatic table creation using Hibernate.
- Implemented Kafka producer integration to publish order-created events.
- Configured JSON serialization for Kafka messages.
- Used Java `Instant` for event timestamps with Jackson Java Time support.

### 2. Apache Kafka Infrastructure

- Configured Apache Kafka 4.1.0 using KRaft mode (without ZooKeeper).
- Configured separate internal and external Kafka listeners.
- Enabled communication between local Spring Boot applications and Docker containers.
- Created the `order-created` topic with:
  - 3 partitions
  - Replication factor: 1
- Configured Kafka broker data persistence using Docker storage.

### 3. PostgreSQL

- Configured PostgreSQL 16 using Docker Compose.
- Created the `orderdb` database.
- Integrated PostgreSQL with Spring Boot using Spring Data JPA.
- Enabled persistent database storage through Docker named volumes.

### 4. Kafka UI

- Integrated Kafbat Kafka UI for Kafka cluster monitoring.
- Configured broker connectivity through the Docker network.
- Used the UI to inspect topics, partitions, brokers, and published messages.

Access Kafka UI:

`http://localhost:8085`

### 5. Docker Infrastructure

- Containerized Kafka and PostgreSQL infrastructure.
- Used Docker Compose to manage application dependencies.
- Configured Docker networking for inter-container communication.
- Configured persistent storage for Kafka and PostgreSQL data.

### 6. Continuous Integration

- Configured GitHub Actions for automated builds.
- Integrated Java 17 and Maven into the CI workflow.
- Configured PostgreSQL as a CI service dependency.
- Executes Maven verification during pushes and pull requests to the main branch.

## Getting Started

### Prerequisites

- Java 17
- Docker Desktop
- Git

### 1. Clone the Repository

```bash
git clone <repository-url>
cd event-driven-order-processing-system
```

### 2. Start Infrastructure

```bash
docker compose up -d
```

Verify running containers:

```bash
docker ps
```

### 3. Start Order Service

Navigate to the Order Service directory:

**Windows PowerShell:**

```powershell
cd order-service
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
cd order-service
./mvnw spring-boot:run
```

The Order Service runs on:

`http://localhost:8081`

## API Endpoint

### Create Order

**POST** `/api/orders`

```http
http://localhost:8081/api/orders
```

Sample request:

```json
{
  "customerId": 101,
  "productId": 501,
  "quantity": 2,
  "amount": 1499.00
}
```

The Order Service persists the order in PostgreSQL and publishes an order-created event to Kafka.

## Kafka Configuration

**Topic:** `order-created`

| Configuration | Value |
|---|---|
| Broker | Apache Kafka 4.1.0 |
| Mode | KRaft |
| Partitions | 3 |
| Replication Factor | 1 |
| Message Format | JSON |
| Bootstrap Server (local app) | localhost:9092 |
| Bootstrap Server (Docker network) | order-kafka:9092 |

### Consume Kafka Events

Run the following command to consume messages from the beginning:

```powershell
docker exec -it order-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic order-created --from-beginning
```

## Learning Objectives

- Event-driven microservices architecture
- Apache Kafka producers and consumers
- Kafka partitions and consumer groups
- Asynchronous service communication
- JSON event serialization
- Database persistence and Docker volumes
- Kafka broker configuration and KRaft
- Reliable event delivery
- Retry mechanisms and Dead Letter Topics
- Idempotent message processing
- Transactional Outbox Pattern
- Distributed system reliability and observability

## Upcoming Implementation

- [ ] Inventory Service with Kafka consumer
- [ ] Payment Service integration
- [ ] Notification Service
- [ ] Consumer groups and offset management
- [ ] Idempotent event processing
- [ ] Retry mechanism and Dead Letter Topics
- [ ] Transactional Outbox Pattern
- [ ] Integration testing with Testcontainers
- [ ] Distributed tracing and centralized logging

---

**Project Focus:** Building reliable, scalable, and fault-tolerant backend systems using Java, Spring Boot, Apache Kafka, and distributed system design principles.