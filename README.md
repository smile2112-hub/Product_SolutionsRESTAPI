# Product Solutions REST API

A secure Spring Boot REST API for product management, authentication, and role-based access control.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Security with JWT
- Spring Data JPA
- MySQL
- Spring AI with Amazon Bedrock recommendations
- AWS S3 file storage (optional; local storage remains the default)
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

### AI recommendations and files

- `POST /api/v1/recommendations` — recommend catalog products from a natural-language preference (authenticated USER or ADMIN)
- `POST /api/v1/files` — upload a file (ADMIN; multipart field `file`)
- `GET /api/v1/files/{key}` — download an uploaded file (authenticated USER or ADMIN)
- `DELETE /api/v1/files/{key}` — delete an uploaded file (ADMIN)

Product records remain in MySQL. Recommendation output is restricted to product IDs returned from the catalog, and file keys are opaque generated IDs rather than user-supplied paths.

Interactive API documentation is available at `/swagger-ui.html` when the application is running.

## Run Locally

Prerequisites: JDK 17 and Docker (optional).

```bash
./mvnw clean package
./mvnw spring-boot:run
```

Configure the database and JWT settings with `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, and `JWT_SECRET`. AI recommendations use Amazon Bedrock through Spring AI and the AWS SDK default credentials chain; configure `AWS_REGION` and `BEDROCK_MODEL_ID`. S3 file storage is enabled with `STORAGE_PROVIDER=s3` and `AWS_S3_BUCKET`; otherwise files are stored under `uploads/`.

## Run with Docker Compose

```bash
docker compose up --build -d
```

The API is available on port `8080`, and MySQL is available on port `3306`.

To use S3 from Compose, set `STORAGE_PROVIDER=s3`, `AWS_REGION`, and `AWS_S3_BUCKET` before starting the services. Provide temporary AWS environment credentials for local development or use an IAM role when running in AWS. Never commit AWS keys. The backend needs `s3:PutObject`, `s3:GetObject`, and `s3:DeleteObject` for its configured bucket. Bedrock recommendations require `bedrock:InvokeModel` and model access enabled in the selected region.

Example recommendation request:

```http
POST /api/v1/recommendations
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "preference": "home office equipment",
  "limit": 5
}
```

The request preference and product names from the first 50 catalog entries are sent to Bedrock. Do not include sensitive personal information in preferences.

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
- `AWS_REGION`, `BEDROCK_MODEL_ID`, and `AWS_S3_BUCKET` for the deployed application

The pipeline stages are displayed in Jenkins Blue Ocean and the classic Pipeline Stage View.
