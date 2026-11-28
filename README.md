# SpendWise — Corporate Financial Expense Analytics & Budget Reconciliation System

**Course:** 24SDCS03R — SOA Programming and Microservices  
**Problem Statement ID:** PS033 — Corporate Financial Expense Analytics & Budget Reconciliation System  

SpendWise is an enterprise-grade financial management platform built with **Spring Boot 3.x Microservices**, **Spring Cloud (Eureka, Gateway, OpenFeign, LoadBalancer)**, and a **React + TypeScript Frontend**.

---

## 1. System Architecture

```mermaid
flowchart TD
    Frontend["React + TypeScript Frontend (Port 5173)"] -->|All Requests| Gateway["API Gateway (Port 8080)"]
    
    Eureka["Eureka Server (Port 8761)"] <--> Gateway
    Eureka <--> Auth["Auth Service (Port 8081)"]
    Eureka <--> Expense1["Expense Service Inst 1 (Port 8082)"]
    Eureka <--> Expense2["Expense Service Inst 2 (Port 8092)"]
    Eureka <--> Category["Category Service (Port 8083)"]
    Eureka <--> Report["Report Service (Port 8084)"]
    
    Gateway -->|/api/auth/**| Auth
    Gateway -->|/api/expenses/**| Expense1
    Gateway -->|/api/expenses/**| Expense2
    Gateway -->|/api/categories/** & /api/budgets/**| Category
    Gateway -->|/api/reports/**| Report
    
    Expense1 -->|OpenFeign| Category
    Expense2 -->|OpenFeign| Category
    Report -->|OpenFeign| Expense1
    Report -->|OpenFeign| Category

    Auth --> AuthDB[("spendwise_auth (PostgreSQL)")]
    Expense1 --> ExpenseDB[("spendwise_expense (PostgreSQL)")]
    Expense2 --> ExpenseDB
    Category --> CategoryDB[("spendwise_category (PostgreSQL)")]
```

---

## 2. Ports & Health Checks

| Service | Port | Health Check Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **React Frontend** | `5173` | N/A | Corporate Financial UI |
| **API Gateway** | `8080` | `http://localhost:8080/actuator/health` | Public API entry point & JWT validation |
| **Auth Service** | `8081` internally | Docker-internal only | Authentication & User details |
| **Expense Service (Inst 1)**| `8082` internally | Docker-internal only | Expenses CRUD & Filtering |
| **Expense Service (Inst 2)**| `8092` internally | Docker-internal only | Load-balanced instance |
| **Category Service**| `8083` internally | Docker-internal only | Categories & Budgets |
| **Report Service** | `8084` internally | Docker-internal only | Aggregation & Analytics |
| **Eureka Server** | `8761` | `http://localhost:8761/actuator/health` | Service discovery dashboard |

Business-service ports are intentionally not published to the host. Requests should go through the Gateway so clients cannot bypass JWT validation and identity-header sanitization.

---

## 3. Key Architecture & Security Features

- **Database-per-Service Isolation**: Independent schemas (`spendwise_auth`, `spendwise_expense`, `spendwise_category`).
- **Header Sanitization & Gateway Security**: The Gateway strips client-supplied identity headers and injects identity headers only from validated JWT claims. Backend service ports are not published by Docker Compose.
- **IDOR Protection & User Isolation**: Domain microservices verify resource ownership before processing read, update, or delete requests, returning `403 Forbidden` for unauthorized attempts.
- **Inter-Service Fail-Closed Validation**: OpenFeign synchronous calls validate category existence before saving expenses, throwing `ServiceUnavailableException` if Category Service is unreachable.
- **Spring Cloud Load Balancing**: Compose starts two Expense Service instances (`8082` and `8092`) registered under the same service ID; verify actual traffic in the container logs before claiming distribution.
- **Real-Time Budget Reconciliation**: Variance calculation (`budget - actual`), percentage utilization, and automated status classification (`UNDER_BUDGET`, `NEAR_LIMIT`, `OVER_BUDGET`).
- **High-Performance Dashboard API**: Single endpoint `/api/reports/dashboard` aggregates analytics for rapid frontend rendering.

---

## 4. Run with Docker Compose (Recommended)

### Prerequisites
- Docker Desktop with Docker Compose.

Set `DB_PASSWORD` and a strong `JWT_SECRET` in a local `.env` file. Do not commit `.env`; it is excluded by `.gitignore`.

From PowerShell:

```powershell
cd D:\College_project\Soa
docker compose up -d --build
docker compose ps
```

Open `http://localhost:5173`. Eureka is available at `http://localhost:8761`.

To follow service logs, use `docker compose logs -f`; press Ctrl+C to leave the log view while containers continue running. Stop the project without deleting database data with:

```powershell
docker compose stop
```

Start already-created containers again with `docker compose start`, or rebuild after source changes with `docker compose up -d --build`.

Compose starts the seeded demo accounts only under the explicit `demo` profile. Change their initial credentials before using any non-local deployment.

---

## 5. Testing & Verification

Run the comprehensive unit test suite:
```bash
mvn clean test
```
The project contains backend unit tests. Run them and check the actual Maven result before reporting a pass:

```powershell
cd D:\College_project\Soa
mvn test
```

---

## 6. Load-Balancing Verification

Check that both instances registered in Eureka at `http://localhost:8761`. Send authenticated requests through the Gateway and inspect the instance logs:

```powershell
docker compose logs --since 5m expense-service expense-service-2
```

Look for `[INSTANCE:8082]` and `[INSTANCE:8092]` entries. Seeing both instances in Eureka alone does not prove that requests were distributed.
