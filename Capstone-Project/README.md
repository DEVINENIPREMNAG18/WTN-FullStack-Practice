# Learning Management System (LMS) — WTN Phase 2 Capstone Project

End-to-end full-stack **Learning Management System (LMS)** built with **Spring Boot 3.2.5 Microservices**, **Spring Cloud (Eureka + API Gateway + OpenFeign)**, **Resilience4J**, **Spring Security 6 + JWT RBAC**, **MySQL 8**, **Apache Kafka**, **Swagger/OpenAPI**, **JUnit 5 + Mockito**, and **React JS + Vite**.

## Quick Start

### 1. Start Infrastructure (Docker Desktop)
```powershell
docker compose up -d lms-mysql lms-kafka
```

### 2. Start All Microservices
Run `start-all.ps1` (or start `eureka-server` first, then the 7 services + `api-gateway`).
- Eureka Dashboard: `http://localhost:8761`
- API Gateway: `http://localhost:8080`
- Swagger UIs: ports `8081`–`8087` at `/swagger-ui.html`
- Circuit Breaker Status: `http://localhost:8083/actuator/circuitbreakers`

### 3. Start React JS Frontend
```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```
Open `http://localhost:5173`.

## Documentation & Submission Artifacts
- `database/lms_init.sql` — Creates all 7 isolated MySQL schemas
- `documentation/ARCHITECTURE.md` — Mermaid system architecture & Kafka flow
- `documentation/LMS_Postman_Collection.json` — Ready-to-import Postman collection
- `documentation/screenshots/` — Save live Eureka, Swagger, and React UI screenshots here

## Running Unit Tests
Inside any microservice folder:
```powershell
mvn test
```
