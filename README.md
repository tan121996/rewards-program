# Customer Rewards Program

A Spring Boot REST API that calculates reward points earned by customers
based on their purchase transactions over a configurable rolling month window.

---

## Points Calculation Rules

| Transaction Amount | Points Earned |
|--------------------|---------------|
| ≤ $50              | 0 points      |
| $51 – $100         | 1 point per dollar above $50 |
| > $100             | 2 points per dollar above $100, **plus** 1 point per dollar in the $50–$100 band |

**Example:** a $120 purchase = 2 × $20 + 1 × $50 = **90 points**

- Only whole dollars count (cents are truncated).
- Points are computed per transaction and then summed per calendar month.

---

## Features

- Two REST endpoints: single customer and all customers
- Configurable calculation window (number of months read from `application.properties`)
- H2 in-memory database seeded via SQL scripts (no hardcoded data in Java code)
- Custom exception handling with structured error responses
- Swagger UI for API exploration
- Full test suite: unit tests + integration tests covering positive, negative and edge cases

---

## Project Structure

```
rewards-program/
├── src/
│   ├── main/
│   │   ├── java/com/retailer/rewards/
│   │   │   ├── RewardsProgramApplication.java      # Spring Boot entry point
│   │   │   ├── config/
│   │   │   │   └── OpenApiConfig.java              # Swagger / OpenAPI setup
│   │   │   ├── controller/
│   │   │   │   └── RewardsController.java          # REST endpoints
│   │   │   ├── dto/
│   │   │   │   ├── CustomerRewardDTO.java           # Response: full reward summary
│   │   │   │   ├── MonthlyRewardDTO.java            # Response: per-month points
│   │   │   │   └── ErrorResponseDTO.java            # Response: structured error body
│   │   │   ├── entity/
│   │   │   │   ├── Customer.java                    # JPA entity: customer
│   │   │   │   └── Transaction.java                 # JPA entity: purchase transaction
│   │   │   ├── exception/
│   │   │   │   ├── CustomerNotFoundException.java   # Thrown when customer not found (→ 404)
│   │   │   │   ├── InvalidRequestException.java     # Thrown on bad input (→ 400)
│   │   │   │   └── GlobalExceptionHandler.java      # @RestControllerAdvice for all errors
│   │   │   ├── repository/
│   │   │   │   ├── CustomerRepository.java          # Spring Data JPA: customers
│   │   │   │   └── TransactionRepository.java       # Spring Data JPA: transactions
│   │   │   ├── service/
│   │   │   │   ├── RewardsService.java              # Service interface
│   │   │   │   └── RewardsServiceImpl.java          # Points calculation logic
│   │   │   └── util/
│   │   │       └── RewardsCalculator.java           # Pure calculation utility
│   │   └── resources/
│   │       ├── application.properties               # App config (months window, H2, etc.)
│   │       ├── schema.sql                           # DDL: creates tables on startup
│   │       └── data.sql                             # DML: seeds test data (dates are relative)
│   └── test/
│       └── java/com/retailer/rewards/
│           ├── util/
│           │   └── RewardsCalculatorTest.java       # Unit: calculation rules & edge cases
│           ├── service/
│           │   └── RewardsServiceImplTest.java      # Unit: service logic (mocked repos)
│           ├── controller/
│           │   └── RewardsControllerTest.java       # Unit: HTTP layer (MockMvc)
│           └── integration/
│               └── RewardsIntegrationTest.java      # Integration: full stack with H2
├── pom.xml
└── README.md
```

---

## Configuration

`src/main/resources/application.properties`:

```properties
# Number of months in the rewards window (current month + N-1 preceding months)
rewards.calculation.months=3
```

Change this value to any positive integer to dynamically adjust the calculation period.
For example, setting it to `4` returns the current month plus the three preceding months.

---

## API Endpoints

### Get rewards for a specific customer

```
GET /api/rewards/{customerId}
```

**Example:** `GET http://localhost:8080/api/rewards/101`

**Response 200:**
```json
{
  "customerId": 101,
  "customerName": "Alice Johnson",
  "monthlyRewards": [
    { "month": "APRIL", "year": 2026, "points": 90 },
    { "month": "MAY",   "year": 2026, "points": 30 },
    { "month": "JUNE",  "year": 2026, "points": 320 }
  ],
  "totalPoints": 440
}
```

**Response 404:**
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Customer with ID 101 not found.",
  "path": "/api/rewards/101",
  "timestamp": "2026-06-10T12:00:00"
}
```

---

### Get rewards for all customers

```
GET /api/rewards/allCustomers
```

**Example:** `GET http://localhost:8080/api/rewards/allCustomers`

Returns an array of the same structure as above, one entry per customer.

---

## HTTP Status Codes

| Situation                              | Status |
|----------------------------------------|--------|
| Successful calculation                 | 200 OK |
| Customer ID not found                  | 404 Not Found |
| Invalid customer ID (non-numeric, ≤ 0) | 400 Bad Request |
| Unexpected server error                | 500 Internal Server Error |

---

## Seed Data

Inserted via `data.sql` using `CURRENT_DATE`-relative dates so the data always falls
within the active calculation window.

| Customer ID | Name             | Transactions (amount)          | Expected Total |
|-------------|------------------|-------------------------------|---------------|
| 101         | Alice Johnson    | $120, $30, $75, $55, $200, $110 | 440 pts       |
| 102         | Bob Smith        | $60, $110, $90, $180           | 330 pts       |
| 103         | Carol Williams   | $45, $95, $150, $70            | 215 pts       |
| 104         | David Brown      | $300 (current month only)      | 450 pts       |

---

## Prerequisites

- Java 17+
- Maven 3.6+

---

## Build and Run

```bash
# Clone and enter project directory
cd rewards-program

# Build (skipping tests)
mvn clean package -DskipTests

# Run
mvn spring-boot:run

# Or run the JAR directly
java -jar target/rewards-program-1.0.0.jar
```

---

## Run Tests

```bash
# All tests (unit + integration)
mvn test

# Specific test class
mvn test -Dtest=RewardsCalculatorTest
mvn test -Dtest=RewardsServiceImplTest
mvn test -Dtest=RewardsControllerTest
mvn test -Dtest=RewardsIntegrationTest
```

---

## Useful URLs (after startup)

| Resource            | URL                                          |
|---------------------|----------------------------------------------|
| Single customer     | http://localhost:8080/api/rewards/101        |
| All customers       | http://localhost:8080/api/rewards/allCustomers |
| Swagger UI          | http://localhost:8080/swagger-ui.html        |
| OpenAPI JSON        | http://localhost:8080/api-docs               |
| H2 Console          | http://localhost:8080/h2-console             |

**H2 Console settings:**
- JDBC URL: `jdbc:h2:mem:rewardsdb`
- Username: `sa`
- Password: *(leave blank)*

---

## Test Coverage Summary

| Layer       | Test Class                    | Scenarios Covered                                        |
|-------------|-------------------------------|----------------------------------------------------------|
| Utility     | `RewardsCalculatorTest`       | Zero, negative, boundary ($50, $100), decimals, batch   |
| Service     | `RewardsServiceImplTest`      | Happy path, no transactions, partial months, exceptions |
| Controller  | `RewardsControllerTest`       | 200, 404, 400 (non-numeric, invalid ID), empty list     |
| Integration | `RewardsIntegrationTest`      | Full stack with H2, all 4 seed customers, error flows   |
