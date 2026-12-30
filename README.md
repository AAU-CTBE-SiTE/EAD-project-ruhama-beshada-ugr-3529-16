# Online Bookstore Order Management

![CI](https://github.com/AAU-CTBE-SiTE/EAD-project-ruhama-beshada-ugr-3529-16/actions/workflows/ci.yml/badge.svg)

Individual Enterprise Application Development capstone, Addis Ababa University.

Customers browse books and place orders, stock is reserved automatically, admins move orders
through PENDING, CONFIRMED, SHIPPED and DELIVERED (or CANCELLED), and an AI assistant answers
questions from the user's own data.

## Architecture
```mermaid
flowchart LR
  UI[React frontend] --> GW[API Gateway]
  GW --> AUTH[auth-service] --> DB1[(auth_db)]
  GW --> CAT[catalog-service] --> DB2[(catalog_db)]
  GW --> ORD[order-service] --> DB3[(order_db)]
  GW --> AI[ai-service] --> LLM[Ollama qwen2.5:3b]
  ORD --> CAT
  AI --> CAT
  AI --> ORD
  CFG[Config Server] --> REPO[(GitHub config repo)]
  EUR[Eureka]
  JAE[Jaeger]
```
All services load settings from the Config Server (except it and Eureka), register with Eureka
and send traces to Jaeger.

## Technology
Java 21, Spring Boot 4, Spring Cloud, Spring AI, PostgreSQL, React, TypeScript, Docker Compose, GitHub Actions.

## Quick start
    cp .env.example .env
    docker compose up --build

See [DEPLOYMENT.md](DEPLOYMENT.md). The first start downloads the AI model.

## Environment variables
DB_PASSWORD, JWT_SECRET (32+ characters), INTERNAL_TOKEN, ADMIN_EMAIL, ADMIN_PASSWORD.

## URLs
- Website: http://localhost:3000
- Swagger UI: http://localhost:8080/swagger-ui.html
- Jaeger: http://localhost:16686 (local machine only)

## Test users
- ADMIN: ADMIN_EMAIL and ADMIN_PASSWORD from .env
- CUSTOMER: register customer@test.com / password123 (website or Postman)

## API documentation
OpenAPI files and the Postman collection are in [docs](docs). In Postman, set adminEmail and adminPassword.

## Security
BCrypt password hashes, stateless JWT (2 hours), roles CUSTOMER and ADMIN, CORS at the Gateway,
internal token for stock reservation, secrets only in environment variables.

## Tracing
![Jaeger trace](docs/jaeger-trace.png)

## Known limitations
- No online payment (cash on delivery).
- If a service crashes between reserving stock and saving an order, the stock stays reserved.
- A small local AI model can be slow or make mistakes.
