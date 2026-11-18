# Product Solutions REST API

A secure Spring Boot REST API for product management, authentication, and role-based access control.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Security with JWT
- Spring Data JPA
- MySQL
- Maven
- Docker and Docker Compose
- Jenkins

## Project Structure

```text
src/main/java/com/zest/zest/
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── repository/
├── security/
└── service/
```

## API Endpoints

### Authentication

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh-token`

### Products

- `GET /api/products`
- `GET /api/products/{id}`
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`

Interactive API documentation is available at `/swagger-ui.html` when the application is running.

## Run Locally

Prerequisites: JDK 17 and Docker (optional).

```bash
./mvnw clean package
./mvnw spring-boot:run
```

Configure the database and JWT settings with `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, and `JWT_SECRET`.

## Run with Docker Compose

```bash
docker compose up --build -d
```

The API is available on port `8080`, and MySQL is available on port `3306`.

## Tests

```bash
./mvnw test
```

## Jenkins CI/CD Pipeline

The root `Jenkinsfile` provides the CI/CD flow:

1. Check out the source code.
2. Compile and test the application.
3. Package the executable JAR.
4. Build a Docker image.
5. Push the image to a Docker registry for `main` builds.

Configure these Jenkins environment variables or credentials:

- `DOCKER_IMAGE`: registry image name, for example `your-user/product-solutions-rest-api`
- `DOCKER_CREDENTIALS_ID`: Jenkins Docker Hub credentials ID

The pipeline stages are displayed in Jenkins Blue Ocean and the classic Pipeline Stage View.
