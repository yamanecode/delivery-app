# Delivery Tech API

REST API for a food delivery platform, built with **Spring Boot 4** and **Java 21**.

Built while following the *Arquitetura de Sistemas Distribuídos* course at FAT, which develops a complete delivery system step by step: data modeling, REST layer, validation, security, API documentation, automated tests, observability, caching, containers and CI.

## Tech stack
- Java 21 LTS
- Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security, Actuator, Cache)
- MySQL 8.4 (runtime) and H2 (tests)
- Redis (cache), JWT authentication (jjwt)
- springdoc-openapi (Swagger UI), ModelMapper
- Micrometer + Prometheus, Zipkin tracing
- JUnit 5, Mockito, MockMvc, JaCoCo
- Docker, Docker Compose, GitHub Actions
- Maven

## Architecture
Layered architecture:

```
controller  ->  service (interface + impl)  ->  repository  ->  model (JPA entities)
    |                 |
   dto (request/response)     exception (GlobalExceptionHandler)
```

Cross-cutting packages: `config` (security, Swagger, ModelMapper, cache, monitoring) and `security` (JWT filter and utilities).

## How to run

### With Docker Compose (MySQL, Redis, Zipkin, Prometheus and the app)
1. Create a `.env` file in the project root:
   ```
   DB_ROOT_PASSWORD=root
   DB_NAME=deliverydb
   DB_USER=delivery_user
   DB_PASSWORD=delivery_pass
   JWT_SECRET=a-long-random-secret-with-at-least-32-characters
   JWT_EXPIRATION=86400000
   ```
2. Run: `docker compose up -d --build`
3. Prometheus (http://localhost:9090) scrapes the API using `prometheus.yml`; Zipkin runs at http://localhost:9411.

With MySQL the database starts empty: `data.sql` is not loaded (`spring.sql.init.mode=never`, to avoid duplicate rows with `ddl-auto=update`). Create data through the API (register a user, log in, then create restaurants, products and orders).

### Locally
Start MySQL and Redis (e.g. `docker compose up -d db redis`), set the same variables plus `DB_HOST=localhost`, `DB_PORT=3306`, `REDIS_HOST=localhost`, `REDIS_PORT=6379`, then run `./mvnw spring-boot:run`.

Then open:
- Health check: http://localhost:8080/actuator/health (`/health` requires a token)
- Swagger UI: http://localhost:8080/swagger-ui.html
- JWT demo page: http://localhost:8080/jwt-demo.html
- Metrics dashboard: http://localhost:8080/dashboard.html

## Tests
Tests use an in-memory H2 database (`src/test/resources/application-test.properties`), so they don't need MySQL or Redis.
```bash
./mvnw test                                  # unit tests
./mvnw test -Dtest='*Test,*Tests,*IT'        # unit + integration tests
```

## CI
`.github/workflows/ci.yml` builds the project, builds the Docker image, starts it with a MySQL service and waits for `/actuator/health`. It needs the repository secrets `DB_ROOT_PASSWORD` and `JWT_SECRET` and the variables `DB_NAME` and `JWT_EXPIRATION`.

## Main endpoints
| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me` |
| Clients | `POST /clients`, `GET /clients`, `GET/PUT /clients/{id}`, `PATCH /clients/{id}/status`, `GET /clients/email/{email}` |
| Restaurants | `POST/GET /api/restaurants`, `GET/PUT /api/restaurants/{id}`, `PATCH /api/restaurants/{id}/status`, `GET /api/restaurants/category/{category}`, `GET /api/restaurants/{id}/delivery-fee/{cep}`, `GET /api/restaurants/nearby/{cep}`, `GET /api/restaurants/{restaurantId}/products` |
| Products | `POST /api/products`, `GET/PUT/DELETE /api/products/{id}`, `PATCH /api/products/{id}/availability`, `GET /api/products/category/{category}`, `GET /api/products/search` |
| Orders | `POST /orders`, `GET /orders/my`, `GET /orders/{id}`, `GET /orders/client/{clientId}`, `PATCH /orders/{id}/status`, `DELETE /orders/{id}`, `POST /orders/calculate` |
| Monitoring | `GET /health`, `GET /info`, `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus`, `GET /dashboard/api/metrics` |

## Developer
Yamane — *Arquitetura de Sistemas Distribuídos* course, FAT
