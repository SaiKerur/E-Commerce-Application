# E-Commerce Microservices — End-to-End Architecture

This document describes how the **E_Commerce_Application** microservices platform is structured, how requests flow between services, and what happens at each step during a typical user journey.

**Related docs:** [README.md](README.md) · [STARTUP_AND_API_GUIDE.txt](STARTUP_AND_API_GUIDE.txt) · [DATABASE_SETUP.txt](DATABASE_SETUP.txt)

---

## Table of Contents

1. [High-Level Overview](#high-level-overview)
2. [Architecture Diagram](#architecture-diagram)
3. [Services](#services)
4. [Infrastructure](#infrastructure)
5. [Communication Patterns](#communication-patterns)
6. [End-to-End Sequence Flows](#end-to-end-sequence-flows)
7. [Complete User Journey](#complete-user-journey)
8. [API Reference](#api-reference)
9. [Data Model](#data-model)
10. [Startup & Dependencies](#startup--dependencies)
11. [Security Model](#security-model)

---

## High-Level Overview

This is a **Spring Boot microservices** e-commerce platform with six runnable services plus a shared library:

| Principle | Implementation |
|-----------|----------------|
| Single entry point | API Gateway on port `8080` |
| Service discovery | Netflix Eureka on port `8761` |
| Data isolation | One MySQL database per service |
| Inter-service calls | OpenFeign (synchronous HTTP) |
| Shared contracts | `common-lib` DTOs only |

External clients never call backend services directly in normal use. They send HTTP requests to the gateway, which routes to the correct service via Eureka.

The most important orchestrated flow is **placing an order**: one `POST /api/orders` request automatically triggers **payment processing** and a **notification**, chained across three services without the client making additional calls.

---

## Architecture Diagram

```mermaid
flowchart TB
    Client["External Client<br/>(Postman / curl)"]

    subgraph entry["Entry Layer"]
        GW["API Gateway<br/>:8080"]
    end

    subgraph discovery["Service Discovery"]
        Eureka["Discovery Server<br/>Eureka :8761"]
    end

    subgraph services["Business Services"]
        Auth["Auth Service<br/>:8081"]
        Order["Order Service<br/>:8082"]
        Payment["Payment Service<br/>:8083"]
        Notify["Notification Service<br/>:8084"]
    end

    subgraph databases["MySQL Databases"]
        AuthDB[("auth_db")]
        OrderDB[("order_db")]
        PaymentDB[("payment_db")]
        NotifyDB[("notification_db")]
    end

    Client -->|HTTP| GW
    GW --> Auth
    GW --> Order
    GW --> Payment
    GW --> Notify

    Order -->|Feign POST /api/payments/process| Payment
    Payment -->|Feign POST /api/notifications/send| Notify

    Auth --> AuthDB
    Order --> OrderDB
    Payment --> PaymentDB
    Notify --> NotifyDB

    Auth -.->|register| Eureka
    Order -.->|register| Eureka
    Payment -.->|register| Eureka
    Notify -.->|register| Eureka
    GW -.->|register| Eureka
```

### ASCII Overview

```
                    ┌─────────────────┐
                    │   API Gateway   │  :8080
                    └────────┬────────┘
                             │
              ┌──────────────┼──────────────┐
              │              │              │
     ┌────────▼────┐  ┌──────▼─────┐  ┌─────▼──────────┐
     │ Auth Service│  │Order Service│  │Payment Service │
     │    :8081    │  │   :8082     │  │    :8083       │
     └─────────────┘  └──────┬──────┘  └───────┬────────┘
                             │                  │
                             │ Feign            │ Feign
                             └────────┬─────────┘
                                      │
                             ┌────────▼──────────┐
                             │Notification Service│
                             │      :8084         │
                             └───────────────────┘

              All services register with Eureka (:8761)
```

---

## Services

| Service | Port | Eureka Name | Database | Responsibility |
|---------|------|-------------|----------|----------------|
| `discovery-server` | 8761 | discovery-server | — | Service registry |
| `api-gateway` | 8080 | api-gateway | — | Route external traffic |
| `auth-service` | 8081 | auth-service | `auth_db` | Registration, login, JWT |
| `order-service` | 8082 | order-service | `order_db` | Create and query orders |
| `payment-service` | 8083 | payment-service | `payment_db` | Process and query payments |
| `notification-service` | 8084 | notification-service | `notification_db` | Send and query notifications |
| `common-lib` | — | — | — | Shared DTOs (Maven library) |

---

## Infrastructure

### Eureka Discovery Server

- All microservices register on startup at `http://localhost:8761/eureka/`.
- The API Gateway and Feign clients resolve service names (e.g. `payment-service`) to live instances.
- Dashboard: [http://localhost:8761](http://localhost:8761)

### API Gateway Routes

Defined in `api-gateway/src/main/resources/application.properties`:

| Gateway Path | Target Service |
|--------------|----------------|
| `/api/auth/**` | `lb://auth-service` |
| `/api/orders/**` | `lb://order-service` |
| `/api/payments/**` | `lb://payment-service` |
| `/api/notifications/**` | `lb://notification-service` |

The `lb://` prefix means **load-balanced lookup via Eureka**.

### Common Library

The `common-lib` module provides shared data transfer objects used across services:

- `ApiResponse<T>` — standard wrapper for all API responses
- `PaymentRequest` / `PaymentResponse`
- `NotificationRequest` / `NotificationResponse`

It does **not** share business logic, entities, or repositories.

---

## Communication Patterns

### 1. External: Client → Gateway → Service

Synchronous HTTP REST. Example:

```
POST http://localhost:8080/api/orders
  → Gateway matches /api/orders/**
  → Resolves order-service via Eureka
  → Forwards to order-service:8082/api/orders
```

### 2. Internal: Service → Service (OpenFeign)

| Feign Client | Location | Calls |
|--------------|----------|-------|
| `PaymentClient` | order-service | `POST /api/payments/process` on payment-service |
| `NotificationClient` | payment-service | `POST /api/notifications/send` on notification-service |

Feign calls go **directly service-to-service** (they bypass the API Gateway) but use the same REST endpoints exposed by controllers.

### 3. What Is Not Used

- No message broker (Kafka, RabbitMQ) — all flows are synchronous HTTP
- No shared database tables across services
- No calls from `auth-service` to other services
- JWT is not propagated to order/payment/notification services today

---

## End-to-End Sequence Flows

### Flow A — User Registration

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant A as Auth Service
    participant DB as auth_db

    C->>G: POST /api/auth/register
    G->>A: Forward request
    A->>A: Validate uniqueness, hash password
    A->>DB: INSERT user
    A->>A: Generate JWT
    A-->>G: AuthResponse (token, userId)
    G-->>C: 200 OK
```

**Steps:**

1. Client sends registration payload (`username`, `email`, `password`, `fullName`).
2. Gateway routes to `auth-service`.
3. `AuthService` checks username/email uniqueness, encodes password with BCrypt, saves user.
4. `JwtService` generates a JWT token.
5. Client receives `userId` and `token` — **save `userId` for placing orders**.

No other microservices are involved.

---

### Flow B — User Login

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant A as Auth Service
    participant DB as auth_db

    C->>G: POST /api/auth/login
    G->>A: Forward request
    A->>A: Authenticate via Spring Security
    A->>DB: Load user
    A->>A: Generate JWT
    A-->>G: AuthResponse
    G-->>C: 200 OK
```

JWT expires after 24 hours (`jwt.expiration-ms=86400000`).

---

### Flow C — Place Order (Main Orchestrated Flow)

This is the core cross-service workflow. **One client request triggers three services in sequence.**

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant O as Order Service
    participant OD as order_db
    participant P as Payment Service
    participant PD as payment_db
    participant N as Notification Service
    participant ND as notification_db

    C->>G: POST /api/orders
    G->>O: Forward request
    O->>O: Calculate totalAmount
    O->>OD: Save order (PENDING_PAYMENT)
    O->>P: Feign POST /api/payments/process
    P->>PD: Save payment (SUCCESS)
    P->>N: Feign POST /api/notifications/send
    N->>ND: Save notification (PAYMENT_SUCCESS)
    N-->>P: NotificationResponse
    P-->>O: PaymentResponse
    O->>OD: Update order (CONFIRMED)
    O-->>G: OrderResponse
    G-->>C: 200 OK
```

**Detailed step-by-step:**

| Step | Component | Action |
|------|-----------|--------|
| 1 | Client | `POST /api/orders` with `userId`, `productName`, `quantity`, `unitPrice`, `paymentMethod` |
| 2 | API Gateway | Route to order-service |
| 3 | OrderService | Calculate `totalAmount = unitPrice × quantity` |
| 4 | OrderService | Save order with status `PENDING_PAYMENT` |
| 5 | PaymentClient (Feign) | Call payment-service |
| 6 | PaymentService | Generate `TXN-XXXXXXXX`, save payment with status `SUCCESS` |
| 7 | NotificationClient (Feign) | Call notification-service |
| 8 | NotificationService | Save notification (`PAYMENT_SUCCESS`, channel `EMAIL`, status `SENT`) |
| 9 | PaymentService | Return `PaymentResponse` to order-service |
| 10 | OrderService | Update order to `CONFIRMED`, set `paymentTransactionId` |
| 11 | Client | Receives confirmed order |

**Key code references:**

- Order orchestration: `order-service/.../OrderService.java` — saves order, calls `PaymentClient`, updates status
- Payment + notification: `payment-service/.../PaymentService.java` — processes payment, calls `NotificationClient`
- Feign clients: `PaymentClient.java`, `NotificationClient.java`

---

### Flow D — Payment Failure

If payment processing fails:

1. `OrderService` receives an unsuccessful `ApiResponse` from `PaymentClient`.
2. Order status is updated to `PAYMENT_FAILED` in `order_db`.
3. `OrderException` is thrown with message `"Payment processing failed"`.
4. Client receives an error; **no notification is sent**.

---

### Flows E–G — Read-Only Queries

These flows stay within a single service — no Feign calls.

| Flow | Endpoint | Service | Database |
|------|----------|---------|----------|
| Query orders | `GET /api/orders/user/{userId}` | order-service | `order_db` |
| Query payment | `GET /api/payments/order/{orderId}` | payment-service | `payment_db` |
| Query notifications | `GET /api/notifications/user/{userId}` | notification-service | `notification_db` |

---

## Complete User Journey

Recommended API sequence for a full end-to-end test via the gateway (`http://localhost:8080`):

### Phase 1 — Identity

```http
POST /api/auth/register
POST /api/auth/login        # optional if already registered
```

Save `userId` and JWT from the response.

### Phase 2 — Transaction (one request, three services)

```http
POST /api/orders
```

Request body example:

```json
{
  "userId": 1,
  "productName": "Laptop",
  "quantity": 1,
  "unitPrice": 999.99,
  "paymentMethod": "CARD"
}
```

This single call automatically runs: **Order → Payment → Notification**.

### Phase 3 — Verification

```http
GET /api/orders/user/{userId}
GET /api/payments/order/{orderId}
GET /api/notifications/user/{userId}
```

**Expected results after placing an order:**

| Entity | Expected State |
|--------|----------------|
| Order | `status=CONFIRMED`, `paymentTransactionId` populated |
| Payment | `status=SUCCESS`, `transactionId` like `TXN-XXXXXXXX` |
| Notification | `type=PAYMENT_SUCCESS`, `channel=EMAIL`, `status=SENT` |

---

## API Reference

All paths are relative to `http://localhost:8080`.

### Auth Service — `/api/auth`

| Method | Path | Access | Description |
|--------|------|--------|-------------|
| POST | `/register` | Public | Create a new user |
| POST | `/login` | Public | Authenticate and receive JWT |
| GET | `/users/{id}` | JWT required | Get user profile |

### Order Service — `/api/orders`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/` | Create order (triggers payment chain) |
| GET | `/{id}` | Get order by ID |
| GET | `/user/{userId}` | List orders for a user |

### Payment Service — `/api/payments`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/process` | Process payment (internal — called by order-service) |
| GET | `/order/{orderId}` | Get payment for an order |

### Notification Service — `/api/notifications`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/send` | Send notification (internal — called by payment-service) |
| GET | `/user/{userId}` | List notifications for a user |

---

## Data Model

Each service owns its schema in a dedicated MySQL database.

### `auth_db.users`

| Column | Notes |
|--------|-------|
| id | Primary key |
| username | Unique |
| email | Unique |
| password | BCrypt hashed |
| fullName | |
| createdAt | |

### `order_db.orders`

| Column | Notes |
|--------|-------|
| id | Primary key |
| userId | Reference to auth user (not FK) |
| productName, quantity, totalAmount | |
| status | `PENDING_PAYMENT`, `CONFIRMED`, `PAYMENT_FAILED` |
| paymentTransactionId | Set after successful payment |
| createdAt | |

### `payment_db.payments`

| Column | Notes |
|--------|-------|
| id | Primary key |
| orderId, userId | |
| amount, paymentMethod | |
| status | `SUCCESS` (simulated) |
| transactionId | Unique, e.g. `TXN-A1B2C3D4` |
| paidAt | |

### `notification_db.notifications`

| Column | Notes |
|--------|-------|
| id | Primary key |
| userId, orderId | |
| type | e.g. `PAYMENT_SUCCESS` |
| message | |
| channel | e.g. `EMAIL` (logged, not sent to real provider) |
| status | `SENT` |
| sentAt | |

---

## Startup & Dependencies

### Startup Order

| Step | Service | Why |
|------|---------|-----|
| 0 | MySQL | Databases must exist |
| 1 | discovery-server | Eureka must be up first |
| 2 | auth-service | Registers with Eureka |
| 3 | notification-service | Called by payment-service |
| 4 | payment-service | Called by order-service |
| 5 | order-service | Depends on payment being available |
| 6 | api-gateway | Start last when all backends are registered |

Verify at [http://localhost:8761](http://localhost:8761) that all services show **UP**.

### Service Dependency Matrix

| Service | Runtime Dependencies |
|---------|---------------------|
| discovery-server | None |
| auth-service | Eureka, MySQL (`auth_db`) |
| notification-service | Eureka, MySQL (`notification_db`) |
| payment-service | Eureka, MySQL (`payment_db`), notification-service |
| order-service | Eureka, MySQL (`order_db`), payment-service |
| api-gateway | Eureka, all backend services |

### Call Graph

```
api-gateway        → auth, order, payment, notification (routing)
order-service      → payment-service
payment-service    → notification-service
auth-service       → (none)
notification-service → (none)
```

---

## Security Model

| Service | Security |
|---------|----------|
| auth-service | `/register` and `/login` are public; other routes require JWT |
| order, payment, notification | No Spring Security — endpoints are open |
| JWT propagation | Not implemented to downstream services |
| userId in orders | Passed by client (trust-based, not validated against auth-service) |

---

## Technology Stack

- **Java 17**
- **Spring Boot 4.0.6**
- **Spring Cloud 2025.1.0** — Eureka, Gateway, OpenFeign
- **Spring Security + JWT** (auth-service)
- **Spring Data JPA + Hibernate**
- **MySQL 8.x**
- **Maven** multi-module project

---

## Project Structure

```
E_Commerce_Application/
├── pom.xml                     # Parent POM
├── common-lib/                 # Shared DTOs
├── discovery-server/           # Eureka server
├── api-gateway/                # Spring Cloud Gateway
├── auth-service/               # Registration & login
├── order-service/              # Orders + PaymentClient (Feign)
├── payment-service/            # Payments + NotificationClient (Feign)
├── notification-service/       # Notifications
├── mysql/setup-databases.sql   # Database setup
└── postman/                    # Postman collection
```

---

## Quick Reference URLs

| Resource | URL |
|----------|-----|
| Eureka Dashboard | http://localhost:8761 |
| API Gateway | http://localhost:8080 |
| Auth (direct) | http://localhost:8081/api/auth/... |
| Orders (direct) | http://localhost:8082/api/orders/... |
| Payments (direct) | http://localhost:8083/api/payments/... |
| Notifications (direct) | http://localhost:8084/api/notifications/... |

For normal testing, always use the **gateway** on port `8080`.
