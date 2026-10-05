# Zest REST API

A secure, production-ready backend RESTful API built with Java, Spring Boot, Spring Security, and JWT authentication. The service provides role-based access control (RBAC), token refresh mechanisms, product catalog management, Docker containerization, and automated test suites.

---

## Features

- **Authentication & Authorization**: Secure signup, login, and refresh token lifecycles using stateless JWTs and Spring Security.
- **Role-Based Access Control**: Pre-configured user roles (`USER`, `ADMIN`) controlling access to administrative catalog management.
- **Product & Inventory Management**: CRUD operations for managing products and catalog items.
- **Error Handling**: Centralized exception handling via `@ControllerAdvice` (`GlobalExceptionHandler`) with standardized API error responses.
- **API Documentation**: Interactive OpenAPI/Swagger documentation pre-configured.
- **Container Ready**: Includes `Dockerfile` and `docker-compose.yml` for fast local and deployment setups.
- **Testing**: Automated integration and unit tests covering services and security controllers.

---

## Tech Stack

- **Language**: Java 17+
- **Framework**: Spring Boot 3.x (Spring MVC, Spring Data JPA, Spring Security)
- **Security**: JWT (JSON Web Tokens) with Refresh Token support
- **Database**: Relational Database (MySQL / PostgreSQL / H2 test profile)
- **Documentation**: SpringDoc OpenAPI / Swagger UI
- **DevOps**: Docker, Docker Compose
- **Build Tool**: Apache Maven[cite: 1]

---

## Architecture & Directory Structure

```text
com.zest.zest/
├── config/        # OpenAPI and Spring Security filter chain configurations
├── controller/    # REST endpoints (AuthController, ProductController)
├── dto/           # Request and response payloads
├── entity/        # JPA Entities (User, Role, RefreshToken, Product, Item)
├── exception/     # Custom exceptions and GlobalExceptionHandler
├── repository/    # Spring Data JPA repositories
├── security/      # JWT service, custom UserDetailsService, JWT authentication filter
└── service/       # Business logic interfaces and implementations




API Endpoints Overview
Authentication (/api/auth)
POST /api/auth/register — Register a new account

POST /api/auth/login — Authenticate credentials and receive Access & Refresh tokens

POST /api/auth/refresh-token — Request a new JWT access token using a valid refresh token

Products (/api/products)
GET /api/products — Retrieve all products

GET /api/products/{id} — Fetch product details by ID

POST /api/products — Create a product (requires admin authentication)

PUT /api/products/{id} — Update product information (requires admin authentication)

DELETE /api/products/{id} — Delete a product (requires admin authentication)

Getting Started
Prerequisites
JDK 17 or higher

Maven 3.8+ (or use the included ./mvnw)

Docker & Docker Compose (optional for container run)

Local Installation
Clone the repository:

Bash
git clone [https://github.com/](https://github.com/)<your-username>/zest.git
cd zest/zest
Configure database credentials:
Update your database URL, username, and password in src/main/resources/application.properties.

Build the application:

Bash
./mvnw clean package
Run the server:

Bash
./mvnw spring-boot:run
Running with Docker
Run the entire application stack using Docker Compose:

Bash
docker compose up --build -d
Running Tests
Execute the automated test suite with Maven:

Bash
./mvnw test
License
This project is licensed under the MIT License.
