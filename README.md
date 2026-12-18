# Transaction & Payment Ledger Microservice

A backend microservice built with **Java 17**, **Spring Boot 3**, **PostgreSQL**, **JUnit 5**, and **Docker** for atomic account transfers, idempotent payment processing, and ledger history queries.

## Features
- **Idempotent Payment Processing:** Prevents duplicate charges on retries using unique `idempotencyKey` constraints.
- **ACID Transactional Integrity & Optimistic Locking:** Ensures atomic balance updates with `@Transactional` and JPA `@Version`.
- **Input Validation & Global Exception Handling:** Standardized JSON error responses via `@RestControllerAdvice`.
- **Unit Testing & Containerization:** Automated JUnit 5 + Mockito service tests and multi-stage Docker + Docker Compose setup.

## Quick Start

### Run with Docker Compose
```bash
docker compose up --build
```

### Run Unit Tests
```bash
mvn test
```

## API Endpoints
- `POST /api/v1/ledger/accounts?accountNumber=ACC-101&initialBalance=500.00` — Create an account
- `POST /api/v1/ledger/payments` — Execute an idempotent transfer
- `GET /api/v1/ledger/transactions/{accountNumber}` — Retrieve account transaction history
