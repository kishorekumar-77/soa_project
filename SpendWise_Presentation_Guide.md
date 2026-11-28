# SpendWise presentation guide

## Problem statement in simple English

Companies need to record many expenses and compare them with planned budgets.
When expense information is spread across different places, it is harder to
see where money is going, which categories are over budget, and what should be
included in a report.

SpendWise provides one application to record expenses, organise them into
categories, set monthly budgets, and view reports about spending.

## A short presentation script

### 1. Introduce the problem

"My project is SpendWise, a corporate expense analytics and budget
reconciliation system. The problem is that organisations need a clear way to
record expenses and compare actual spending with their budgets. SpendWise
brings those tasks into one application."

### 2. Explain the architecture

"The user works in the React frontend. The frontend sends API requests to the
API Gateway. The Gateway sends each request to the correct Spring Boot
microservice. Eureka keeps a list of the services, so other parts of the
system can find them. PostgreSQL stores the data."

"The Auth Service handles accounts and login. The Expense Service handles
expenses. The Category Service handles categories and budgets. The Report
Service collects information and creates summaries."

### 3. Explain the microservice implementation rubric

"I split the backend into small services, and each service has one main job.
They have separate Spring Boot applications and REST APIs. This makes the
system easier to understand and lets a service be changed or scaled
separately. OpenFeign is used for some calls between services."

### 4. Explain JWT authentication

"First, the user signs in. The Auth Service checks the username and password
and returns a signed JWT. The browser sends that token with protected
requests. The Gateway checks the token and takes the user's ID and role from
the verified claims. It removes any identity headers supplied by the browser,
so a client cannot choose another user's ID."

"The token is not the user's password. It proves who the user is for later
requests."

### 5. Explain CRUD

"CRUD means Create, Read, Update, and Delete. For example, a user can add an
expense, view it, edit it, or delete it. Budgets have similar operations.
Category changes are restricted to administrators. Deleting a category
deactivates it, so old expenses can keep their category history."

### 6. Explain load balancing

"The Compose setup runs two Expense Service instances, on ports 8082 and 8092,
with the same service name. Eureka registers both. The Gateway uses Spring
Cloud LoadBalancer to send expense requests to a registered instance. I can
show that both instances handled requests by checking their logs for
`[INSTANCE:8082]` and `[INSTANCE:8092]`."

**Important for the demo:** The no-Docker local run starts one Expense Service
instance by default. To demonstrate live load balancing, start a second
instance on port 8092, register it with the same Eureka server, and confirm
that requests appear in both instance logs. The Compose definition for the
second instance is in `docker-compose.yml`.

### 7. Demonstrate the application

1. Sign in with a demo account configured for your local demo.
2. Show the Dashboard and explain the spending summary.
3. Open Expenses and demonstrate adding, viewing, editing, or deleting a
   test expense.
4. Open Budgets and show a monthly budget and its reconciliation.
5. Open Reports to show the analytics.
6. If demonstrating category changes, sign in as an administrator.
7. If claiming load balancing, show both expense-instance log entries.

Use temporary test records during a live presentation. Do not display the
`.env` file or its secrets.

## Rubric-to-code map

Paths below are relative to the project root:
`D:\College_project\Soa`.

| Rubric / topic | Files to open | What they show |
|---|---|---|
| Frontend screens | `frontend/src/pages/` | Login, dashboard, expenses, categories, budgets, reports, and profile pages |
| Frontend API calls | `frontend/src/api/api.ts` | How the UI calls the backend through port 8080 |
| Gateway routes | `api-gateway/src/main/resources/application.yml` | Which service receives each API path |
| JWT at the Gateway | `api-gateway/src/main/java/com/spendwise/gateway/filter/JwtAuthenticationFilter.java` | Token validation and trusted identity headers |
| Login and registration | `auth-service/src/main/java/com/spendwise/auth/controller/AuthController.java` | Auth REST endpoints |
| JWT creation | `auth-service/src/main/java/com/spendwise/auth/security/JwtTokenProvider.java` | How signed tokens are created and checked |
| Expense CRUD | `expense-service/src/main/java/com/spendwise/expense/controller/ExpenseController.java` | Create, list/filter, read, update, and delete endpoints |
| Category CRUD and role check | `category-service/src/main/java/com/spendwise/category/controller/CategoryController.java` | Category endpoints and administrator-only changes |
| Budget CRUD | `category-service/src/main/java/com/spendwise/category/controller/BudgetController.java` | Budget endpoints and user ownership |
| Reports | `report-service/src/main/java/com/spendwise/report/controller/ReportController.java` | Summary, trends, reconciliation, and dashboard endpoints |
| Service discovery | `eureka-server/src/main/resources/application.yml` | Eureka server configuration |
| Two Expense instances | `docker-compose.yml` | The second instance and its port 8092 setting |
| Project modules | `pom.xml` | The Maven modules that make up the backend |
| Setup and ports | `README.md` | Project architecture, ports, and run instructions |

## Useful answers if your teacher asks

**What does Eureka do?**  
It keeps a directory of running services and their addresses.

**Why use an API Gateway?**  
It gives the frontend one entry point and checks JWTs before forwarding
protected requests.

**What does CRUD mean?**  
Create, Read, Update, and Delete.

**How do you prove load balancing?**  
Send several authenticated expense requests through the Gateway, then show
that both the 8082 and 8092 instance logs handled requests.

**What happens if I run only one expense instance?**  
Expense CRUD can still work, but there is no second instance to balance
traffic across. Do not describe that run as a live load-balancing
demonstration.
