# FinTrack

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.4-blue)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-ready-2496ED)](https://www.docker.com/)
[![Tests](https://img.shields.io/badge/tests-JUnit%205%20%2B%20Mockito-25A162)](#testing)

**A secure, multi-user personal finance REST API** built with Java and Spring Boot. FinTrack models real backend concerns: authentication, per-user data isolation, atomic money movement, optimistic concurrency control, idempotent retries, budget alerts, and scheduled jobs.

> **Scope:** intentionally backend-focused — built to demonstrate depth in backend engineering, not to be a full banking platform.

---

## Table of contents

- [What it does](#what-it-does)
- [Tech stack](#tech-stack)
- [Quick start](#quick-start-docker)
- [Architecture](#architecture)
- [Design notes](#design-notes)
- [API overview](#api-overview)
- [Error handling](#error-handling)
- [Testing](#testing)
- [Deployment](#deployment)
- [Project boundaries](#project-boundaries)
- [License](#license)

---

## What it does

- JWT authentication with BCrypt password hashing and role-aware Spring Security
- Multi-user data isolation — every query is scoped to the authenticated user
- Account management, income/expense ledger (`BigDecimal` precision)
- Atomic transfers between accounts with paired debit/credit ledger entries
- Idempotent transfers via an optional client idempotency key
- Optimistic locking on account balances (`409 Conflict` on concurrent updates)
- Filterable, paginated transaction search
- Category budgets with utilization tracking and threshold notifications
- Recurring income/expense jobs with missed-run and month-end handling
- Dashboard and analytics (summaries, monthly trends, category spend, top expenses)
- Centralized validation and structured API error responses
- OpenAPI/Swagger UI documentation
- Dockerized multi-stage build + Docker Compose with MySQL
- Unit tests for core transaction/transfer business rules

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4 / Spring MVC |
| Security | Spring Security + JWT (stateless) + BCrypt |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL 8.4 |
| Validation | Jakarta Bean Validation |
| Docs | OpenAPI / Swagger UI |
| Testing | JUnit 5 + Mockito |
| Build / Deploy | Maven, Docker, Docker Compose |

---

## Quick start (Docker)

```bash
git clone <your-repo-url>
cd fintrack

cp .env.example .env
# edit .env: set DB_PASSWORD and a JWT_SECRET (32+ random chars)

docker build -t fintrack-backend .
docker compose up -d
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

**Without Docker**, set these environment variables and run `./mvnw spring-boot:run`:
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION`, `DDL_AUTO`, `BUDGET_CHECK_CRON`

---

## Architecture

```text
HTTP Client
    |
    v
Spring Security  →  JWT Authentication Filter  →  Authenticated User
    |
    v
REST Controllers  (request validation)
    |
    v
Services  (business rules, @Transactional boundaries)
    |
    v
Spring Data JPA Repositories
    |
    v
MySQL
```

**Package layout:**

```text
src/main/java/com/fintrack/
├── config/        # Security, OpenAPI config
├── controller/    # REST controllers
├── dto/           # Request/response models
├── entity/        # JPA entities + enums
├── exception/     # Centralized error handling
├── repository/    # Spring Data JPA repositories
├── security/      # JWT filter, JWT service
└── service/       # Business logic, schedulers
```

**Domain model:**

```text
User
 ├── Account ──── Transaction
 ├── Category ──── Transaction
 │         └────── Budget
 ├── RecurringTransaction
 └── Notification
```

---

## Design notes

- **Money uses `BigDecimal`**, backed by `DECIMAL(15,2)` columns — no floating-point rounding errors.
- **Ownership is enforced at the query layer** (`findByIdAndUserId`, not `findById`), so no code path can return another user's data.
- **Transfers are atomic**: validate accounts → check balance → debit → credit → write debit/credit ledger entries sharing a `transferReference`, all inside one `@Transactional` block.
- **Transfers are retry-safe**: an `Idempotency-Key` header lets a retried request return the original transfer instead of moving money twice.
- **Balances use optimistic locking** (`@Version`) — a losing concurrent update gets `409 Conflict` instead of silently overwriting the balance.
- **Budgets are checked on write and by a daily scheduler** (`BUDGET_CHECK_CRON`), so a threshold notification doesn't depend on one code path.

---

## API overview

### Auth & Profile
```http
POST /api/auth/register
POST /api/auth/login
GET  /api/users/profile
```

### Accounts
```http
POST   /api/accounts
GET    /api/accounts
GET    /api/accounts/{id}
PUT    /api/accounts/{id}
DELETE /api/accounts/{id}
```

### Transactions & Transfers
```http
POST /api/transactions
GET  /api/transactions?type=EXPENSE&categoryId=2&page=0&size=10&sortBy=amount&direction=desc
POST /api/transactions/transfer
```

### Categories & Budgets
```http
POST /api/categories
GET  /api/categories
POST /api/budgets
GET  /api/budgets
```

### Recurring Transactions & Notifications
```http
POST   /api/recurring-transactions      # DAILY | WEEKLY | MONTHLY | YEARLY
GET    /api/recurring-transactions
DELETE /api/recurring-transactions/{id}
GET    /api/notifications
PUT    /api/notifications/{id}/read
```

### Dashboard, Analytics & Health
```http
GET /api/dashboard/summary
GET /api/dashboard/monthly
GET /api/dashboard/expenses-by-category
GET /api/analytics/summary
GET /api/analytics/monthly
GET /api/analytics/categories
GET /api/analytics/top-expenses
GET /api/health
```

Full interactive docs at `/swagger-ui/index.html` once running.

---

## Error handling

```json
{
  "status": 409,
  "error": "Insufficient Balance",
  "message": "Insufficient balance",
  "path": "/api/transactions",
  "timestamp": "2026-09-18T23:00:00"
}
```

`400` invalid input · `401` unauthenticated · `404` not found · `409` conflict · `500` unexpected

---

## Testing

```bash
./mvnw test
```

Covers: expense/income balance updates, insufficient-balance rejection, category type mismatch, transfer ledger correctness, idempotency on retry, same-account and unknown-user rejection.

---

## Deployment

Multi-stage Docker build (Maven+JDK build stage → slim non-root JRE runtime). Docker Compose runs the API alongside MySQL 8.4 with a persistent volume and a healthcheck gate.

---

## Project boundaries

Not implemented, by design: real payment/bank integrations, investment trading, credit scoring, production banking compliance, microservices/Kafka, or a large frontend.

---

## License

Add a license (e.g. MIT) if this repository will be public.