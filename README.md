# E-Commerce Microservices Application

A Spring Boot microservices platform for user authentication, order placement, payment processing, and notifications.

## Architecture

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
                             └────────┬─────────┘
                                      │
                             ┌────────▼──────────┐
                             │Notification Service│
                             │      :8084         │
                             └───────────────────┘

              All services register with Eureka (:8761)
```

## Services

| Service | Port | Description |
|---------|------|-------------|
| discovery-server | 8761 | Eureka service registry |
| api-gateway | 8080 | Single entry point for all APIs |
| auth-service | 8081 | User registration & login (JWT) |
| order-service | 8082 | Place and track orders |
| payment-service | 8083 | Process payments |
| notification-service | 8084 | Send order/payment notifications |

## Tech Stack

- Java 17
- Spring Boot 4.0.6
- Spring Cloud 2025.1.0 (Eureka, Gateway, OpenFeign)
- Spring Security + JWT
- MySQL (one persistent database per service, configured via MySQL Workbench)

## Prerequisites

- JDK 17+
- Maven 3.9+
- MySQL Server 8.x and MySQL Workbench

## Databases

Each service uses its own MySQL database. See **DATABASE_SETUP.txt** and run **`mysql/setup-databases.sql`** in Workbench.

| Service | Database |
|---------|----------|
| auth-service | `auth_db` |
| order-service | `order_db` |
| payment-service | `payment_db` |
| notification-service | `notification_db` |

Ensure MySQL Server is running before starting microservices.

## Build

```bash
mvn clean install -DskipTests
```

## Run (start in this order)

0. **MySQL** — create databases in Workbench (`mysql/setup-databases.sql`)

1. **Discovery Server**
   ```bash
   mvn -pl discovery-server spring-boot:run
   ```

2. **Auth Service**
   ```bash
   mvn -pl auth-service spring-boot:run
   ```

3. **Notification Service**
   ```bash
   mvn -pl notification-service spring-boot:run
   ```

4. **Payment Service**
   ```bash
   mvn -pl payment-service spring-boot:run
   ```

5. **Order Service**
   ```bash
   mvn -pl order-service spring-boot:run
   ```

6. **API Gateway**
   ```bash
   mvn -pl api-gateway spring-boot:run
   ```

Wait for all services to register in Eureka: http://localhost:8761

## API Examples (via Gateway at http://localhost:8080)

### 1. Register a user

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"john\",\"email\":\"john@example.com\",\"password\":\"password123\",\"fullName\":\"John Doe\"}"
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"john\",\"password\":\"password123\"}"
```

### 3. Place an order (use userId from registration response)

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d "{\"userId\":1,\"productName\":\"Laptop\",\"quantity\":1,\"unitPrice\":999.99,\"paymentMethod\":\"CARD\"}"
```

This triggers: **Order → Payment → Notification** automatically.

### 4. Get user orders

```bash
curl http://localhost:8080/api/orders/user/1
```

### 5. Get payment for an order

```bash
curl http://localhost:8080/api/payments/order/1
```

### 6. Get user notifications

```bash
curl http://localhost:8080/api/notifications/user/1
```

## Project Structure

```
E_Commerce_Application/
├── pom.xml                  # Parent POM
├── common-lib/              # Shared DTOs
├── discovery-server/        # Eureka server
├── api-gateway/             # Spring Cloud Gateway
├── auth-service/            # Registration & Login
├── order-service/           # Order management
├── payment-service/         # Payment processing
└── notification-service/    # Notifications
```

## IntelliJ IDEA

Import the root `pom.xml` as a Maven project. Each module has its own main class — run them as separate Spring Boot applications.
