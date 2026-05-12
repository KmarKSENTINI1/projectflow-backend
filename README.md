# ProjectFlow Manager - Backend

A production-style Spring Boot backend for centralized project and employee assignment management.

## Tech Stack

- Spring Boot 3.3.x
- Spring Web + Validation
- Spring Data JPA (Hibernate)
- Spring Security + JWT
- MySQL
- Maven
- Lombok
- Swagger/OpenAPI (springdoc)

## Implemented Architecture

- Controller -> Service -> Repository
- DTO-based API contracts (entities are not exposed directly)
- Global exception handling
- JWT stateless authentication with role-based authorization

## Roles

- `ADMIN`
  - Login/logout
  - CRUD Employees
  - CRUD Categories
  - CRUD Projects
  - CRUD Affectations
- `EMPLOYEE`
  - Login/logout
  - View own assigned projects
  - View employees assigned to a project

## Data Model

- `Employee`
  - id, name, email, password, role, category (ManyToOne)
- `Category`
  - id, name
- `Project`
  - id, name, description
- `Affectation` (junction entity)
  - id, employee (ManyToOne), project (ManyToOne), startDate, endDate

No direct `ManyToMany` between Employee and Project is used.

## Default Seed Data

Created at startup if missing:

- Admin user
  - email: `admin@projectflow.com`
  - password: `Admin@123`
- Employee user
  - email: `employee@projectflow.com`
  - password: `Employee@123`
- Categories: IT, Marketing
- Projects: Project Alpha, Project Beta

## Security

- Public endpoints:
  - `POST /auth/login`
  - `POST /auth/logout`
  - Swagger and OpenAPI docs
- Authenticated endpoints require header:
  - `Authorization: Bearer <jwt-token>`

## Main Endpoints

### Auth

- `POST /auth/login`
- `POST /auth/logout`

### Employees

- `POST /employees` (ADMIN)
- `GET /employees` (ADMIN, paginated)
- `GET /employees/{id}` (ADMIN)
- `PUT /employees/{id}` (ADMIN)
- `DELETE /employees/{id}` (ADMIN)
- `GET /employees/me` (ADMIN, EMPLOYEE)

### Categories

- `POST /categories` (ADMIN)
- `GET /categories` (ADMIN, paginated)
- `GET /categories/{id}` (ADMIN)
- `PUT /categories/{id}` (ADMIN)
- `DELETE /categories/{id}` (ADMIN)

### Projects

- `POST /projects` (ADMIN)
- `GET /projects` (ADMIN, paginated)
- `GET /projects/{id}` (ADMIN, EMPLOYEE)
- `PUT /projects/{id}` (ADMIN)
- `DELETE /projects/{id}` (ADMIN)
- `GET /projects/my-projects` (ADMIN, EMPLOYEE, paginated)
- `GET /projects/{id}/employees` (ADMIN, EMPLOYEE, paginated)

### Affectations

- `POST /affectations` (ADMIN)
- `GET /affectations` (ADMIN, paginated)
- `GET /affectations/{id}` (ADMIN, EMPLOYEE)
- `PUT /affectations/{id}` (ADMIN)
- `DELETE /affectations/{id}` (ADMIN)
- `GET /affectations/by-employee/{employeeId}` (ADMIN, EMPLOYEE, paginated)
- `GET /affectations/by-project/{projectId}` (ADMIN, EMPLOYEE, paginated)

## Pagination

All list endpoints accept standard Spring pagination query params:

- `page` (default `0`)
- `size` (default `10`)
- `sort`, example: `sort=id,desc`

## Swagger

After startup:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/projectflow_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:root}
jwt.secret=ReplaceWithA256BitSecretKeyForProductionEnvironment123456
jwt.expiration-ms=86400000
```

## Run Instructions

1. Install Java JDK 21 (not JRE).
2. Start Docker Desktop.
3. Start MySQL container from project root:

```bash
docker compose up -d
```

4. Ensure DB credentials are correct (defaults are `root/root`).
5. From project root, run:

```bash
mvn clean spring-boot:run
```

6. Authenticate with `POST /auth/login` to get JWT.
7. Authorize in Swagger with `Bearer <token>`.

### One-command startup (PowerShell)

You can also use:

```powershell
./scripts/start-projectflow.ps1
```

This script sets `JAVA_HOME` to JDK 21, starts MySQL with Docker Compose, and launches Spring Boot.

## Build

```bash
mvn clean package
```

## Notes

If compilation fails with "No compiler is provided", your environment is using a JRE. Switch to a full JDK and re-run.

If Spring Boot fails with `Communications link failure`, MySQL is not reachable yet. Start Docker Desktop and run `docker compose up -d` in the project root.
