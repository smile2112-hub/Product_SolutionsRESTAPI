# Product Management API

A simple Spring Boot REST API for managing products and their items, with JWT authentication, refresh-token rotation, role-based authorization, validation, and Swagger documentation.

## Features

- Product CRUD
- Product items retrieval
- JWT authentication
- Refresh tokens with rotation
- Role-based authorization for USER and ADMIN
- Pagination
- Validation and centralized exception handling
- Swagger/OpenAPI documentation
- Unit and integration testing with JUnit, Mockito, and H2
- Docker and MySQL support

## Technology Stack

- Java 17
- Spring Boot 3.3.4
- Spring Web
- Spring Data JPA
- Hibernate
- MySQL
- Spring Security
- JWT (jjwt)
- Jakarta Validation
- Swagger/OpenAPI
- JUnit 5
- Mockito
- H2 for tests
- Docker / Docker Compose
- Maven

## Architecture

This project follows a simple layered structure:

- Controller: handles HTTP requests
- Service: contains business logic
- Repository: interacts with the database
- Entity: maps database tables
- DTO: carries request/response payloads
- Security: handles JWT and authorization
- Exception: centralizes error handling

## Database Design

The application uses two main entities:

- Product: stores product metadata and audit values
- Item: stores product quantities linked to a product

Relationship:

Product 1 ---- * Item

## API Documentation

| HTTP Method | Endpoint | Description | Authentication | Role |
| --- | --- | --- | --- | --- |
| POST | /api/v1/auth/register | Register a user | No | Any |
| POST | /api/v1/auth/login | Login and get JWT + refresh token | No | Any |
| POST | /api/v1/auth/refresh | Refresh access token | No | Any |
| GET | /api/v1/products | Get products list | Yes | USER, ADMIN |
| GET | /api/v1/products/{id} | Get product by ID | Yes | USER, ADMIN |
| POST | /api/v1/products | Create product | Yes | ADMIN |
| PUT | /api/v1/products/{id} | Update product | Yes | ADMIN |
| DELETE | /api/v1/products/{id} | Delete product | Yes | ADMIN |
| GET | /api/v1/products/{id}/items | Get items for product | Yes | USER, ADMIN |

## Local Setup

### 1. Clone the repository

```bash
git clone <repository-url>
cd zest
```

### 2. Configure MySQL

Create a MySQL database named `product_management` and set credentials in your environment or application properties.

### 3. Configure application properties

Set the following environment variables:

```bash
export DATABASE_URL=jdbc:mysql://localhost:3306/product_management
export DATABASE_USERNAME=root
export DATABASE_PASSWORD=root
export JWT_SECRET=your-very-secure-secret-key
```

The app reads these values from environment variables with sensible defaults in `src/main/resources/application.properties`.

### 4. Start the Spring Boot application

```bash
./mvnw spring-boot:run
```

### 5. Access Swagger UI

Open:

```text
http://localhost:8080/swagger-ui.html
```

## Docker Setup

Build and run the app and MySQL using Docker Compose:

```bash
docker compose up --build
```

The application will be available at:

```text
http://localhost:8080
```

## Testing

Run the test suite:

```bash
mvn test
```

## Sample Requests

### Register

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@test.com",
    "password": "Password123",
    "role": "ADMIN"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@test.com",
    "password": "Password123"
  }'
```

### Create Product

```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer <access-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "Laptop",
    "createdBy": "admin@test.com"
  }'
```

### Get Products

```bash
curl -X GET "http://localhost:8080/api/v1/products?page=0&size=10" \
  -H "Authorization: Bearer <access-token>"
```

### Get Product by ID

```bash
curl -X GET http://localhost:8080/api/v1/products/1 \
  -H "Authorization: Bearer <access-token>"
```

### Update Product

```bash
curl -X PUT http://localhost:8080/api/v1/products/1 \
  -H "Authorization: Bearer <access-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "Laptop Pro",
    "createdBy": "admin@test.com",
    "modifiedBy": "admin@test.com"
  }'
```

### Delete Product

```bash
curl -X DELETE http://localhost:8080/api/v1/products/1 \
  -H "Authorization: Bearer <access-token>"
```

### Get Product Items

```bash
curl -X GET "http://localhost:8080/api/v1/products/1/items?page=0&size=10" \
  -H "Authorization: Bearer <access-token>"
```

## Future Improvements

- Redis caching
- CI/CD pipeline
- Monitoring and health checks
- Advanced filtering and search
- Production HTTPS setup
- Better audit logging

## Async Processing

This project does not use asynchronous controllers or service methods because the CRUD operations are small and do not need background execution. Asynchronous processing may be useful later for notifications, email sends, or scheduled cleanup tasks.
