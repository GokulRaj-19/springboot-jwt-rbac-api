# Spring Boot 3 JWT RBAC API

[![Java CI with Maven](https://github.com/GokulRaj-19/springboot-jwt-rbac-api/actions/workflows/ci.yml/badge.svg)](https://github.com/GokulRaj-19/springboot-jwt-rbac-api/actions/workflows/ci.yml)

Production-structured **Java 17 / Spring Boot 3** REST API featuring stateless **JWT authentication**, **Role-Based Access Control (RBAC)**, **PostgreSQL + Spring Data JPA**, **OpenAPI / Swagger UI**, **Docker Compose**, and **JUnit 5 + MockMvc** integration tests.

---

## Architecture

```mermaid
flowchart LR
    Client["Client / Swagger UI"] --> Filter["JwtAuthenticationFilter"]
    Filter --> Security["SecurityFilterChain (Stateless + RBAC)"]
    Security --> AuthCtrl["AuthController (/api/v1/auth/**)"]
    Security --> TaskCtrl["TaskController (/api/v1/tasks/**)"]
    Security --> AdminCtrl["Admin Endpoint (/api/v1/admin/tasks)"]
    AuthCtrl --> Service["Service Layer + BCrypt"]
    TaskCtrl --> Service
    AdminCtrl --> Service
    Service --> Repo["Spring Data JPA Repositories"]
    Repo --> DB[("PostgreSQL 16")]
```

---

## Key Features

- **Stateless JWT Auth (`jjwt 0.12.6`)**: HMAC-SHA256 signed bearer tokens with configurable secret and expiration.
- **Role-Based Access Control (RBAC)**:
  - Public registration defaults to `ROLE_USER` (never trusting client-supplied admin roles).
  - `/api/v1/tasks/**` requires an authenticated user and scopes all reads/updates/deletes to the task owner.
  - `/api/v1/admin/**` enforces `ROLE_ADMIN` at both URL filter level and `@PreAuthorize("hasRole('ADMIN')")`.
- **Global Exception Handling**: `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` responses for validation errors, duplicate emails (`409`), bad credentials (`401`), and missing resources (`404`).
- **OpenAPI 3 / Swagger UI**: Interactive API docs available at `/swagger-ui.html`.
- **Automated Integration Tests**: MockMvc end-to-end tests covering registration, login, task creation, `USER` -> `403` on admin endpoints, `ADMIN` -> `200`, and unauthenticated rejection.

---

## API Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Register a new `USER` and return JWT |
| `POST` | `/api/v1/auth/login` | Public | Authenticate user and return JWT |
| `GET` | `/api/v1/tasks` | `USER` / `ADMIN` | List tasks owned by authenticated user |
| `POST` | `/api/v1/tasks` | `USER` / `ADMIN` | Create a new task |
| `PUT` | `/api/v1/tasks/{id}` | `USER` / `ADMIN` | Update an owned task |
| `DELETE` | `/api/v1/tasks/{id}` | `USER` / `ADMIN` | Delete an owned task |
| `GET` | `/api/v1/admin/tasks` | `ADMIN` only | List all tasks across all users |

---

## Quick Start

### Option 1: Docker Compose (Recommended)
```bash
docker compose up --build
```
- API base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Option 2: Local Maven
```bash
mvn test
mvn spring-boot:run
```
